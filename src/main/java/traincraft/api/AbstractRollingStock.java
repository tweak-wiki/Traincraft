/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.api;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public abstract class AbstractRollingStock<A extends AbstractRollingStock<A>> extends net.minecraft.world.entity.vehicle.AbstractMinecart implements IRollingStock {

    private static final EntityDataAccessor<Integer> DATA_SKIN_ID = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_RESTRICTION = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.INT);

    @Nullable
    private UUID owner;
    @Nullable
    private String name;
    private EnumRestriction restriction = EnumRestriction.PUBLIC;
    private int activeSkin = 0;
    private double travelDistance = 0D;
    private double cachedRailMultiplier = 1.0;
    private int railMultiplierTick = -10;
    private String lastDriverStatus = null;
    private double lastCurveT = Double.NaN;
    private java.util.UUID lastCurveId = null;
    private final Map<String, net.minecraft.resources.ResourceLocation> skins = new LinkedHashMap<>();
    @Nullable
    protected AbstractRollingStock<?> next;
    @Nullable
    protected AbstractRollingStock<?> previous;
    private int whistleDelay = 0;
    private int soundPosition = 0;
    private final List<Vec3> axes = new ArrayList<>();
    private final List<PassengerSeat> seats = new ArrayList<>();

    protected AbstractRollingStock(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SKIN_ID, 0);
        builder.define(DATA_RESTRICTION, 0);
    }

    /**
     * Returns the speed multiplier of the rail block the rolling stock is currently sitting on.
     * Vanilla rails return 1.0; Traincraft rails return their configured multiplier.
     * Recomputed at most every 10 ticks; crossing a rail boundary mid-window lags <= 0.5s.
     */
    private double getCurrentRailSpeedMultiplier() {
        if (this.tickCount - this.railMultiplierTick < 10) {
            return this.cachedRailMultiplier;
        }
        this.railMultiplierTick = this.tickCount;
        // BaseRailBlock places its rail state on the same level as the entity's blockPosition.
        net.minecraft.world.level.block.state.BlockState state = this.level().getBlockState(this.blockPosition());
        if (state.getBlock() instanceof traincraft.blocks.rail.BlockTCCurvedRail curved) {
            return this.cachedRailMultiplier = curved.getSpeedMultiplier();
        }
        if (state.getBlock() instanceof traincraft.blocks.rail.BlockTCRail rail) {
            return this.cachedRailMultiplier = rail.getSpeedMultiplier();
        }
        // Some rails sit one block below the entity's bounding box origin.
        net.minecraft.world.level.block.state.BlockState below = this.level().getBlockState(this.blockPosition().below());
        if (below.getBlock() instanceof traincraft.blocks.rail.BlockTCCurvedRail curved) {
            return this.cachedRailMultiplier = curved.getSpeedMultiplier();
        }
        if (below.getBlock() instanceof traincraft.blocks.rail.BlockTCRail rail) {
            return this.cachedRailMultiplier = rail.getSpeedMultiplier();
        }
        return this.cachedRailMultiplier = 1.0;
    }

    /**
     * Override vanilla rail-shape constraint so the cart follows our cubic-Bezier curves smoothly.
     * Falls through to the vanilla {@code moveAlongTrack} for any non-curved rail.
     */
    @Override
    protected void moveAlongTrack(net.minecraft.core.BlockPos pos,
                                  net.minecraft.world.level.block.state.BlockState state) {
        if (state.getBlock() instanceof traincraft.blocks.rail.BlockTCCurvedRail) {
            traincraft.blocks.rail.TileTCCurvedRail tile = traincraft.blocks.rail.BlockTCCurvedRail.getTile(this.level(), pos);
            if (tile != null && tile.getCurve() != null) {
                followCurve(tile);
                return;
            }
        }
        super.moveAlongTrack(pos, state);
    }

    /**
     * Project the cart onto the curve at the current closest parameter, advance it along the
     * curve by the cart's current scalar speed, and re-orient it to match the curve tangent.
     */
    private void followCurve(traincraft.blocks.rail.TileTCCurvedRail tile) {
        traincraft.curves.CurveData curve = tile.getCurve();
        if (curve == null) return;

        Vec3 here = this.position();
        java.util.UUID curveId = tile.getCurveId();
        double hint = java.util.Objects.equals(curveId, this.lastCurveId) ? this.lastCurveT : Double.NaN;
        double tCur = curve.closestT(here, hint);
        this.lastCurveT = tCur;
        this.lastCurveId = curveId;
        Vec3 onCurve = curve.evaluate(tCur);
        Vec3 tangent = curve.tangent(tCur);
        double tangentLen = tangent.length();
        if (tangentLen < 1e-6) return;
        Vec3 tangentDir = tangent.scale(1.0 / tangentLen);

        // Forward speed is the projection of current motion onto the curve tangent. Sign indicates
        // whether the cart is moving with (+) or against (-) the curve's parameter direction.
        Vec3 motion = this.getDeltaMovement();
        double forwardSpeed = motion.x * tangentDir.x + motion.z * tangentDir.z;

        // Apply natural slowdown like vanilla rails so unpowered carts don't run forever.
        forwardSpeed *= 0.99;
        if (Math.abs(forwardSpeed) < 1e-3) forwardSpeed = 0;

        // Cap to vanilla rail speed limit (8 m/s) so curves don't let trains break the world.
        double maxStep = 0.4;
        if (forwardSpeed > maxStep) forwardSpeed = maxStep;
        if (forwardSpeed < -maxStep) forwardSpeed = -maxStep;

        // Advance the parameter by (forwardSpeed / |tangent|) to keep block-space units consistent.
        // Clamp to [0,1] so the cart cleanly stops at the curve endpoints; the next tick will
        // either keep advancing (if it's still on the same curve), or vanilla moveAlongTrack
        // takes over once the cart leaves the curved-rail block.
        double dt = forwardSpeed / tangentLen;
        double tNext = Math.max(0.0, Math.min(1.0, tCur + dt));
        Vec3 nextPos = curve.evaluate(tNext);

        // Vanilla's moveAlongTrack moves the entity itself and nothing moves after us, so the
        // override must advance position directly. shortcut: teleport, no collision; switch to
        // move() if carts phasing through obstacles on curves becomes a problem.
        this.setPos(nextPos.x, nextPos.y, nextPos.z);
        Vec3 nextTangent = curve.tangent(tNext);
        if (nextTangent.lengthSqr() > 1e-9) {
            Vec3 step = nextPos.subtract(onCurve);
            // Y comes from the curve step (slopes included); never inherit fall speed, or the
            // cart plunges on leaving the curve.
            this.setDeltaMovement(step.x, step.y, step.z);
            // Update yaw so the model and rendering line up with the curve direction.
            float yaw = (float) (Math.atan2(-nextTangent.x, nextTangent.z) * 180.0 / Math.PI);
            this.setYRot(yaw);
            this.yRotO = yaw;
        }
    }

    /** Desired separation between two coupled rolling stock entities, in blocks. */
    public static final double COUPLING_DISTANCE = 1.6;
    /** Spring stiffness applied per tick to correct coupling drift. Tune for stability. */
    public static final double COUPLING_STIFFNESS = 0.3;

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) {
            return;
        }

        this.travelDistance += this.getDeltaMovement().length();

        LivingEntity controller = getControllingPassenger();
        if (controller != null) {
            applyCustomPhysics(controller);
            // Status line at most every 2s and only when the text changed.
            if (this.tickCount % 40 == 0 && controller instanceof Player p) {
                net.minecraft.network.chat.Component status = statusForDriver();
                if (status != null) {
                    String text = status.getString();
                    if (!text.equals(this.lastDriverStatus)) {
                        this.lastDriverStatus = text;
                        p.displayClientMessage(status, true);
                    }
                }
            }
        }

        resolvePendingLinks();
        applyCouplingPhysics();
        tickSounds();
    }

    /** Fuel gate for run/idle sounds; locomotives override. */
    protected boolean hasSoundFuel() {
        return false;
    }

    /**
     * 1.7.10 {@code soundHorn}: horn blast + nearby animals scatter + 65-tick
     * cooldown. Returns the event played, or null when silent (config, cooldown,
     * unmapped stock). Deviation: upstream set the train as the animals' attack
     * target; modern AI has no meaning for that, so paths are just cleared.
     */
    @Nullable
    public SoundEvent playHorn() {
        if (this.level().isClientSide || !traincraft.config.TCConfig.ENABLE_SOUNDS.get()
                || this.whistleDelay > 0) {
            return null;
        }
        traincraft.sound.TCSoundTable.SoundSet set = soundSet();
        if (set == null) {
            return null;
        }
        // Upstream routed everything to master; neutral keeps the volume sliders working.
        this.level().playSound(null, this.blockPosition(), set.horn(), SoundSource.NEUTRAL,
                set.hornVolume(), 1.0F);
        this.whistleDelay = 65;
        for (net.minecraft.world.entity.animal.Animal animal : this.level().getEntitiesOfClass(
                net.minecraft.world.entity.animal.Animal.class,
                this.getBoundingBox().inflate(20, 5, 20))) {
            animal.getNavigation().stop();
        }
        return set.horn();
    }

    /** 1.7.10 run/idle dispatch: countdown-driven, speed-tiered pitch. */
    private void tickSounds() {
        if (this.whistleDelay > 0) {
            this.whistleDelay--;
        }
        if (!traincraft.config.TCConfig.ENABLE_SOUNDS.get() || this.whistleDelay > 0
                || !hasSoundFuel()) {
            return;
        }
        traincraft.sound.TCSoundTable.SoundSet set = soundSet();
        if (set == null) {
            return;
        }
        net.minecraft.world.phys.Vec3 motion = this.getDeltaMovement();
        double speed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        if (speed > -0.001D && speed < 0.01D && this.soundPosition == 0) {
            this.level().playSound(null, this.blockPosition(), set.idle(), SoundSource.NEUTRAL,
                    set.idleVolume(), 0.001F);
            this.soundPosition = set.idleLength();
        }
        if (set.speedTiers()) {
            if (speed > 0.01D && speed < 0.06D && this.soundPosition == 0) {
                this.level().playSound(null, this.blockPosition(), set.run(), SoundSource.NEUTRAL,
                        set.runVolume(), 0.1F);
                this.soundPosition = set.runLength();
            } else if (speed > 0.06D && speed < 0.2D && this.soundPosition == 0) {
                this.level().playSound(null, this.blockPosition(), set.run(), SoundSource.NEUTRAL,
                        set.runVolume(), 0.4F);
                this.soundPosition = set.runLength() / 2;
            } else if (speed > 0.2D && this.soundPosition == 0) {
                this.level().playSound(null, this.blockPosition(), set.run(), SoundSource.NEUTRAL,
                        set.runVolume(), 0.5F);
                this.soundPosition = set.runLength() / 3;
            }
        } else if (speed > 0.01D && this.soundPosition == 0) {
            this.level().playSound(null, this.blockPosition(), set.run(), SoundSource.NEUTRAL,
                    set.runVolume(), 0.4F);
            this.soundPosition = set.runLength();
        }
        if (this.soundPosition > 0) {
            this.soundPosition--;
        }
    }

    @Nullable
    private traincraft.sound.TCSoundTable.SoundSet soundSet() {
        return traincraft.sound.TCSoundTable.forEntity(
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.getType())
                        .getPath());
    }

    /**
     * Restore the next/previous link references from UUIDs persisted in NBT once both endpoints
     * have been loaded by the level. Runs as part of the regular tick so the resolution defers
     * naturally until both entities exist.
     */
    private void resolvePendingLinks() {
        if (pendingNextUuid == null && pendingPreviousUuid == null) return;
        if (this.tickCount - pendingLinkTick > 1200) {
            pendingNextUuid = null;
            pendingPreviousUuid = null;
            return;
        }
        if (pendingNextUuid != null && this.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            net.minecraft.world.entity.Entity e = sl.getEntity(pendingNextUuid);
            if (e instanceof AbstractRollingStock<?> rs) {
                this.next = rs;
                pendingNextUuid = null;
            }
        }
        if (pendingPreviousUuid != null && this.level() instanceof net.minecraft.server.level.ServerLevel sl) {
            net.minecraft.world.entity.Entity e = sl.getEntity(pendingPreviousUuid);
            if (e instanceof AbstractRollingStock<?> rs) {
                this.previous = rs;
                pendingPreviousUuid = null;
            }
        }
    }

    /**
     * Propagate motion between coupled rolling stock entities by applying a spring force toward
     * the desired follow distance behind the leader. Each cart in a chain only handles its
     * upstream neighbour (the one stored in {@link #previous}); the downstream neighbour will run
     * the same logic in its own tick.
     */
    private void applyCouplingPhysics() {
        AbstractRollingStock<?> leader = this.previous;
        if (leader == null || leader.isRemoved() || !leader.isAlive() || leader.level() != this.level()) return;

        // Don't couple if the leader is more than a few blocks away — the link is broken in practice.
        double dx = leader.getX() - this.getX();
        double dy = leader.getY() - this.getY();
        double dz = leader.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 1e-3 || dist > 6.0) return;

        // Spring correction: positive error pulls follower toward leader; negative pushes apart.
        // Horizontal plane only to preserve gravity behaviour.
        double k = (dist - COUPLING_DISTANCE) * COUPLING_STIFFNESS / dist;
        Vec3 motion = getDeltaMovement();
        setDeltaMovement(motion.x + dx * k, motion.y, motion.z + dz * k);
    }

    private void applyCustomPhysics(LivingEntity controller) {
        // Stock speed is in blocks/sec; convert to per-tick. Apply a rail-based bonus when the
        // train is currently riding on one of our custom rail blocks.
        double railBonus = getCurrentRailSpeedMultiplier();
        double maxSpeed = getMaxSpeed() / 20.0 * railBonus;
        double maxReverse = getMaxReverseSpeed() / 20.0 * railBonus;
        double accel = getAcceleration() / 400.0 * railBonus;   // gentler than per-tick raw acceleration
        double brake = getBreakPower() / 20.0;

        Vec3 motion = getDeltaMovement();
        // Throttle input: positive forward (W), negative reverse (S).
        float throttle = controller.zza;
        // Reject acceleration if the rolling stock has its own fuel/power model and is currently dry.
        // Braking and friction still apply so a runaway cart can be stopped without fuel.
        if (throttle != 0f && !canApplyThrottle()) {
            throttle = 0f;
        }
        // Strafing (A/D) is reserved for switching/horn etc.; ignore for now.

        // Determine the train's forward direction in world-space using the controller yaw,
        // so the player steers along their look direction. The minecart-style track logic
        // already constrains motion to rails when on rails, so this is a no-op when locked.
        float yawRad = (float) Math.toRadians(controller.getYRot());
        Vec3 forward = new Vec3(-Math.sin(yawRad), 0, Math.cos(yawRad));

        // Forward-direction scalar speed (positive = same dir as facing).
        double forwardSpeed = motion.x * forward.x + motion.z * forward.z;

        if (throttle > 0.01f) {
            // Accelerate forward.
            forwardSpeed = Math.min(forwardSpeed + accel * throttle, maxSpeed);
        } else if (throttle < -0.01f) {
            // If still rolling forward, brake first; once stopped, accelerate in reverse.
            if (forwardSpeed > 0) {
                forwardSpeed = Math.max(forwardSpeed - brake / 20.0, 0);
            } else {
                forwardSpeed = Math.max(forwardSpeed - accel * -throttle, -maxReverse);
            }
        } else {
            // Coasting friction.
            double friction = 0.99;
            forwardSpeed *= friction;
            if (Math.abs(forwardSpeed) < 0.001) forwardSpeed = 0;
        }

        // Compose the new horizontal motion from the chosen forward speed.
        double vx = forward.x * forwardSpeed;
        double vz = forward.z * forwardSpeed;
        setDeltaMovement(vx, motion.y, vz);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        readFromNBT(tag);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        writeToNBT(tag);
    }

    @Nullable
    private UUID pendingNextUuid;
    @Nullable
    private UUID pendingPreviousUuid;
    /** Tick when pending links were loaded; orphans that never resolve expire after 60s. */
    private int pendingLinkTick = 0;

    protected void readFromNBT(CompoundTag nbt) {
        if (nbt.hasUUID("owner")) {
            this.owner = nbt.getUUID("owner");
        }
        if (nbt.hasUUID("link_next")) this.pendingNextUuid = nbt.getUUID("link_next");
        if (nbt.hasUUID("link_previous")) this.pendingPreviousUuid = nbt.getUUID("link_previous");
        if (this.pendingNextUuid != null || this.pendingPreviousUuid != null) {
            this.pendingLinkTick = this.tickCount;
        }
        if (nbt.contains("name", 8)) {
            this.name = nbt.getString("name");
        }
        if (nbt.contains("restriction", 99)) {
            int ord = nbt.getInt("restriction");
            if (ord >= 0 && ord < EnumRestriction.values().length) {
                this.restriction = EnumRestriction.values()[ord];
            }
        }
        this.activeSkin = nbt.getInt("active_skin");
        this.travelDistance = nbt.getDouble("travel_distance");
        this.atoInstalled = nbt.getBoolean("atoInstalled");
        this.wmtcInstalled = nbt.getBoolean("wmtcInstalled");

        IItemHandler inventory = getInventory(null);
        if (inventory instanceof INBTSerializable<?> serializable) {
            CompoundTag invTag = nbt.getCompound("inventory");
            ((INBTSerializable<CompoundTag>) serializable).deserializeNBT(this.registryAccess(), invTag);
        }

        IFluidHandler fluidHandler = getFluidTank(null);
        if (fluidHandler instanceof INBTSerializable<?> serializable) {
            CompoundTag fluidTag = nbt.getCompound("fluid_tank");
            ((INBTSerializable<CompoundTag>) serializable).deserializeNBT(this.registryAccess(), fluidTag);
        }
    }

    protected void writeToNBT(CompoundTag nbt) {
        if (this.owner != null) {
            nbt.putUUID("owner", this.owner);
        }
        if (this.next != null) nbt.putUUID("link_next", this.next.getUUID());
        if (this.previous != null) nbt.putUUID("link_previous", this.previous.getUUID());
        if (this.name != null) {
            nbt.putString("name", this.name);
        }
        nbt.putInt("restriction", this.restriction.ordinal());
        nbt.putInt("active_skin", this.activeSkin);
        nbt.putDouble("travel_distance", this.travelDistance);
        nbt.putBoolean("atoInstalled", this.atoInstalled);
        nbt.putBoolean("wmtcInstalled", this.wmtcInstalled);

        IItemHandler inventory = getInventory(null);
        if (inventory instanceof INBTSerializable<?> serializable) {
            CompoundTag invTag = ((INBTSerializable<CompoundTag>) serializable).serializeNBT(this.registryAccess());
            nbt.put("inventory", invTag);
        }

        IFluidHandler fluidHandler = getFluidTank(null);
        if (fluidHandler instanceof INBTSerializable<?> serializable) {
            CompoundTag fluidTag = ((INBTSerializable<CompoundTag>) serializable).serializeNBT(this.registryAccess());
            nbt.put("fluid_tank", fluidTag);
        }
    }

    @Override
    public @NotNull InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack holdingItem = player.getItemInHand(hand);
        if (!holdingItem.isEmpty() && handlePlayerClickWithItem(player, hand, holdingItem, player.position())) {
            return InteractionResult.SUCCESS;
        }
        if (!player.isShiftKeyDown()) {
            for (PassengerSeat seat : this.seats) {
                if (seat.isFree()) {
                    if (player.startRiding(this)) {
                        seat.setCurrentUser(player);
                        traincraft.admin.TCAdmin.logWagon(this);
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }
        if (canPlayerOpenGuiOrContainer(player)) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public @NotNull Type getMinecartType() {
        return Type.RIDEABLE;
    }

    @Override
    protected boolean canAddPassenger(@NotNull Entity passenger) {
        return this.seats.stream().anyMatch(PassengerSeat::isFree);
    }

    public void ejectPassengers() {
        super.ejectPassengers();
        this.seats.forEach(seat -> seat.setCurrentUser(null));
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        this.seats.stream().filter(s -> s.isUsedBy(passenger)).forEach(s -> s.setCurrentUser(null));
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.seats.stream()
            .filter(PassengerSeat::isControllingSeat)
            .map(PassengerSeat::getCurrentUser)
            .filter(e -> e instanceof LivingEntity)
            .map(e -> (LivingEntity) e)
            .findFirst()
            .orElse(null);
    }

    /**
     * Whether this rolling stock currently has the fuel/power required to accelerate.
     * Default rolling stock without an internal fuel model (carts, bogies) always returns true,
     * so they coast freely when pushed by a powered locomotive.
     */
    public boolean canApplyThrottle() {
        return true;
    }

    /**
     * Status line shown above the driver's hotbar (e.g. fuel/water levels). Returning null
     * suppresses the message for stock that has nothing meaningful to report.
     */
    @Nullable
    public net.minecraft.network.chat.Component statusForDriver() {
        return null;
    }

    @Override
    public double getAcceleration() {
        return 0.0;
    }

    @Override
    public double getBreakPower() {
        return 0.0;
    }

    @Override
    public double getMaxSpeed() {
        return 0.0;
    }

    @Override
    public double getMaxReverseSpeed() {
        return 0.0;
    }

    @Override
    public double getMass() {
        return 1000.0;
    }

    @Override
    public boolean canLinkToAnotherRollingStock(AbstractRollingStock<?> other, @Nullable Player linker) {
        return false;
    }

    @Override
    public void linkToAnotherRollingStock(AbstractRollingStock<?> other, @Nullable Player linker) {
    }

    @Override
    public boolean canPlayerOpenGuiOrContainer(Player player) {
        if (this.restriction == EnumRestriction.PRIVATE || this.restriction == EnumRestriction.SEATS_ONLY) {
            if (this.owner == null || !player.getUUID().equals(this.owner)) {
                return false;
            }
        }
        return this.distanceToSqr(player) <= 64.0;
    }

    @Override
    public boolean handlePlayerClickWithItem(Player player, InteractionHand hand, ItemStack stack, Vec3 hitVector) {
        // Common interaction: a connector item links two rolling stock entities together.
        if (stack.getItem() instanceof traincraft.items.ItemConnector) {
            traincraft.items.ItemConnector.handleEntityClick(this, player, hand, stack);
            return true;
        }
        // ATO card / wireless transmitter install (upstream: loco inventory slots;
        // no loco GUI yet, so click-to-install with the same flags).
        if (stack.getItem() instanceof traincraft.items.ItemATOCard && !trainIsATOSupported()) {
            this.atoInstalled = true;
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return true;
        }
        if (stack.getItem() instanceof traincraft.items.ItemWirelessTransmitter
                && !trainIsWMTCSupported()) {
            this.wmtcInstalled = true;
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return true;
        }
        return false;
    }

    /** Stock with factory W-MTC (upstream hardcoded list). */
    private static final java.util.Set<String> WMT_BUILTIN = java.util.Set.of(
            "locomotive_diesel_sd_40", "locomotive_electric_bp_4", "locomotive_diesel_class_66",
            "locomotive_electric_br_185", "locomotive_electric_cd_151",
            "locomotive_diesel_dd_35_a", "locomotive_electric_ice_1",
            "locomotive_electric_high_speed_zero_ed", "locomotive_electric_e_103",
            "locomotive_diesel_v_60_db", "locomotive_diesel_cd_742",
            "locomotive_electric_vl_10", "locomotive_electric_tram_ny",
            "locomotive_diesel_ic_4_dsb_mg", "locomotive_diesel_sd_70");

    /** Stock with factory ATO (upstream hardcoded list). */
    private static final java.util.Set<String> ATO_BUILTIN = java.util.Set.of(
            "locomotive_electric_high_speed_zero_ed", "locomotive_electric_tram_ny",
            "locomotive_electric_ice_1", "locomotive_diesel_ic_4_dsb_mg");

    private boolean atoInstalled = false;
    private boolean wmtcInstalled = false;

    public boolean trainIsWMTCSupported() {
        return this.wmtcInstalled || WMT_BUILTIN.contains(entityId());
    }

    public boolean trainIsATOSupported() {
        return this.atoInstalled || ATO_BUILTIN.contains(entityId());
    }
    private String entityId() {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.getType())
                .getPath();
    }

    /**
     * Driver key pressed while riding (1.7.10 codes): 7 = vehicle GUI (R),
     * 8 = horn (H), 9 = work GUI (F). Subclasses open their own menus.
     */
    public void pressKey(int key, net.minecraft.server.level.ServerPlayer player) {
        if (key == 8) {
            playHorn();
        } else if (key == 7) {
            openVehicleMenu(player);
        } else if (key == 9) {
            openWorkMenu(player);
        }
    }

    /** Per-type inventory screen; base stock has none. */
    protected void openVehicleMenu(net.minecraft.server.level.ServerPlayer player) {
    }

    /** Work GUI for work carts and builders; base stock has none. */
    protected void openWorkMenu(net.minecraft.server.level.ServerPlayer player) {
    }

    @FunctionalInterface
    protected interface MenuFactory<T extends net.minecraft.world.inventory.AbstractContainerMenu> {
        T create(net.minecraft.world.inventory.MenuType<T> type, int containerId,
                 net.minecraft.world.entity.player.Inventory inventory, AbstractRollingStock<?> stock);
    }

    /** Open an entity-bound menu, syncing the entity id in the open data. */
    protected <T extends net.minecraft.world.inventory.AbstractContainerMenu> void openStockMenu(
            net.minecraft.server.level.ServerPlayer player, net.minecraft.world.inventory.MenuType<T> type,
            MenuFactory<T> factory, net.minecraft.network.chat.Component title) {
        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                (containerId, inventory, p) -> factory.create(type, containerId, inventory, this),
                title),
                buf -> buf.writeInt(this.getId()));
    }

    /** Forney Red uses its own slot layout (regen-safe eid check; generated class holds no logic). */
    public boolean isForney() {
        return entityId().equals("locomotive_steam_forney_red");
    }

    public void registerSkins(Map<String, net.minecraft.resources.ResourceLocation> skinMap) {
        this.skins.putAll(skinMap);
    }

    private static final float[] ZERO_OFFSET = {0, 0, 0};
    private static final float[] UNIT_SCALE = {1, 1, 1};

    /** Converted-model asset ({@code traincraft:tmt/<name>.json}), or null while this stock has none. */
    public net.minecraft.resources.ResourceLocation getTmtModel() {
        return null;
    }

    /** 1.7.10 {@code modelOffsets()}; shared constants, never mutate. */
    public float[] getModelOffset() {
        return ZERO_OFFSET;
    }

    /** 1.7.10 {@code modelRotations()} in degrees; shared constants, never mutate. */
    public float[] getModelRotation() {
        return ZERO_OFFSET;
    }

    /** 1.7.10 {@code getRenderScale()}; shared constants, never mutate. */
    public float[] getModelScale() {
        return UNIT_SCALE;
    }

    /** Runtime pose in degrees {x, y, z} for a converted animated part; zeros rest it. */
    public float[] getAnimatedAngle(String part) {
        return ZERO_OFFSET;
    }

    public void registerSeats(List<PassengerSeat> seatList) {
        this.seats.addAll(seatList);
    }

    public void addAxes(List<Vec3> axisList) {
        this.axes.addAll(axisList);
    }

    @Nullable
    public UUID getOwner() {
        return this.owner;
    }

    public A setOwner(UUID owner) {
        this.owner = owner;
        return self();
    }

    @Nullable
    public String getRollingStockName() {
        return this.name;
    }

    public A setRollingStockName(String name) {
        this.name = name;
        return self();
    }

    public EnumRestriction getRestriction() {
        return this.restriction;
    }

    public A setRestriction(EnumRestriction restriction) {
        this.restriction = restriction;
        return self();
    }

    public int getActiveSkinId() {
        return this.entityData.get(DATA_SKIN_ID);
    }

    public void setActiveSkin(int skinId) {
        this.entityData.set(DATA_SKIN_ID, skinId);
    }

    public int getNextSkinId() {
        int nextId = getActiveSkinId() + 1;
        if (this.skins.size() > nextId) {
            return nextId;
        }
        return 0;
    }

    public double getTravelDistance() {
        return this.travelDistance;
    }

    @Nullable
    public Map.Entry<String, net.minecraft.resources.ResourceLocation> getActiveSkin() {
        int id = getActiveSkinId();
        if (this.skins.size() > id) {
            return (Map.Entry<String, net.minecraft.resources.ResourceLocation>) this.skins.entrySet().toArray()[id];
        } else if (!this.skins.isEmpty()) {
            return (Map.Entry<String, net.minecraft.resources.ResourceLocation>) this.skins.entrySet().toArray()[0];
        }
        return null;
    }

    @Nullable
    public AbstractRollingStock<?> getNext() {
        return this.next;
    }

    @Nullable
    public AbstractRollingStock<?> getPrevious() {
        return this.previous;
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        // Break coupling links bidirectionally so unloaded carts can be garbage-collected.
        if (this.next != null) {
            if (this.next.previous == this) this.next.previous = null;
            this.next = null;
        }
        if (this.previous != null) {
            if (this.previous.next == this) this.previous.next = null;
            this.previous = null;
        }
        if (!this.level().isClientSide && reason == Entity.RemovalReason.KILLED) {
            traincraft.admin.TCAdmin.deleteWagon(this);
        }
        super.remove(reason);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player killer) {
            net.minecraft.network.chat.Component notice =
                    traincraft.admin.TCAdmin.removalNotice(this, killer);
            if (notice != null) {
                killer.displayClientMessage(notice, false);
            }
        }
        return super.hurt(source, amount);
    }

    public void setNextRollingStock(@Nullable AbstractRollingStock<?> next) {
        this.next = next;
    }

    public void setPreviousRollingStock(@Nullable AbstractRollingStock<?> previous) {
        this.previous = previous;
    }

    public List<Vec3> getAxes() {
        return this.axes;
    }

    public List<PassengerSeat> getSeats() {
        return this.seats;
    }

    @SuppressWarnings("unchecked")
    private A self() {
        return (A) this;
    }

    public enum EnumRestriction {
        PUBLIC,
        SEATS_ONLY,
        PRIVATE
    }
}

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
    private static final EntityDataAccessor<Integer> DATA_MTC_STATUS = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MTC_TYPE = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SPEED_LIMIT = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_NEXT_SPEED = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ATO_STATUS = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_MTC_OVERRIDE = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_OVER_OVERRIDE = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> DATA_DESTINATION = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> DATA_TRAIN_LEVEL = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> DATA_TRAIN_ID = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> DATA_STOP_X = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_STOP_Y = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_STOP_Z = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_STATION_X = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_STATION_Y = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_STATION_Z = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_CHANGE_X = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_CHANGE_Y = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_CHANGE_Z = SynchedEntityData.defineId(AbstractRollingStock.class, EntityDataSerializers.FLOAT);

    @Nullable
    private UUID owner;
    @Nullable
    private String name;
    private EnumRestriction restriction = EnumRestriction.PUBLIC;
    private final List<Map.Entry<String, net.minecraft.resources.ResourceLocation>> skinsList = new ArrayList<>();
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
    private traincraft.sound.TCSoundTable.SoundSet cachedSoundSet;
    private boolean soundSetResolved;
    private final List<Vec3> axes = new ArrayList<>();
    private final List<PassengerSeat> seats = new ArrayList<>();
    // MTC server-only state (never synced; HUD reads the synced items above).
    private String serverUUID = "";
    private String currentSignalBlock = "";
    private boolean enforceSpeedLimits = false;
    private boolean parkingBrake = false;
    private boolean stationStop = false;
    private boolean overspeedBraking = false;
    private int overspeedTicks = 0;

    protected AbstractRollingStock(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SKIN_ID, 0);
        builder.define(DATA_RESTRICTION, 0);
        builder.define(DATA_MTC_STATUS, 0);
        builder.define(DATA_MTC_TYPE, 0);
        builder.define(DATA_SPEED_LIMIT, 0);
        builder.define(DATA_NEXT_SPEED, 0);
        builder.define(DATA_ATO_STATUS, 0);
        builder.define(DATA_MTC_OVERRIDE, false);
        builder.define(DATA_OVER_OVERRIDE, false);
        builder.define(DATA_DESTINATION, "");
        builder.define(DATA_TRAIN_LEVEL, "0");
        builder.define(DATA_TRAIN_ID, "");
        builder.define(DATA_STOP_X, 0f);
        builder.define(DATA_STOP_Y, 0f);
        builder.define(DATA_STOP_Z, 0f);
        builder.define(DATA_STATION_X, 0f);
        builder.define(DATA_STATION_Y, 0f);
        builder.define(DATA_STATION_Z, 0f);
        builder.define(DATA_CHANGE_X, 0f);
        builder.define(DATA_CHANGE_Y, 0f);
        builder.define(DATA_CHANGE_Z, 0f);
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
        double snowy = snowyMultiplier(state);
        if (snowy != 1.0) {
            return this.cachedRailMultiplier = snowy;
        }
        if (state.getBlock() instanceof traincraft.blocks.rail.BlockTCCurvedRail curved) {
            return this.cachedRailMultiplier = curved.getSpeedMultiplier();
        }
        if (state.getBlock() instanceof traincraft.blocks.rail.BlockTCRail rail) {
            return this.cachedRailMultiplier = rail.getSpeedMultiplier();
        }
        // Some rails sit one block below the entity's bounding box origin.
        net.minecraft.world.level.block.state.BlockState below = this.level().getBlockState(this.blockPosition().below());
        double snowyBelow = snowyMultiplier(below);
        if (snowyBelow != 1.0) {
            return this.cachedRailMultiplier = snowyBelow;
        }
        if (below.getBlock() instanceof traincraft.blocks.rail.BlockTCCurvedRail curved) {
            return this.cachedRailMultiplier = curved.getSpeedMultiplier();
        }
        if (below.getBlock() instanceof traincraft.blocks.rail.BlockTCRail rail) {
            return this.cachedRailMultiplier = rail.getSpeedMultiplier();
        }
        return this.cachedRailMultiplier = 1.0;
    }

    private static double snowyMultiplier(net.minecraft.world.level.block.state.BlockState state) {
        if (state.getBlock() instanceof traincraft.blocks.rail.BlockSpecialTrack track) {
            return switch (track.kind()) {
                case SNOWY_STEEL -> 1.5;
                case SNOWY_COPPER -> 1.2;
                default -> 1.0;
            };
        }
        return 1.0;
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
        traincraft.blocks.rail.TcRailSteering.steer(this);
        tickSounds();
        tickMtc();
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
        if (!this.soundSetResolved) {
            this.cachedSoundSet = traincraft.sound.TCSoundTable.forEntity(
                    net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.getType())
                            .getPath());
            this.soundSetResolved = true;
        }
        return this.cachedSoundSet;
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

        // Links break past 6 blocks (spec): unlink both sides instead of
        // letting a stale far link spring back to life if trains re-approach.
        double dx = leader.getX() - this.getX();
        double dy = leader.getY() - this.getY();
        double dz = leader.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 1e-3) return;
        if (dist > 6.0) {
            this.setPreviousRollingStock(null);
            if (leader.getNext() == this) leader.setNextRollingStock(null);
            return;
        }

        // Spring correction: positive error pulls follower toward leader; negative pushes apart.
        // Horizontal plane only to preserve gravity behaviour.
        double k = (dist - COUPLING_DISTANCE) * COUPLING_STIFFNESS / dist;
        Vec3 motion = getDeltaMovement();
        setDeltaMovement(motion.x + dx * k, motion.y, motion.z + dz * k);
    }

    private void applyCustomPhysics(LivingEntity controller) {
        // Stock speed is in blocks/sec; convert to per-tick. Apply a rail-based bonus when the
        // train is currently riding on one of our custom rail blocks.
        // Upstream REAL_TRAIN_SPEED divides by 2, arcade by 6: real runs 3x arcade.
        double railBonus = getCurrentRailSpeedMultiplier();
        double speedRatio = traincraft.config.TCConfig.REAL_TRAIN_SPEED.get() ? 1.0 : 1.0 / 3.0;
        double maxSpeed = getMaxSpeed() / 20.0 * railBonus * speedRatio * this.speedLimiter;
        double maxReverse = getMaxReverseSpeed() / 20.0 * railBonus * speedRatio * this.speedLimiter;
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
                setRestriction(EnumRestriction.values()[ord]);
            }
        }
        if (nbt.contains("active_skin", 99)) {
            setActiveSkin(nbt.getInt("active_skin"));
        }
        this.travelDistance = nbt.getDouble("travel_distance");
        this.atoInstalled = nbt.getBoolean("atoInstalled");
        this.wmtcInstalled = nbt.getBoolean("wmtcInstalled");
        if (nbt.contains("speedLimiter", 99)) {
            setSpeedLimiter(nbt.getFloat("speedLimiter"));
        }
        setMtcStatus(nbt.getInt("mtcStatus"));
        setMtcType(nbt.getInt("mtcType"));
        setSpeedLimit(nbt.getInt("speedLimit"));
        setNextSpeedLimit(nbt.getInt("nextSpeedLimit"));
        setAtoStatus(nbt.getInt("atoStatus"));
        setMtcOverride(nbt.getBoolean("mtcOverride"));
        setOverspeedOverride(nbt.getBoolean("overOverride"));
        if (nbt.contains("destination", 8)) setDestination(nbt.getString("destination"));
        if (nbt.contains("trainLevel", 8)) setTrainLevel(nbt.getString("trainLevel"));
        if (nbt.contains("trainID", 8)) setTrainID(nbt.getString("trainID"));
        setStopPoint(nbt.getDouble("stopX"), nbt.getDouble("stopY"), nbt.getDouble("stopZ"));
        setStationStop(nbt.getDouble("stationX"), nbt.getDouble("stationY"), nbt.getDouble("stationZ"));
        setSpeedChange(nbt.getDouble("changeX"), nbt.getDouble("changeY"), nbt.getDouble("changeZ"));
        if (nbt.contains("serverUUID", 8)) this.serverUUID = nbt.getString("serverUUID");
        if (nbt.contains("signalBlock", 8)) this.currentSignalBlock = nbt.getString("signalBlock");
        this.enforceSpeedLimits = nbt.getBoolean("enforceSpeedLimits");
        this.parkingBrake = nbt.getBoolean("parkingBrake");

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
        nbt.putInt("restriction", getRestriction().ordinal());
        nbt.putInt("active_skin", getActiveSkinId());
        nbt.putDouble("travel_distance", this.travelDistance);
        nbt.putBoolean("atoInstalled", this.atoInstalled);
        nbt.putBoolean("wmtcInstalled", this.wmtcInstalled);
        nbt.putFloat("speedLimiter", this.speedLimiter);
        nbt.putInt("mtcStatus", getMtcStatus());
        nbt.putInt("mtcType", getMtcType());
        nbt.putInt("speedLimit", getSpeedLimit());
        nbt.putInt("nextSpeedLimit", getNextSpeedLimit());
        nbt.putInt("atoStatus", getAtoStatus());
        nbt.putBoolean("mtcOverride", isMtcOverride());
        nbt.putBoolean("overOverride", isOverspeedOverride());
        nbt.putString("destination", getDestination());
        nbt.putString("trainLevel", getTrainLevel());
        nbt.putString("trainID", getTrainID());
        nbt.putDouble("stopX", getStopX());
        nbt.putDouble("stopY", getStopY());
        nbt.putDouble("stopZ", getStopZ());
        nbt.putDouble("stationX", getStationX());
        nbt.putDouble("stationY", getStationY());
        nbt.putDouble("stationZ", getStationZ());
        nbt.putDouble("changeX", getChangeX());
        nbt.putDouble("changeY", getChangeY());
        nbt.putDouble("changeZ", getChangeZ());
        nbt.putString("serverUUID", this.serverUUID);
        nbt.putString("signalBlock", this.currentSignalBlock);
        nbt.putBoolean("enforceSpeedLimits", this.enforceSpeedLimits);
        nbt.putBoolean("parkingBrake", this.parkingBrake);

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
        // Boarding requires container access (enforces PRIVATE/SEATS_ONLY + distance).
        if (!player.isShiftKeyDown() && passesRestriction(player)) {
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
        if (passesRestriction(player)) {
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
        if (passenger instanceof Player player && !passesRestriction(player)) {
            return false;
        }
        return this.seats.stream().anyMatch(PassengerSeat::isFree);
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (passenger instanceof Player player) {
            this.seats.stream().filter(PassengerSeat::isFree).findFirst()
                .ifPresent(seat -> seat.setCurrentUser(player));
        }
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

    /**
     * True when {@code other} is an ancestor of this stock via the previous-chain,
     * i.e. linking this -&gt; other would close a ring in the same consist.
     * Bounded walk: a pre-existing ring (corrupt saves) terminates the scan.
     */
    protected final boolean inSameConsist(AbstractRollingStock<?> other) {
        var seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for (var cur = this.getPrevious(); cur != null && seen.add(cur); cur = cur.getPrevious()) {
            if (cur == other) return true;
        }
        return false;
    }

    @Override
    public boolean canPlayerOpenGuiOrContainer(Player player) {
        return passesRestriction(player) && this.distanceToSqr(player) <= 64.0;
    }

    /**
     * Ownership check without the distance check, for interact/item paths
     * where vanilla already enforces reach before we are called.
     */
    public boolean passesRestriction(Player player) {
        if (this.restriction == EnumRestriction.PRIVATE || this.restriction == EnumRestriction.SEATS_ONLY) {
            return this.owner != null && player.getUUID().equals(this.owner);
        }
        return true;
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
        if (stack.getItem() instanceof traincraft.items.ItemATOCard && !trainIsATOSupported()
                && (traincraft.config.TCConfig.ALLOW_ATO_ON_STEAMERS.get() || !(this instanceof LocomotiveSteam))
                && passesRestriction(player)) {
            this.atoInstalled = true;
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return true;
        }
        if (stack.getItem() instanceof traincraft.items.ItemWirelessTransmitter
                && !trainIsWMTCSupported() && passesRestriction(player)) {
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
    /** Speed-controller multiplier, 0.1-1.0 (upstream speedLimiter). */
    private float speedLimiter = 1.0f;

    public float getSpeedLimiter() {
        return this.speedLimiter;
    }

    public void setSpeedLimiter(float limiter) {
        this.speedLimiter = Math.max(0.05f, Math.min(1.0f, limiter));
    }

    public boolean trainIsWMTCSupported() {
        return this.wmtcInstalled || WMT_BUILTIN.contains(entityId());
    }

    public boolean trainIsATOSupported() {
        return this.atoInstalled || ATO_BUILTIN.contains(entityId());
    }

    /** Only locomotives run MTC/ATO; wagons carry the fields inertly. */
    public boolean isMtcCapable() {
        return false;
    }

    public int getMtcStatus() {
        return this.entityData.get(DATA_MTC_STATUS);
    }

    public void setMtcStatus(int status) {
        this.entityData.set(DATA_MTC_STATUS, status);
    }

    public int getMtcType() {
        return this.entityData.get(DATA_MTC_TYPE);
    }

    public void setMtcType(int type) {
        this.entityData.set(DATA_MTC_TYPE, type);
    }

    /** Speed limit in km/h, 0 = none. */
    public int getSpeedLimit() {
        return this.entityData.get(DATA_SPEED_LIMIT);
    }

    public void setSpeedLimit(int limit) {
        this.entityData.set(DATA_SPEED_LIMIT, Math.max(0, limit));
    }

    public int getNextSpeedLimit() {
        return this.entityData.get(DATA_NEXT_SPEED);
    }

    public void setNextSpeedLimit(int limit) {
        this.entityData.set(DATA_NEXT_SPEED, Math.max(0, limit));
    }

    public int getAtoStatus() {
        return this.entityData.get(DATA_ATO_STATUS);
    }

    public void setAtoStatus(int status) {
        this.entityData.set(DATA_ATO_STATUS, status);
    }

    public boolean isMtcOverride() {
        return this.entityData.get(DATA_MTC_OVERRIDE);
    }

    public void setMtcOverride(boolean override) {
        this.entityData.set(DATA_MTC_OVERRIDE, override);
    }

    public boolean isOverspeedOverride() {
        return this.entityData.get(DATA_OVER_OVERRIDE);
    }

    public void setOverspeedOverride(boolean override) {
        this.entityData.set(DATA_OVER_OVERRIDE, override);
    }

    public String getDestination() {
        return this.entityData.get(DATA_DESTINATION);
    }

    public void setDestination(String destination) {
        this.entityData.set(DATA_DESTINATION, destination == null ? "" : destination);
    }

    public String getTrainLevel() {
        return this.entityData.get(DATA_TRAIN_LEVEL);
    }

    public void setTrainLevel(String level) {
        this.entityData.set(DATA_TRAIN_LEVEL, level == null ? "0" : level);
    }

    public String getTrainID() {
        return this.entityData.get(DATA_TRAIN_ID);
    }

    public void setTrainID(String id) {
        this.entityData.set(DATA_TRAIN_ID, id == null ? "" : id);
    }

    public double getStopX() {
        return this.entityData.get(DATA_STOP_X);
    }

    public double getStopY() {
        return this.entityData.get(DATA_STOP_Y);
    }

    public double getStopZ() {
        return this.entityData.get(DATA_STOP_Z);
    }

    public void setStopPoint(double x, double y, double z) {
        this.entityData.set(DATA_STOP_X, (float) x);
        this.entityData.set(DATA_STOP_Y, (float) y);
        this.entityData.set(DATA_STOP_Z, (float) z);
    }

    public boolean hasStopPoint() {
        return getStopX() != 0.0 || getStopY() != 0.0 || getStopZ() != 0.0;
    }

    public double getStationX() {
        return this.entityData.get(DATA_STATION_X);
    }

    public double getStationY() {
        return this.entityData.get(DATA_STATION_Y);
    }

    public double getStationZ() {
        return this.entityData.get(DATA_STATION_Z);
    }

    public void setStationStop(double x, double y, double z) {
        this.entityData.set(DATA_STATION_X, (float) x);
        this.entityData.set(DATA_STATION_Y, (float) y);
        this.entityData.set(DATA_STATION_Z, (float) z);
        this.stationStop = false;
    }

    public boolean hasStationStop() {
        return getStationX() != 0.0 || getStationY() != 0.0 || getStationZ() != 0.0;
    }

    public double getChangeX() {
        return this.entityData.get(DATA_CHANGE_X);
    }

    public double getChangeY() {
        return this.entityData.get(DATA_CHANGE_Y);
    }

    public double getChangeZ() {
        return this.entityData.get(DATA_CHANGE_Z);
    }

    public void setSpeedChange(double x, double y, double z) {
        this.entityData.set(DATA_CHANGE_X, (float) x);
        this.entityData.set(DATA_CHANGE_Y, (float) y);
        this.entityData.set(DATA_CHANGE_Z, (float) z);
    }

    public boolean hasSpeedChange() {
        return getChangeX() != 0.0 || getChangeY() != 0.0 || getChangeZ() != 0.0;
    }

    public String getServerUUID() {
        return this.serverUUID;
    }

    public String getSignalBlock() {
        return this.currentSignalBlock;
    }

    public void setSignalBlock(String block) {
        this.currentSignalBlock = block == null ? "" : block;
    }

    public boolean enforcesSpeedLimits() {
        return this.enforceSpeedLimits;
    }

    public void setEnforceSpeedLimits(boolean enforce) {
        this.enforceSpeedLimits = enforce;
    }

    public boolean isParkingBrake() {
        return this.parkingBrake;
    }

    /** Current speed in km/h, derived from motion (upstream DataWatcher 25). */
    public double getSpeedKmh() {
        return this.getDeltaMovement().horizontalDistance() * 20.0 * 3.6;
    }

    private String entityId() {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.getType())
                .getPath();
    }

    /**
     * Driver key pressed while riding (1.7.10 codes): 7 = vehicle GUI (R),
     * 8 = horn (H), 9 = work GUI (F), 16 = ATO toggle (O), 17 = MTC override
     * (T), 18 = overspeed override (L). Subclasses open their own menus.
     */
    public void pressKey(int key, net.minecraft.server.level.ServerPlayer player) {
        // Callers gate access: the key packet only routes keys from the ridden
        // vehicle, and mounting itself requires restriction access.
        if (key == 8) {
            playHorn();
        } else if (key == 7) {
            openVehicleMenu(player);
        } else if (key == 9) {
            openWorkMenu(player);
        } else if (key == 16) {
            toggleAto(player);
        } else if (key == 17) {
            toggleMtcOverride(player);
        } else if (key == 18) {
            toggleOverspeedOverride(player);
        }
    }

    private void toggleAto(net.minecraft.server.level.ServerPlayer player) {
        if (!isMtcCapable()) {
            return;
        }
        if (getMtcStatus() != 0 && getMtcType() == 2 && trainIsATOSupported()) {
            setAtoStatus(getAtoStatus() == 1 ? 0 : 1);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    getAtoStatus() == 1 ? "ATO on" : "ATO off"), true);
        } else {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "ATO unavailable (needs W-MTC + ATO card)"), true);
        }
    }

    private void toggleMtcOverride(net.minecraft.server.level.ServerPlayer player) {
        if (!isMtcCapable()) {
            return;
        }
        boolean on = !isMtcOverride();
        setMtcOverride(on);
        if (on) {
            setMtcStatus(0);
            setSpeedLimit(0);
            setNextSpeedLimit(0);
            setStopPoint(0, 0, 0);
            setStationStop(0, 0, 0);
            setSpeedChange(0, 0, 0);
            setTrainLevel("0");
            disconnectMtc();
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                on ? "MTC override on" : "MTC override off"), true);
    }

    private void toggleOverspeedOverride(net.minecraft.server.level.ServerPlayer player) {
        if (!isMtcCapable() || getMtcStatus() == 0) {
            return;
        }
        setOverspeedOverride(!isOverspeedOverride());
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                isOverspeedOverride() ? "Overspeed override on" : "Overspeed override off"), true);
    }

    /** W-MTC server link attempt; delivery rides the heartbeat. */
    public void attemptConnection(String uuid) {
        this.serverUUID = uuid == null ? "" : uuid;
    }

    public void disconnectMtc() {
        this.serverUUID = "";
        setMtcStatus(0);
    }

    public boolean isMtcConnected() {
        return !this.serverUUID.isEmpty() && traincraft.tile.TilePDMInstructionRadio
                .lookup(this.level(), this.serverUUID) != null;
    }

    /**
     * MTC/ATO enforcement, ported from {@code Locomotive.onUpdate}: overspeed
     * alarm + auto-brake, speed→distance braking, ATO auto-drive with stop
     * braking. Runs for ridden and unridden locomotives alike.
     */
    protected void tickMtc() {
        if (!isMtcCapable() || this.level().isClientSide) {
            return;
        }
        if (getMtcType() == 2 && !this.serverUUID.isEmpty() && !trainIsWMTCSupported()) {
            disconnectMtc();
        }
        if (getMtcType() == 2 && trainIsWMTCSupported() && !this.serverUUID.isEmpty()
                && this.tickCount % 20 == 0) {
            sendHeartbeat("update");
        }
        LivingEntity controller = getControllingPassenger();
        if (controller != null && controller.zza != 0f) {
            this.parkingBrake = false;
        }
        if (this.parkingBrake) {
            Vec3 motion = getDeltaMovement();
            setDeltaMovement(0, motion.y, 0);
            return;
        }
        double kmh = getSpeedKmh();
        int limit = getSpeedLimit();
        boolean overspeed = limit > 0 && kmh > limit && this.enforceSpeedLimits && !isMtcOverride();
        if (overspeed) {
            this.overspeedTicks++;
            if (this.overspeedTicks % 40 == 0) {
                playMtcSound(traincraft.sound.TCSounds.MTC_OVERSPEED.get());
            }
            if (getAtoStatus() == 1 && trainIsATOSupported()) {
                mtcBrake(limit);
            } else if (!isOverspeedOverride() && this.overspeedTicks > 120) {
                this.overspeedBraking = true;
            }
        } else {
            this.overspeedTicks = 0;
        }
        if (this.overspeedBraking) {
            if (!overspeed) {
                this.overspeedBraking = false;
            } else if (getAtoStatus() != 1) {
                mtcBrake(limit);
            }
        }
        double distStop = hasStopPoint() ? distanceTo(getStopX(), getStopY(), getStopZ()) : -1;
        double distStation = hasStationStop() ? distanceTo(getStationX(), getStationY(), getStationZ()) : -1;
        double distChange = hasSpeedChange() ? distanceTo(getChangeX(), getChangeY(), getChangeZ()) : -1;
        if (hasSpeedChange()) {
            if (distChange <= 6) {
                setSpeedLimit(getNextSpeedLimit());
                setSpeedChange(0, 0, 0);
            } else if (distChange < limit && !(distChange < getNextSpeedLimit())) {
                setSpeedLimit((int) Math.round(distChange));
            }
        }
        double stopFloor = getMtcType() == 2 ? 15 : 40;
        if (hasStopPoint() && distStop >= stopFloor && distStop < limit) {
            setSpeedLimit((int) Math.round(distStop));
        }
        if (getAtoStatus() == 1 && trainIsATOSupported() && !isMtcOverride()) {
            driveAto(kmh, distStop, distStation, distChange);
        }
    }

    private void driveAto(double kmh, double distStop, double distStation, double distChange) {
        this.parkingBrake = false;
        boolean nearStop = hasStopPoint() && distStop < kmh;
        boolean nearStation = hasStationStop() && distStation < kmh;
        boolean nearChange = hasSpeedChange() && distChange < kmh;
        if (!nearStop && !nearStation && !nearChange && getSpeedLimit() > 0) {
            mtcAccel(getSpeedLimit());
        }
        if (nearStop) {
            mtcStop(distStop, kmh);
        }
        if (nearStation) {
            mtcStop(distStation, kmh);
        }
        if (nearChange) {
            mtcBrake(getNextSpeedLimit());
        }
        if (hasStopPoint() && distStop < 2 || hasStationStop() && distStation < 2 && !this.stationStop) {
            Vec3 motion = getDeltaMovement();
            setDeltaMovement(0, motion.y, 0);
            this.parkingBrake = true;
            setStopPoint(0, 0, 0);
            setStationStop(0, 0, 0);
            setAtoStatus(0);
            this.stationStop = true;
            sendHeartbeat("stationstopcomplete");
        }
    }

    private double distanceTo(double x, double y, double z) {
        double dx = x - getX();
        double dy = y - getY();
        double dz = z - getZ();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Accelerate along the heading toward a km/h target (upstream accel). */
    private void mtcAccel(int targetKmh) {
        double target = targetKmh / 72.0;
        Vec3 motion = getDeltaMovement();
        double speed = motion.horizontalDistance();
        if (speed >= target) {
            return;
        }
        double step = getAcceleration() / 400.0;
        double next = Math.min(speed + step, target);
        Vec3 heading = speed > 0.001 ? new Vec3(motion.x / speed, 0, motion.z / speed)
                : new Vec3(-Math.sin(Math.toRadians(getYRot())), 0, Math.cos(Math.toRadians(getYRot())));
        setDeltaMovement(heading.x * next, motion.y, heading.z * next);
    }

    /** Brake toward a km/h target (upstream slow). */
    private void mtcBrake(int targetKmh) {
        double target = Math.max(0, targetKmh) / 72.0;
        Vec3 motion = getDeltaMovement();
        double speed = motion.horizontalDistance();
        if (speed <= target) {
            return;
        }
        double step = getBreakPower() / 400.0;
        double next = Math.max(speed - step, target);
        double factor = speed > 0.001 ? next / speed : 0;
        setDeltaMovement(motion.x * factor, motion.y, motion.z * factor);
    }

    /** Proportional stop braking (upstream stop). */
    private void mtcStop(double distance, double kmh) {
        double factor = Math.min(1.0, Math.max(0.0, distance / Math.max(kmh, 1.0)));
        Vec3 motion = getDeltaMovement();
        setDeltaMovement(motion.x * factor, motion.y, motion.z * factor);
    }

    /** MTC alarm at the train's position (upstream: rider-only packet). */
    private void playMtcSound(net.minecraft.sounds.SoundEvent event) {
        this.level().playSound(null, this.blockPosition(), event,
                net.minecraft.sounds.SoundSource.NEUTRAL, 1.0f, 1.0f);
    }

    /** Speed-transmitter chime for the driver. */
    public void mtcNotifySpeedChange() {
        playMtcSound(traincraft.sound.TCSounds.MTC_SPEEDCHANGE.get());
    }

    /** W-MTC heartbeat to the linked radio (upstream sends PDM every 20t). */
    private void sendHeartbeat(String funct) {
        if (this.level().isClientSide || this.serverUUID.isEmpty()) {
            return;
        }
        traincraft.tile.TilePDMInstructionRadio radio =
                traincraft.tile.TilePDMInstructionRadio.lookup(this.level(), this.serverUUID);
        if (radio == null) {
            return;
        }
        com.google.gson.JsonObject payload = new com.google.gson.JsonObject();
        payload.addProperty("funct", funct);
        payload.addProperty("signalBlock", this.currentSignalBlock);
        payload.addProperty("trainLevel", getTrainLevel());
        payload.addProperty("trainName", getDisplayName().getString());
        payload.addProperty("destination", getDestination());
        payload.addProperty("x", getX());
        payload.addProperty("y", getY());
        payload.addProperty("z", getZ());
        payload.addProperty("currentSpeed", getSpeedKmh());
        payload.addProperty("speedOverrideActivated", isOverspeedOverride());
        String id = getTrainID().isEmpty() ? getUUID().toString() : getTrainID();
        radio.onTrainMessage(id, payload.toString());
    }

    /**
     * Inbound PDM dispatch from a radio (upstream {@code receiveMessage}).
     * Functs: destination, message, startrun, response, startlevel2,
     * switchover. Unknown functs are ignored.
     */
    public void receivePdm(String fromUuid, String json) {
        if (this.level().isClientSide) {
            return;
        }
        com.google.gson.JsonObject root;
        try {
            root = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
        } catch (RuntimeException e) {
            return;
        }
        String funct = safeString(root, "funct", "");
        if (funct.isEmpty()) {
            return;
        }
        // Only the linked radio may command this stock; startlevel2 establishes the link.
        if (!"startlevel2".equals(funct) && (fromUuid == null || !fromUuid.equals(this.serverUUID))) {
            return;
        }
        switch (funct) {
            case "destination" -> setDestination(truncate(safeString(root, "destination", getDestination()), 64));
            case "message" -> {
                String text = "Message from W-MTC Server: " + truncate(safeString(root, "message", ""), 256);
                for (net.minecraft.world.entity.Entity passenger : getPassengers()) {
                    if (passenger instanceof net.minecraft.server.level.ServerPlayer player) {
                        player.displayClientMessage(
                                net.minecraft.network.chat.Component.literal(text), false);
                    }
                }
            }
            case "startrun" -> {
                tellRiders("W-MTC: starting run");
                if (trainIsATOSupported()) {
                    setAtoStatus(1);
                }
            }
            case "response" -> {
                setDestination(truncate(safeString(root, "destination", getDestination()), 64));
                if (root.has("speedLimit")) setSpeedLimit(clampSpeed(safeInt(root, "speedLimit", getSpeedLimit())));
                if (root.has("nextSpeedLimit")) setNextSpeedLimit(clampSpeed(safeInt(root, "nextSpeedLimit", getNextSpeedLimit())));
                if (root.has("changeX") || root.has("changeY") || root.has("changeZ")) {
                    setSpeedChange(clampCoord(safeDouble(root, "changeX", getChangeX())),
                            clampCoord(safeDouble(root, "changeY", getChangeY())),
                            clampCoord(safeDouble(root, "changeZ", getChangeZ())));
                }
                if (root.has("endX") || root.has("endY") || root.has("endZ")) {
                    setStopPoint(clampCoord(safeDouble(root, "endX", getStopX())),
                            clampCoord(safeDouble(root, "endY", getStopY())),
                            clampCoord(safeDouble(root, "endZ", getStopZ())));
                }
                if (root.has("stationX") || root.has("stationY") || root.has("stationZ")) {
                    setStationStop(clampCoord(safeDouble(root, "stationX", getStationX())),
                            clampCoord(safeDouble(root, "stationY", getStationY())),
                            clampCoord(safeDouble(root, "stationZ", getStationZ())));
                }
                if (root.has("atoStatus")) setAtoStatus(safeInt(root, "atoStatus", getAtoStatus()) == 1 ? 1 : 0);
                if (root.get("enforceSpeedLimits") instanceof com.google.gson.JsonPrimitive p && p.isBoolean()) {
                    setEnforceSpeedLimits(p.getAsBoolean());
                }
            }
            case "startlevel2" -> {
                this.serverUUID = fromUuid == null ? "" : fromUuid;
                setMtcType(2);
                if (root.has("mtcStatus")) setMtcStatus(Math.max(0, safeInt(root, "mtcStatus", getMtcStatus())));
                if (root.has("speedLimit")) setSpeedLimit(clampSpeed(safeInt(root, "speedLimit", getSpeedLimit())));
                if (root.has("nextSpeedLimit")) {
                    setNextSpeedLimit(clampSpeed(safeInt(root, "nextSpeedLimit", getNextSpeedLimit())));
                }
                if (root.has("changeX") || root.has("changeY") || root.has("changeZ")) {
                    setSpeedChange(clampCoord(safeDouble(root, "changeX", getChangeX())),
                            clampCoord(safeDouble(root, "changeY", getChangeY())),
                            clampCoord(safeDouble(root, "changeZ", getChangeZ())));
                }
                playMtcSound(traincraft.sound.TCSounds.MTC_SPEEDCHANGE.get());
            }
            case "switchover" -> switchoverToTram(fromUuid);
            default -> {
            }
        }
    }

    private static String safeString(com.google.gson.JsonObject root, String key, String fallback) {
        try {
            var el = root.get(key);
            if (el instanceof com.google.gson.JsonPrimitive p && p.isString()) return p.getAsString();
        } catch (RuntimeException ignored) {
        }
        return fallback;
    }

    private static int safeInt(com.google.gson.JsonObject root, String key, int fallback) {
        try {
            var el = root.get(key);
            if (el instanceof com.google.gson.JsonPrimitive p && p.isNumber()) return p.getAsInt();
        } catch (RuntimeException ignored) {
        }
        return fallback;
    }

    private static double safeDouble(com.google.gson.JsonObject root, String key, double fallback) {
        try {
            var el = root.get(key);
            if (el instanceof com.google.gson.JsonPrimitive p && p.isNumber()) {
                double v = p.getAsDouble();
                if (Double.isFinite(v)) return v;
            }
        } catch (RuntimeException ignored) {
        }
        return fallback;
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }

    private static int clampSpeed(int kmh) {
        return Math.max(0, Math.min(300, kmh));
    }

    private static double clampCoord(double v) {
        return Math.max(-30000000.0, Math.min(30000000.0, v));
    }

    /** Yield control to a coupled Tram NY (upstream W-MTC cab switch). */
    private void switchoverToTram(String fromUuid) {
        AbstractRollingStock<?> tram = null;
        if (this.next != null && "locomotive_electric_tram_ny".equals(
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(
                        this.next.getType()).getPath())) {
            tram = this.next;
        } else if (this.previous != null && "locomotive_electric_tram_ny".equals(
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(
                        this.previous.getType()).getPath())) {
            tram = this.previous;
        }
        if (tram == null) {
            return;
        }
        setMtcStatus(0);
        setAtoStatus(0);
        setMtcOverride(true);
        tram.setMtcStatus(1);
        tram.setMtcOverride(false);
        tram.attemptConnection(fromUuid);
    }

    private void tellRiders(String text) {
        for (net.minecraft.world.entity.Entity passenger : getPassengers()) {
            if (passenger instanceof net.minecraft.server.level.ServerPlayer player) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(text), true);
            }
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
        this.skinsList.clear();
        this.skinsList.addAll(this.skins.entrySet());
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
        try {
            return EnumRestriction.values()[Math.max(0, this.entityData.get(DATA_RESTRICTION))];
        } catch (Exception e) {
            return this.restriction;
        }
    }

    public A setRestriction(EnumRestriction restriction) {
        this.restriction = restriction == null ? EnumRestriction.PUBLIC : restriction;
        if (this.entityData != null) {
            this.entityData.set(DATA_RESTRICTION, this.restriction.ordinal());
        }
        return self();
    }

    public int getActiveSkinId() {
        try {
            return Math.max(0, this.entityData.get(DATA_SKIN_ID));
        } catch (Exception e) {
            return 0;
        }
    }

    public void setActiveSkin(int skinId) {
        int clamped = Math.max(0, skinId);
        if (this.entityData != null) {
            this.entityData.set(DATA_SKIN_ID, clamped);
        }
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
        if (!this.skinsList.isEmpty()) {
            return this.skinsList.get(Math.min(getActiveSkinId(), this.skinsList.size() - 1));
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
        if (this.next == next) return;
        if (this.next != null && this.next.previous == this) this.next.previous = null;
        this.next = next;
        if (next != null && next.previous != null && next.previous != this && next.previous.next == next) next.previous.next = null;
    }

    public void setPreviousRollingStock(@Nullable AbstractRollingStock<?> previous) {
        if (this.previous == previous) return;
        if (this.previous != null && this.previous.next == this) this.previous.next = null;
        this.previous = previous;
        if (previous != null && previous.next != null && previous.next != this && previous.next.previous == previous) previous.next.previous = null;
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

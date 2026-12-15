/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.digger;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Self-propelled tunnel borer. Refuel by clicking with refined fuel; F
 * toggles the drill. Upstream bored from a client-only wheel entity with an
 * unenforced start flag; here the digger bores server-side only while
 * started, and the TODO-marked wall-climb is cut (0.6 step height kept).
 */
public class EntityRotativeDigger extends Entity implements traincraft.gui.FlyerInventory {

    private static final EntityDataAccessor<Integer> DATA_FUEL =
            SynchedEntityData.defineId(EntityRotativeDigger.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_START =
            SynchedEntityData.defineId(EntityRotativeDigger.class, EntityDataSerializers.INT);

    private final ItemStackHandler inventory = new ItemStackHandler(14);
    private float damageTaken = 0;

    public EntityRotativeDigger(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_FUEL, 0);
        builder.define(DATA_START, 0);
    }

    public int getFuel() {
        return this.entityData.get(DATA_FUEL);
    }

    private void setFuel(int fuel) {
        this.entityData.set(DATA_FUEL, Math.max(0, fuel));
    }

    public int getStart() {
        return this.entityData.get(DATA_START);
    }

    private void setStart(int start) {
        this.entityData.set(DATA_START, start);
    }

    @Override
    public ItemStackHandler flyerInventory() {
        return this.inventory;
    }

    @Override
    public int flyerFuel() {
        return getFuel();
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || this.level().isClientSide) {
            return super.hurt(source, amount);
        }
        this.damageTaken += amount * 10;
        if (this.damageTaken > 40) {
            boolean creative = source.getEntity() instanceof Player player
                    && player.getAbilities().instabuild;
            if (!creative) {
                this.spawnAtLocation(traincraft.items.TCItems.ROTATIVE_DIGGER.get());
                for (int i = 0; i < this.inventory.getSlots(); i++) {
                    ItemStack stack = this.inventory.getStackInSlot(i);
                    if (!stack.isEmpty()) {
                        this.spawnAtLocation(stack);
                    }
                }
            }
            this.discard();
        }
        return true;
    }

    /** Refined-fuel canister refuels; otherwise mount. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.level().isClientSide && stack.getItem() instanceof traincraft.items.ItemCanister) {
            var stored = traincraft.items.ItemCanister.getStored(stack);
            if (stored.getFluid() == traincraft.liquids.TCLiquids.REFINED_FUEL.get()
                    && stored.getAmount() >= 1000 && !player.getAbilities().instabuild) {
                traincraft.items.ItemCanister.drain(stack, 1000);
                setFuel(getFuel() + 3600);
                return InteractionResult.SUCCESS;
            } else if (stored.getFluid() == traincraft.liquids.TCLiquids.REFINED_FUEL.get()
                    && stored.getAmount() >= 1000) {
                setFuel(getFuel() + 3600);
                return InteractionResult.SUCCESS;
            }
        }
        if (!this.level().isClientSide && !this.isVehicle()) {
            player.startRiding(this);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    /** Driver inventory (upstream GUI existed but its key was unwired). */
    public void openFlyerMenu(net.minecraft.server.level.ServerPlayer player) {
        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                (containerId, inventory, p) -> new traincraft.gui.ContainerFlyerMenu(
                        traincraft.network.TCMenus.DIGGER_MENU.get(), containerId, inventory, this),
                getDisplayName()),
                buf -> buf.writeInt(this.getId()));
    }

    /** F toggles the drill. */
    public void pressKey(int key) {
        if (this.level().isClientSide) {
            return;
        }
        if (key == 9) {
            setStart(getStart() == 1 ? 0 : 1);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        LivingEntity rider = getFirstPassenger() instanceof LivingEntity living ? living : null;
        if (getFuel() > 0 && rider instanceof Player player) {
            double yaw = Math.toRadians(getYRot() + 90);
            double pitch = Math.cos(Math.toRadians(player.getXRot()));
            Vec3 motion = getDeltaMovement();
            setDeltaMovement(motion.x + player.zza * -Math.sin(yaw) * 0.2 * pitch * 0.2 * 0.1,
                    motion.y,
                    motion.z + player.zza * Math.cos(yaw) * 0.2 * pitch * 0.2 * 0.1);
            setYRot(getYRot() + player.xxa * 0.5f);
        }
        if (getFuel() > 0 && this.random.nextBoolean()
                && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                    getX(), getY() - 0.125, getZ(), 1, 0.8, 0.1, 0.8, 0.0);
        }
        Vec3 motion = getDeltaMovement();
        double motionX = clamp(motion.x, 0.2);
        double motionZ = clamp(motion.z, 0.2);
        if (this.random.nextInt(4) == 0 && getFuel() > 0) {
            setFuel(getFuel() - 1);
        }
        if (getFuel() <= 0) {
            motionX *= 0.3;
            motionZ *= 0.3;
        }
        double motionY = motion.y;
        motionX *= 0.74;
        motionY *= 0.95;
        motionZ *= 0.74;
        setDeltaMovement(motionX, motionY, motionZ);
        move(MoverType.SELF, getDeltaMovement());
        // Face the rider's look.
        if (getFuel() > 0 && rider instanceof Player player) {
            Vec3 look = player.getLookAngle();
            double dx = -look.x;
            double dz = -look.z;
            if (dx * dx + dz * dz > 0.0000001) {
                float target = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI);
                float delta = net.minecraft.util.Mth.wrapDegrees(target - getYRot());
                setYRot(getYRot() + net.minecraft.util.Mth.clamp(delta, -20.0f, 20.0f) * 0.2f);
            }
        }
        if (rider != null) {
            rider.setPos(getX(), getY() - 0.3 + rider.getBbHeight() + 1.1, getZ());
            rider.fallDistance = 0;
        }
        if (getStart() == 1 && getFuel() > 0) {
            bore();
        }
    }

    /** Drill one block at the head, plus drill damage around it. */
    private void bore() {
        double yaw = Math.toRadians(getYRot());
        BlockPos head = new BlockPos(
                (int) Math.floor(getX() - Math.sin(yaw) * 5.4 - 0.5),
                (int) Math.floor(getY() + 0.7),
                (int) Math.floor(getZ() + Math.cos(yaw) * 5.4 - 0.5));
        if (this.level() instanceof ServerLevel serverLevel
                && serverLevel.isLoaded(head)
                && !shouldIgnore(serverLevel.getBlockState(head))) {
            serverLevel.destroyBlock(head, true, this);
        }
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(0.4))) {
            if (living != getFirstPassenger()) {
                living.hurt(this.level().damageSources().generic(), 4.0f);
            }
        }
    }

    private static boolean shouldIgnore(BlockState state) {
        if (state.isAir()) {
            return true;
        }
        var block = state.getBlock();
        if (block == Blocks.BEDROCK || block == Blocks.FIRE || block == Blocks.SOUL_FIRE
                || block == Blocks.NETHER_PORTAL || block == Blocks.END_PORTAL
                || block == Blocks.TORCH || block == Blocks.WALL_TORCH
                || block == Blocks.REDSTONE_WIRE) {
            return true;
        }
        if (state.is(BlockTags.PRESSURE_PLATES)) {
            return true;
        }
        return !state.getFluidState().isEmpty();
    }

    private static double clamp(double value, double cap) {
        return Math.max(-cap, Math.min(cap, value));
    }

    /** Drill-head spin while boring. */
    public float[] getAnimatedAngle(String part) {
        if (part.startsWith("box") && getStart() == 1 && getFuel() > 0) {
            return new float[]{(this.tickCount * 9) % 360, 0, 0};
        }
        return new float[3];
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setFuel(tag.getInt("Fuel"));
        setStart(tag.getInt("start"));
        if (tag.contains("inventory", 10)) {
            this.inventory.deserializeNBT(this.registryAccess(), tag.getCompound("inventory"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Fuel", getFuel());
        tag.putInt("start", getStart());
        tag.put("inventory", this.inventory.serializeNBT(this.registryAccess()));
    }
}

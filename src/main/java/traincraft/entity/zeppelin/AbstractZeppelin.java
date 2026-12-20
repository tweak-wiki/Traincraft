/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.zeppelin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Flyable airship: discrete altitude machine (climb/fall/hover), rider-look
 * thrust, furnace-fuel gauge, TNT bombing. Buoyancy sampling is cut: upstream
 * overwrote motionY with the altitude machine every tick anyway.
 */
public abstract class AbstractZeppelin extends Entity implements traincraft.gui.FlyerInventory {

    private static final EntityDataAccessor<Integer> DATA_FUEL =
            SynchedEntityData.defineId(AbstractZeppelin.class, EntityDataSerializers.INT);

    private final ItemStackHandler inventory = new ItemStackHandler(14);
    private boolean altitude = false;
    private boolean idle = false;
    private int bombCooldown = 0;
    private float damageTaken = 0;

    protected AbstractZeppelin(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Item dropped when shot down. */
    protected abstract Item dropItem();

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_FUEL, 0);
    }

    public int getFuel() {
        return this.entityData.get(DATA_FUEL);
    }

    private void setFuel(int fuel) {
        this.entityData.set(DATA_FUEL, Math.max(0, fuel));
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
                this.spawnAtLocation(dropItem());
                // Deviation: upstream voided the 14 cargo slots; freight drops, so this does too.
                for (int i = 0; i < this.inventory.getSlots(); i++) {
                    ItemStack stack = this.inventory.getStackInSlot(i);
                    if (!stack.isEmpty()) {
                        this.spawnAtLocation(stack);
                    }
                }
            }
            this.discard();
            return true;
        }
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && !this.isVehicle()) {
            player.startRiding(this);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    /** Driver inventory (upstream key 7). */
    public void openFlyerMenu(net.minecraft.server.level.ServerPlayer player) {
        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                (containerId, inventory, p) -> new traincraft.gui.ContainerFlyerMenu(
                        traincraft.network.TCMenus.ZEPPELIN_MENU.get(), containerId, inventory, this),
                getDisplayName()),
                buf -> buf.writeInt(this.getId()));
    }

    /** Driver keys (upstream codes): 0 up (Y), 2 down (X), 6 hover (C), 9 bomb (F). */
    public void pressKey(int key) {
        if (this.level().isClientSide) {
            return;
        }
        if (key == 0) {
            if (getFuel() > 0 && getY() < this.level().getMaxBuildHeight()) {
                this.altitude = true;
                this.idle = false;
            }
        } else if (key == 2) {
            this.altitude = false;
            this.idle = false;
        } else if (key == 6) {
            this.altitude = false;
            this.idle = true;
        } else if (key == 9) {
            dropBomb();
        }
    }

    private void dropBomb() {
        if (!(getFirstPassenger() instanceof LivingEntity) || this.bombCooldown > 0) {
            return;
        }
        for (int i = 0; i < this.inventory.getSlots(); i++) {
            ItemStack stack = this.inventory.getStackInSlot(i);
            if (stack.is(Items.TNT)) {
                var tnt = new net.minecraft.world.entity.item.PrimedTnt(
                        this.level(), getX(), getY() - 1, getZ(), null);
                this.level().addFreshEntity(tnt);
                this.level().playSound(null, blockPosition(),
                        net.minecraft.sounds.SoundEvents.TNT_PRIMED,
                        net.minecraft.sounds.SoundSource.NEUTRAL, 1.0f, 1.0f);
                stack.shrink(1);
                this.inventory.setStackInSlot(i, stack);
                this.bombCooldown = 100;
                return;
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.bombCooldown > 0) {
            this.bombCooldown--;
        }
        // Slot 0 refuels from furnace fuels.
        ItemStack fuelStack = this.inventory.getStackInSlot(0);
        if (!fuelStack.isEmpty()) {
            int burn = fuelStack.getBurnTime(null);
            int fuel = getFuel();
            if (burn > 0 && fuel < 1000) {
                setFuel(Math.min(1000, fuel + burn));
                fuelStack.shrink(1);
                this.inventory.setStackInSlot(0, fuelStack);
            }
        }
        if (getFuel() > 0 && this.random.nextBoolean()
                && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                    getX(), getY() - 0.125, getZ(), 1, 0.8, 0.1, 0.8, 0.0);
        }
        // Rider-look thrust.
        if (getFirstPassenger() instanceof LivingEntity rider && rider.zza > 0 && getFuel() > 0) {
            double yaw = Math.toRadians(rider.getYRot());
            Vec3 motion = getDeltaMovement();
            setDeltaMovement(motion.x - Math.sin(yaw) * 0.0035,
                    motion.y, motion.z + Math.cos(yaw) * 0.0035);
        }
        if (this.random.nextInt(4) == 0 && getFuel() > 0) {
            setFuel(getFuel() - 1);
        }
        // Altitude machine. No fuel: no climb, no free hover — sink.
        if (getFuel() <= 0) {
            this.altitude = false;
        }
        Vec3 motion = getDeltaMovement();
        double motionY;
        if (this.altitude && getY() < this.level().getMaxBuildHeight()) {
            motionY = 0.051;
        } else if ((!this.idle && !this.altitude)
                || getFuel() <= 0
                || (getY() > this.level().getMaxBuildHeight() && !this.idle)) {
            motionY = -0.021;
        } else {
            motionY = 0;
        }
        double motionX = clamp(motion.x, 0.3);
        double motionZ = clamp(motion.z, 0.3);
        if (onGround()) {
            motionX *= 0.5;
            motionY *= 0.5;
            motionZ *= 0.5;
        }
        setDeltaMovement(motionX, motionY, motionZ);
        move(MoverType.SELF, getDeltaMovement());
        if (!horizontalCollision
                && getDeltaMovement().horizontalDistance() < 0.25) {
            Vec3 slowed = getDeltaMovement();
            setDeltaMovement(slowed.x * 0.99, slowed.y * 0.95, slowed.z * 0.99);
        }
        // Shove other zeppelins aside.
        for (AbstractZeppelin other : this.level().getEntitiesOfClass(AbstractZeppelin.class,
                getBoundingBox().inflate(0.2, 0.0, 0.2))) {
            if (other != this) {
                other.push(this);
            }
        }
        // Face the movement bearing.
        double dx = getX() - this.xo;
        double dz = getZ() - this.zo;
        if (dx * dx + dz * dz > 0.001) {
            float target = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI);
            float delta = net.minecraft.util.Mth.wrapDegrees(target - getYRot());
            setYRot(getYRot() + net.minecraft.util.Mth.clamp(delta, -40.0f, 40.0f));
        }
        // Seat the rider ahead of center.
        if (getFirstPassenger() instanceof LivingEntity rider) {
            double yaw = Math.toRadians(getYRot());
            rider.setPos(getX() + Math.cos(yaw) * 0.6,
                    getY() - 0.3 + rider.getBbHeight(), getZ() + Math.sin(yaw) * 0.6);
            rider.fallDistance = 0;
        }
    }

    private static double clamp(double value, double cap) {
        return Math.max(-cap, Math.min(cap, value));
    }

    /** Propeller spin for the baked animation vars. */
    public float[] getAnimatedAngle(String part) {
        float spin = (this.tickCount * 12) % 360;
        if (part.contains("Propeller")) {
            return new float[]{spin, 0, 0};
        }
        if (part.startsWith("zepSides[")) {
            return new float[]{0, 0, spin};
        }
        return new float[3];
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setFuel(tag.getInt("Fuel"));
        this.altitude = tag.getBoolean("altitude");
        this.idle = tag.getBoolean("idle");
        if (tag.contains("inventory", 10)) {
            this.inventory.deserializeNBT(this.registryAccess(), tag.getCompound("inventory"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Fuel", getFuel());
        tag.putBoolean("altitude", this.altitude);
        tag.putBoolean("idle", this.idle);
        tag.put("inventory", this.inventory.serializeNBT(this.registryAccess()));
    }
}

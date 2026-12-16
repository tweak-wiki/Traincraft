/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.bogie;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import traincraft.Traincraft;
import traincraft.api.AbstractRollingStock;

public class EntityBogie extends AbstractRollingStock<EntityBogie> {
    
    // Reference to the main train entity this bogie is attached to
    private AbstractRollingStock<?> mainTrain;
    
    // Position offset from the main train
    private Vec3 positionOffset = Vec3.ZERO;
    
    // Distance behind the main train this bogie should follow at
    private double followDistance = 1.5;
    
    public EntityBogie(EntityType<?> type, Level level) {
        super(type, level);
        // Bogie-specific initialization
        registerSkins(new java.util.LinkedHashMap<>(java.util.Map.of("default", skin("bettendorf_trucks.png"))));
    }
    
    @Override
    public void tick() {
        super.tick();
        
        // Only run on server side
        if (this.level().isClientSide) {
            return;
        }
        
        // Follow the main train if linked; drop the reference once it is gone or elsewhere.
        if (this.mainTrain != null
                && (!this.mainTrain.isAlive() || this.mainTrain.level() != this.level())) {
            this.mainTrain = null;
        }
        if (this.mainTrain != null) {
            this.followMainTrain();
        }
    }
    
    /**
     * Make this bogie follow the main train entity
     */
    private void followMainTrain() {
        Vec3 base = this.mainTrain.position();
        double dx = base.x + this.positionOffset.x - this.getX();
        double dy = base.y + this.positionOffset.y - this.getY();
        double dz = base.z + this.positionOffset.z - this.getZ();
        double distSq = dx * dx + dy * dy + dz * dz;
        if (distSq > 64.0) return; // leash: derailed bogie stays put instead of flying across the map
        double dist = Math.sqrt(distSq);
        if (dist > 0.1) {
            double step = Math.min(dist * 0.1, 0.5) / dist;
            this.setDeltaMovement(dx * step, dy * step, dz * step);
        }
        double horizontalSq = dx * dx + dz * dz;
        if (horizontalSq > 0.01) {
            this.setYRot((float) Math.toDegrees(Math.atan2(-dx, dz)));
        }
    }
    
    /**
     * Link this bogie to a main train entity
     */
    public void linkToMainTrain(AbstractRollingStock<?> mainTrain, Vec3 offset) {
        this.mainTrain = mainTrain;
        this.positionOffset = offset;
    }
    
    /**
     * Get the main train this bogie is linked to
     */
    public AbstractRollingStock<?> getMainTrain() {
        return this.mainTrain;
    }
    
    @Override
    protected void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        double ox = nbt.getDouble("positionOffsetX");
        double oy = nbt.getDouble("positionOffsetY");
        double oz = nbt.getDouble("positionOffsetZ");
        if (Double.isFinite(ox) && Double.isFinite(oy) && Double.isFinite(oz)
            && (ox != 0.0 || oy != 0.0 || oz != 0.0)) {
            this.positionOffset = new Vec3(ox, oy, oz);
        }
        double follow = nbt.getDouble("followDistance");
        if (follow > 0.0 && Double.isFinite(follow)) {
            this.followDistance = follow;
        }
    }
    
    @Override
    protected void writeToNBT(CompoundTag nbt) {
        super.writeToNBT(nbt);
        if (this.positionOffset != null && this.positionOffset.lengthSqr() > 0.0) {
            nbt.putDouble("positionOffsetX", this.positionOffset.x);
            nbt.putDouble("positionOffsetY", this.positionOffset.y);
            nbt.putDouble("positionOffsetZ", this.positionOffset.z);
        }
        if (this.followDistance != 1.5) {
            nbt.putDouble("followDistance", this.followDistance);
        }
    }
    
    // Bogies don't have their own acceleration, they follow the main train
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
        return 0.0; // Bogies don't have independent max speed
    }
    
    @Override
    public double getMaxReverseSpeed() {
        return 0.0;
    }
    
    // Bogies are quite light
    @Override
    public double getMass() {
        return 500.0;
    }
    
    // Bogies can't be linked to other rolling stock
    @Override
    public boolean canLinkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        return false;
    }
    
    @Override
    public void linkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        // Bogies can't be linked to other rolling stock
    }

    @Override
    public Item getDropItem() {
        return Items.MINECART;
    }

    private static ResourceLocation skin(String file) {
        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, ("textures/trains/" + file).toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public ResourceLocation getTmtModel() {
        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "tmt/bogie.json");
    }
}
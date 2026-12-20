/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import traincraft.Traincraft;
import traincraft.api.LocomotiveSteam;

public class LocomotiveSteamSmall extends LocomotiveSteam<LocomotiveSteamSmall> {

    public LocomotiveSteamSmall(EntityType<?> type, Level level) {
        super(type, level);
        registerSeats(java.util.List.of(new traincraft.api.PassengerSeat(0, 0, 0, 1, 1, 1, true)));
        java.util.LinkedHashMap<String, ResourceLocation> skins = new java.util.LinkedHashMap<>();
        skins.put("Blue", skin("loco3_Blue.png"));
        skins.put("Red", skin("loco3_Red.png"));
        skins.put("Green", skin("loco3_Green.png"));
        skins.put("Yellow", skin("loco3_Yellow.png"));
        skins.put("Black", skin("loco3_Black.png"));
        registerSkins(skins);
    }

    @Override
    public Item getDropItem() {
        return Items.MINECART;
    }

    @Override
    public double getAcceleration() {
        return 1.5;
    }

    @Override
    public double getBreakPower() {
        return 2.904;
    }

    @Override
    public double getMaxSpeed() {
        return 12.5;
    }

    @Override
    public double getMaxReverseSpeed() {
        return 9.375;
    }

    @Override
    public double getMass() {
        return 15000.0;
    }

    @Override
    public int getWaterTankCapacity() {
        return 5000;
    }

    @Override
    public boolean canLinkToAnotherRollingStock(traincraft.api.AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        return other != null && other != this && this.next == null && other.getPrevious() == null && !inSameConsist(other);
    }

    @Override
    public void linkToAnotherRollingStock(traincraft.api.AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        if (!canLinkToAnotherRollingStock(other, linker)) {
            return;
        }
        this.setNextRollingStock(other);
        other.setPreviousRollingStock(this);
    }

    private static ResourceLocation skin(String file) {
        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, ("textures/trains/" + file).toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public ResourceLocation getTmtModel() {
        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "tmt/loco3.json");
    }

    private static final float[] OFFSET = {-0.99F, 0.0F, 0.0F};
    private static final float[] ROTATION = {0.0F, -90.0F, 0.0F};
    private static final float[] SCALE = {0.8F, 0.8F, 0.8F};

    @Override
    public float[] getModelOffset() {
        return OFFSET.clone();
    }

    @Override
    public float[] getModelRotation() {
        return ROTATION.clone();
    }

    @Override
    public float[] getModelScale() {
        return SCALE.clone();
    }
}

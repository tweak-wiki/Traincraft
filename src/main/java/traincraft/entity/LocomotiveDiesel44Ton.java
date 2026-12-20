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
import traincraft.api.LocomotiveDiesel;

public class LocomotiveDiesel44Ton extends LocomotiveDiesel<LocomotiveDiesel44Ton> {

    public LocomotiveDiesel44Ton(EntityType<?> type, Level level) {
        super(type, level);
        registerSeats(java.util.List.of(new traincraft.api.PassengerSeat(0, 0, 0, 1, 1, 1, true)));
        java.util.LinkedHashMap<String, ResourceLocation> skins = new java.util.LinkedHashMap<>();
        skins.put("Black", skin("loco_44tonswitcher_black.png"));
        skins.put("Cyan", skin("loco_44tonswitcher_cyan.png"));
        registerSkins(skins);
    }

    @Override
    public Item getDropItem() {
        return Items.MINECART;
    }

    @Override
    public double getAcceleration() {
        return 2.1;
    }

    @Override
    public double getBreakPower() {
        return 2.895;
    }

    @Override
    public double getMaxSpeed() {
        return 15.5556;
    }

    @Override
    public double getMaxReverseSpeed() {
        return 7.7778;
    }

    @Override
    public double getMass() {
        return 16000.0;
    }

    @Override
    public int getFuelTankCapacity() {
        return 6850;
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
        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "tmt/locomotive_diesel_44ton.json");
    }

    private static final float[] OFFSET = {-2.75F, -0.075F, 0.0F};
    private static final float[] ROTATION = {0.0F, 180.0F, 180.0F};

    @Override
    public float[] getModelOffset() {
        return OFFSET.clone();
    }

    @Override
    public float[] getModelRotation() {
        return ROTATION.clone();
    }
}

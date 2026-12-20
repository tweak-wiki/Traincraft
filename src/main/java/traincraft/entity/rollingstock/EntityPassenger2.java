/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.rollingstock;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import traincraft.Traincraft;
import traincraft.api.AbstractRollingStock;
import traincraft.api.PassengerSeat;

import java.util.List;

public class EntityPassenger2 extends AbstractRollingStock<EntityPassenger2> {

    public EntityPassenger2(EntityType<?> type, Level level) {
        super(type, level);
        registerSeats(List.of(
            new PassengerSeat(-0.3, 0.5, -0.5, 0.6, 1.0, 0.5, false),
            new PassengerSeat(-0.3, 0.5, 0.0, 0.6, 1.0, 0.5, false),
            new PassengerSeat(-0.3, 0.5, 0.5, 0.6, 1.0, 0.5, false)
        ));
        registerSkins(new java.util.LinkedHashMap<>(java.util.Map.of("default", skin("passenger3.png"))));
    }

    @Override
    public double getAcceleration() {
        return 0.1;
    }

    @Override
    public double getBreakPower() {
        return 0.4;
    }

    @Override
    public double getMaxSpeed() {
        return 20.0;
    }

    @Override
    public double getMaxReverseSpeed() {
        return 7.0;
    }

    @Override
    public double getMass() {
        return 8000.0;
    }

    @Override
    public boolean canLinkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        return other != null && other != this && this.next == null && other.getPrevious() == null && !inSameConsist(other);
    }

    @Override
    public void linkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        if (!canLinkToAnotherRollingStock(other, linker)) {
            return;
        }
        this.setNextRollingStock(other);
        other.setPreviousRollingStock(this);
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
        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "tmt/passenger_2.json");
    }

    private static final float[] OFFSET = {0.0F, -0.18F, -0.1F};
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

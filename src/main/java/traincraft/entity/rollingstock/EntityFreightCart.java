/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.rollingstock;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import traincraft.Traincraft;
import traincraft.api.PassengerSeat;
import traincraft.entity.stock.CatalogueContainerCart;

import java.util.List;

public class EntityFreightCart extends CatalogueContainerCart<EntityFreightCart> {

    public EntityFreightCart(EntityType<?> type, Level level) {
        super(type, level);
        registerSeats(List.of(new PassengerSeat(-0.3, 0.5, -0.3, 0.6, 1.0, 0.6, false)));
        registerSkins(new java.util.LinkedHashMap<>(java.util.Map.of("default", skin("freightcart.png"))));
    }

    @Override
    protected int getCargoRows() {
        return 4;
    }

    private static ResourceLocation skin(String file) {
        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, ("textures/trains/" + file).toLowerCase(java.util.Locale.ROOT));
    }

    @Override
    public ResourceLocation getTmtModel() {
        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "tmt/freight_cart.json");
    }

    private static final float[] OFFSET = {0.0F, -0.18F, 0.0F};
    private static final float[] ROTATION = {0.0F, 180.0F, 180.0F};

    @Override
    public float[] getModelOffset() {
        return OFFSET.clone();
    }

    @Override
    public float[] getModelRotation() {
        return ROTATION.clone();
    }

    @Override
    public double getAcceleration() {
        return 0.1;
    }

    @Override
    public double getBreakPower() {
        return 0.3;
    }

    @Override
    public double getMaxSpeed() {
        return 15.0;
    }

    @Override
    public double getMaxReverseSpeed() {
        return 5.0;
    }

    @Override
    public double getMass() {
        return 5000.0;
    }

    @Override
    public Item getDropItem() {
        return Items.MINECART;
    }
}

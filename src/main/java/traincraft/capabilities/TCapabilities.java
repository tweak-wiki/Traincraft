/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.capabilities;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import traincraft.entity.TCEntities;
import traincraft.tile.TCTiles;

/**
 * Exposes every inventory, fluid tank, and energy store through NeoForge
 * capabilities so hoppers, pipes, and other mods' machines interoperate.
 * Plain getters stay internal; interop goes through these registrations.
 */
public class TCapabilities {

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new BucketFluidHandler(stack),
            net.minecraft.world.item.Items.WATER_BUCKET, net.minecraft.world.item.Items.BUCKET,
            net.minecraft.world.item.Items.LAVA_BUCKET, traincraft.items.TCItems.WATER_TANK_BUCKETS.get());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new CanisterFluidHandler(stack),
            traincraft.items.TCItems.CANISTER.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.DISTILLERY.get(),
            (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TCTiles.DISTILLERY.get(),
            (be, side) -> be.getFluidTank());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.ASSEMBLY_TABLE_I.get(),
            (be, side) -> be.getAutomationHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.ASSEMBLY_TABLE_II.get(),
            (be, side) -> be.getAutomationHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.ASSEMBLY_TABLE_III.get(),
            (be, side) -> be.getAutomationHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.TRAIN_WORKBENCH.get(),
            (be, side) -> be.getAutomationHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.OPEN_HEARTH_FURNACE.get(),
            (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TCTiles.WATER_WHEEL.get(),
            (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TCTiles.WIND_MILL.get(),
            (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TCTiles.GENERATOR_DIESEL.get(),
            (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TCTiles.BATTERY.get(),
            (be, side) -> be.getEnergyStorage());

        // Every rolling-stock type: item + fluid handlers (null when the stock
        // has none); electrics also expose their battery. Non-stock entities
        // (zeppelin/digger) resolve to null and simply have no capability.
        for (var holder : TCEntities.ENTITIES.getEntries()) {
            @SuppressWarnings("unchecked")
            var type = (net.minecraft.world.entity.EntityType<net.minecraft.world.entity.Entity>) holder.get();
            event.registerEntity(Capabilities.ItemHandler.ENTITY, type,
                (e, ctx) -> e instanceof traincraft.api.AbstractRollingStock<?> s ? s.getInventory(null) : null);
            event.registerEntity(Capabilities.FluidHandler.ENTITY, type,
                (e, ctx) -> e instanceof traincraft.api.AbstractRollingStock<?> s ? s.getFluidTank(null) : null);
            event.registerEntity(Capabilities.EnergyStorage.ENTITY, type,
                (e, ctx) -> e instanceof traincraft.api.LocomotiveElectric le ? le.getEnergyStorage() : null);
        }
    }
}

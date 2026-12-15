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
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.DISTILLERY.get(),
            (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TCTiles.DISTILLERY.get(),
            (be, side) -> be.getFluidTank());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.ASSEMBLY_TABLE_I.get(),
            (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.ASSEMBLY_TABLE_II.get(),
            (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.ASSEMBLY_TABLE_III.get(),
            (be, side) -> be.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TCTiles.TRAIN_WORKBENCH.get(),
            (be, side) -> be.getItemHandler());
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

        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_CART.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_SMALL.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_SMALL.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_SMALL.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_SMALL.get(),
            (e, ctx) -> e.getFluidTank(null));
    }
}

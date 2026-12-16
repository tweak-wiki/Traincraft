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

        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_CART.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_SMALL.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_SMALL.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_44TON.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_44TON.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_040_VB.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_040_VB.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_262_T.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_262_T.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_4_4_0.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_4_4_0.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_ADLER.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_ADLER.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_ALCO_SC_4.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_ALCO_SC_4.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_ALICE_0_4_0.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_ALICE_0_4_0.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_BR_01_DB.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_BR_01_DB.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_BR_80_DB.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_BR_80_DB.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_BERK_1225.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_BERK_1225.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_BERK_765.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_BERK_765.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_C_41.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_C_41.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_C_41_T.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_C_41_T.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_C_41_080.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_C_41_080.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_C_62_CLASS.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_C_62_CLASS.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_CHEREPANOV.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_CHEREPANOV.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_CLIMAX.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_CLIMAX.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_CORANATION_CLASS.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_CORANATION_CLASS.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_D_51.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_D_51.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_D_51_LONG.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_D_51_LONG.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_ER_USSR.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_ER_USSR.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_FORNEY_RED.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_FORNEY_RED.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_FOWLER.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_FOWLER.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_GLYN_042_T.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_GLYN_042_T.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_GS_4.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_GS_4.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_HALL_CLASS.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_HALL_CLASS.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_HEAVY.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_HEAVY.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_KING_CLASS.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_KING_CLASS.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_LSSP_7.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_LSSP_7.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_MILW_CLASS_A.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_MILW_CLASS_A.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_MALLARD_A_4.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_MALLARD_A_4.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_MOGUL_BLUE.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_MOGUL_BLUE.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_PANNIER.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_PANNIER.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_SHAY.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_SHAY.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_SNOW_PLOW.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_SNOW_PLOW.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_SOUTHERN_1102.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_SOUTHERN_1102.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_USATCUK.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_USATCUK.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_USATCUS.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_USATCUS.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_VB_SHAY.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_STEAM_VB_SHAY.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_BAMBOO.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_BAMBOO.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_CD_742.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_CD_742.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_CH_ME_3.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_CH_ME_3.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_CLASS_66.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_CLASS_66.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_DD_35_A.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_DD_35_A.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_DELTIC.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_DELTIC.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_EMDF_3.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_EMDF_3.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_EMDF_7.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_EMDF_7.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_FOLM_1.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_FOLM_1.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_FOLM_1_B.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_FOLM_1_B.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_GP_7_RED.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_GP_7_RED.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_IC_4_DSB_MG.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_IC_4_DSB_MG.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_KOF_DB.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_KOF_DB.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_MILW_H_1044.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_MILW_H_1044.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_SD_40.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_SD_40.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_SD_70.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_SD_70.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_SHUNTER.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_SHUNTER.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_V_60_DB.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_V_60_DB.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_W_LS_40.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.LOCOMOTIVE_DIESEL_W_LS_40.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_BP_4.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_BR_185.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_BR_E_69.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_CD_151.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_CLASS_85.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_E_103.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_E_10_DB.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_HIGH_SPEED_ZERO_ED.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_ICE_1.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_MINETRAIN.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_TRAM_NY.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_TRAM_WOOD.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.LOCOMOTIVE_ELECTRIC_VL_10.get(),
            (e, ctx) -> e.getEnergyStorage());
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_4000.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_4_4_0.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_A_4.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_ADLER.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_BR_01_DB.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_BERK_1225.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_C_62_CLASS.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_CORANATION_CLASS.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_D_51.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_ER_USSR.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_FOWLER_4_F.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_GS_4.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_HEAVY.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_MILW.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_SMALL.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_C_41.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TENDER_SOUTHERN_1102.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_BOX_CART_PRR.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_BOX_CART_US.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_BULKHEAD_FLAT_CART.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_FLAT_CAR_LOGS_DB.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_FLAT_CAR_RAILS_DB.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_FLAT_CART_WOOD_US.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_100_TON_HOPPER.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_ASTF_AUTORACK.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_BAGGAGE_MILW.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_BAMBOO.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_CART_2.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_CART_L.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_CART_SMALL.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_CART_US.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_CENTERBEAM_EMPTY.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_CENTERBEAM_WOOD_1.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_CENTERBEAM_WOOD_2.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_CLOSED.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_DENVER_RIO_GRANDE.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_DEPRESSED_FLATBED.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_GS_4_BAGGAGE.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_GTNG.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_GERMAN_POST.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_GONDOLA_DB.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_GRAIN.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_HEAVYWEIGHT.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_HEAVYWEIGHT_BAGGAGE.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_HOPPER_US.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_ICE_WAGON.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_K_CLASS_RAIL_BOX.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_LONG_COVERED_HOPPER.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_MINETRAIN.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_OPEN_2.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_OPEN_WAGON.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_SHORT_COVERED_HOPPER.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_SLATE_WAGON.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_TRAILER.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_WAGEN_DB.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_WELLCAR.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_WOOD.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.FREIGHT_WOOD_2.get(),
            (e, ctx) -> e.getInventory(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TANK_DD_35.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TANK_EMDF_3.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TANK_EMDF_7.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TANK_LAVA.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TANK_WAGON.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TANK_WAGON_2.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TANK_WAGON_THREE_DOME.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TANK_WAGON_US.get(),
            (e, ctx) -> e.getFluidTank(null));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.TANK_WAGON_DB.get(),
            (e, ctx) -> e.getFluidTank(null));
    }
}

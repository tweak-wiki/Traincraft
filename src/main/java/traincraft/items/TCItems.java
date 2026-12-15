/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import traincraft.Traincraft;
import traincraft.blocks.TCBlocks;
import traincraft.entity.TCEntities;

import java.util.function.Supplier;
import traincraft.items.ItemGuide;

public class TCItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.createItems(Traincraft.MOD_ID);

    private static DeferredHolder<Item, Item> registerBlockItem(DeferredHolder<Block, ? extends Block> blockHolder) {
        return ITEMS.register(blockHolder.getId().getPath(), () -> new BlockItem(blockHolder.get(), new Item.Properties()));
    }

    private static DeferredHolder<Item, Item> registerSimpleItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    public static final DeferredHolder<Item, Item> OIL_SAND = registerBlockItem(TCBlocks.OIL_SAND);
    public static final DeferredHolder<Item, Item> PETROL_ORE = registerBlockItem(TCBlocks.PETROL_ORE);
    public static final DeferredHolder<Item, Item> COPPER_ORE = registerBlockItem(TCBlocks.COPPER_ORE);
    public static final DeferredHolder<Item, Item> BALLAST = registerBlockItem(TCBlocks.BALLAST);
    public static final DeferredHolder<Item, Item> LANTERN = registerBlockItem(TCBlocks.LANTERN);
    public static final DeferredHolder<Item, Item> BRIDGE_PILLAR = registerBlockItem(TCBlocks.BRIDGE_PILLAR);
    public static final DeferredHolder<Item, Item> STOPPER = registerBlockItem(TCBlocks.STOPPER);
    public static final DeferredHolder<Item, Item> DISTILLERY = registerBlockItem(TCBlocks.DISTILLERY);
    public static final DeferredHolder<Item, Item> ASSEMBLY_TABLE_I = registerBlockItem(TCBlocks.ASSEMBLY_TABLE_I);
    public static final DeferredHolder<Item, Item> ASSEMBLY_TABLE_II = registerBlockItem(TCBlocks.ASSEMBLY_TABLE_II);
    public static final DeferredHolder<Item, Item> ASSEMBLY_TABLE_III = registerBlockItem(TCBlocks.ASSEMBLY_TABLE_III);
    public static final DeferredHolder<Item, Item> TRAIN_WORKBENCH = registerBlockItem(TCBlocks.TRAIN_WORKBENCH);
    public static final DeferredHolder<Item, Item> OPEN_HEARTH_FURNACE = registerBlockItem(TCBlocks.OPEN_HEARTH_FURNACE);
    public static final DeferredHolder<Item, Item> WATER_WHEEL = registerBlockItem(TCBlocks.WATER_WHEEL);
    public static final DeferredHolder<Item, Item> WIND_MILL = registerBlockItem(TCBlocks.WIND_MILL);
    public static final DeferredHolder<Item, Item> GENERATOR_DIESEL = registerBlockItem(TCBlocks.GENERATOR_DIESEL);
    public static final DeferredHolder<Item, Item> BATTERY = registerBlockItem(TCBlocks.BATTERY);
    public static final DeferredHolder<Item, Item> SIGNAL = registerBlockItem(TCBlocks.SIGNAL);
    public static final DeferredHolder<Item, Item> SWITCH_STAND = registerBlockItem(TCBlocks.SWITCH_STAND);

    public static final DeferredHolder<Item, Item> STEEL_INGOT = registerSimpleItem("steel_ingot");
    public static final DeferredHolder<Item, Item> STEEL_DUST = registerSimpleItem("steel_dust");
    public static final DeferredHolder<Item, Item> COAL_DUST = registerSimpleItem("coal_dust");
    public static final DeferredHolder<Item, Item> GRAPHITE = registerSimpleItem("graphite");
    public static final DeferredHolder<Item, Item> STEEL_FIREBOX = registerSimpleItem("steel_firebox");
    public static final DeferredHolder<Item, Item> STEEL_BOGIE = registerSimpleItem("steel_bogie");
    public static final DeferredHolder<Item, Item> STEEL_FRAME = registerSimpleItem("steel_frame");
    public static final DeferredHolder<Item, Item> STEEL_CABIN = registerSimpleItem("steel_cabin");
    public static final DeferredHolder<Item, Item> STEEL_CHIMNEY = registerSimpleItem("steel_chimney");
    public static final DeferredHolder<Item, Item> PLASTIC = registerSimpleItem("plastic");
    public static final DeferredHolder<Item, Item> COPPER_INGOT = registerSimpleItem("copper_ingot");

    public static final DeferredHolder<Item, Item> BALLOON = registerSimpleItem("balloon");
    public static final DeferredHolder<Item, Item> BOGIE_IRON = registerSimpleItem("bogie_iron");
    public static final DeferredHolder<Item, Item> BOGIE_WOOD = registerSimpleItem("bogie_wood");
    public static final DeferredHolder<Item, Item> BOILER_IRON = registerSimpleItem("boiler_iron");
    public static final DeferredHolder<Item, Item> BOILER_STEEL = registerSimpleItem("boiler_steel");
    public static final DeferredHolder<Item, Item> CAB_IRON = registerSimpleItem("cab_iron");
    public static final DeferredHolder<Item, Item> CAB_WOOD = registerSimpleItem("cab_wood");
    public static final DeferredHolder<Item, Item> CAMSHAFT = registerSimpleItem("camshaft");
    public static final DeferredHolder<Item, Item> CHIMNEY_IRON = registerSimpleItem("chimney_iron");
    public static final DeferredHolder<Item, Item> CIRCUIT = registerSimpleItem("circuit");
    public static final DeferredHolder<Item, Item> CONTROLS = registerSimpleItem("controls");
    public static final DeferredHolder<Item, Item> CYLINDER = registerSimpleItem("cylinder");
    public static final DeferredHolder<Item, Item> ENGINE_DIESEL = registerSimpleItem("engine_diesel");
    public static final DeferredHolder<Item, Item> ENGINE_ELECTRIC = registerSimpleItem("engine_electric");
    public static final DeferredHolder<Item, Item> ENGINE_STEAM = registerSimpleItem("engine_steam");
    public static final DeferredHolder<Item, Item> FIBERGLASS_PLATE = registerSimpleItem("fiberglass_plate");
    public static final DeferredHolder<Item, Item> FIREBOX_IRON = registerSimpleItem("firebox_iron");
    public static final DeferredHolder<Item, Item> FRAME_IRON = registerSimpleItem("frame_iron");
    public static final DeferredHolder<Item, Item> FRAME_WOOD = registerSimpleItem("frame_wood");
    public static final DeferredHolder<Item, Item> PISTON = registerSimpleItem("piston");
    public static final DeferredHolder<Item, Item> PROPELLER = registerSimpleItem("propeller");
    public static final DeferredHolder<Item, Item> RAIL_COPPER = registerBlockItem(TCBlocks.RAIL_COPPER);
    public static final DeferredHolder<Item, Item> RAIL_STEEL = registerBlockItem(TCBlocks.RAIL_STEEL);
    public static final DeferredHolder<Item, Item> REINFORCED_PLATE = registerSimpleItem("reinforced_plate");
    public static final DeferredHolder<Item, Item> SEATS = registerSimpleItem("seats");
    public static final DeferredHolder<Item, Item> SIGNAL_PART = registerSimpleItem("signal_part");
    public static final DeferredHolder<Item, Item> TRANSFORMER = registerSimpleItem("transformer");
    public static final DeferredHolder<Item, Item> TRANSMISSION = registerSimpleItem("transmission");
    public static final DeferredHolder<Item, Item> FINE_COPPER_WIRE = registerSimpleItem("fine_copper_wire");

    public static final DeferredHolder<Item, Item> WRENCH = ITEMS.register("wrench",
        () -> new ItemWrench());
    public static final DeferredHolder<Item, Item> CANISTER = ITEMS.register("canister",
        () -> new ItemCanister());
    public static final DeferredHolder<Item, Item> CONNECTOR = ITEMS.register("connector",
        () -> new ItemConnector());
    public static final DeferredHolder<Item, Item> SKIN_CHANGER = ITEMS.register("skin_changer",
        () -> new ItemSkinChanger());
    public static final DeferredHolder<Item, Item> GUIDE = ITEMS.register("guide",
        () -> new ItemGuide());
    public static final DeferredHolder<Item, Item> CHUNK_LOADER_ACTIVATOR = ITEMS.register("chunk_loader_activator",
        () -> new ItemChunkLoaderActivator());
    public static final DeferredHolder<Item, Item> TRACK_LAYER = ITEMS.register("track_layer",
        () -> new ItemTrackLayer());
    public static final DeferredHolder<Item, Item> FUEL = registerSimpleItem("fuel");
    public static final DeferredHolder<Item, Item> ATO_CARD = ITEMS.register("ato_card",
        () -> new ItemATOCard());
    public static final DeferredHolder<Item, Item> WIRELESS_TRANSMITTER = ITEMS.register("wireless_transmitter",
        () -> new ItemWirelessTransmitter());

    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_SMALL_SPAWN_EGG = ITEMS.register("locomotive_steam_small_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_SMALL, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_CART_SPAWN_EGG = ITEMS.register("freight_cart_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_CART, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_2_SPAWN_EGG = ITEMS.register("passenger_2_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_2, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_44TON_SPAWN_EGG = ITEMS.register("locomotive_diesel_44ton_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_44TON, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_040_VB_SPAWN_EGG = ITEMS.register("locomotive_steam_040_vb_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_040_VB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_262_T_SPAWN_EGG = ITEMS.register("locomotive_steam_262_t_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_262_T, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_4_4_0_SPAWN_EGG = ITEMS.register("locomotive_steam_4_4_0_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_4_4_0, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_ADLER_SPAWN_EGG = ITEMS.register("locomotive_steam_adler_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_ADLER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_ALCO_SC_4_SPAWN_EGG = ITEMS.register("locomotive_steam_alco_sc_4_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_ALCO_SC_4, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_ALICE_0_4_0_SPAWN_EGG = ITEMS.register("locomotive_steam_alice_0_4_0_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_ALICE_0_4_0, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_BR_01_DB_SPAWN_EGG = ITEMS.register("locomotive_steam_br_01_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_BR_01_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_BR_80_DB_SPAWN_EGG = ITEMS.register("locomotive_steam_br_80_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_BR_80_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_BERK_1225_SPAWN_EGG = ITEMS.register("locomotive_steam_berk_1225_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_BERK_1225, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_BERK_765_SPAWN_EGG = ITEMS.register("locomotive_steam_berk_765_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_BERK_765, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_C_41_SPAWN_EGG = ITEMS.register("locomotive_steam_c_41_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_C_41, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_C_41_T_SPAWN_EGG = ITEMS.register("locomotive_steam_c_41_t_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_C_41_T, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_C_41_080_SPAWN_EGG = ITEMS.register("locomotive_steam_c_41_080_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_C_41_080, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_C_62_CLASS_SPAWN_EGG = ITEMS.register("locomotive_steam_c_62_class_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_C_62_CLASS, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_CHEREPANOV_SPAWN_EGG = ITEMS.register("locomotive_steam_cherepanov_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_CHEREPANOV, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_CLIMAX_SPAWN_EGG = ITEMS.register("locomotive_steam_climax_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_CLIMAX, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_CORANATION_CLASS_SPAWN_EGG = ITEMS.register("locomotive_steam_coranation_class_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_CORANATION_CLASS, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_D_51_SPAWN_EGG = ITEMS.register("locomotive_steam_d_51_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_D_51, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_D_51_LONG_SPAWN_EGG = ITEMS.register("locomotive_steam_d_51_long_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_D_51_LONG, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_ER_USSR_SPAWN_EGG = ITEMS.register("locomotive_steam_er_ussr_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_ER_USSR, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_FORNEY_RED_SPAWN_EGG = ITEMS.register("locomotive_steam_forney_red_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_FORNEY_RED, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_FOWLER_SPAWN_EGG = ITEMS.register("locomotive_steam_fowler_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_FOWLER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_GLYN_042_T_SPAWN_EGG = ITEMS.register("locomotive_steam_glyn_042_t_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_GLYN_042_T, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_GS_4_SPAWN_EGG = ITEMS.register("locomotive_steam_gs_4_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_GS_4, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_HALL_CLASS_SPAWN_EGG = ITEMS.register("locomotive_steam_hall_class_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_HALL_CLASS, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_HEAVY_SPAWN_EGG = ITEMS.register("locomotive_steam_heavy_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_HEAVY, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_KING_CLASS_SPAWN_EGG = ITEMS.register("locomotive_steam_king_class_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_KING_CLASS, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_LSSP_7_SPAWN_EGG = ITEMS.register("locomotive_steam_lssp_7_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_LSSP_7, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_MILW_CLASS_A_SPAWN_EGG = ITEMS.register("locomotive_steam_milw_class_a_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_MILW_CLASS_A, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_MALLARD_A_4_SPAWN_EGG = ITEMS.register("locomotive_steam_mallard_a_4_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_MALLARD_A_4, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_MOGUL_BLUE_SPAWN_EGG = ITEMS.register("locomotive_steam_mogul_blue_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_MOGUL_BLUE, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_PANNIER_SPAWN_EGG = ITEMS.register("locomotive_steam_pannier_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_PANNIER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_SHAY_SPAWN_EGG = ITEMS.register("locomotive_steam_shay_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_SHAY, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_SNOW_PLOW_SPAWN_EGG = ITEMS.register("locomotive_steam_snow_plow_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_SNOW_PLOW, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_SOUTHERN_1102_SPAWN_EGG = ITEMS.register("locomotive_steam_southern_1102_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_SOUTHERN_1102, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_USATCUK_SPAWN_EGG = ITEMS.register("locomotive_steam_usatcuk_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_USATCUK, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_USATCUS_SPAWN_EGG = ITEMS.register("locomotive_steam_usatcus_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_USATCUS, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_STEAM_VB_SHAY_SPAWN_EGG = ITEMS.register("locomotive_steam_vb_shay_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_STEAM_VB_SHAY, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_BAMBOO_SPAWN_EGG = ITEMS.register("locomotive_diesel_bamboo_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_BAMBOO, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_CD_742_SPAWN_EGG = ITEMS.register("locomotive_diesel_cd_742_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_CD_742, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_CH_ME_3_SPAWN_EGG = ITEMS.register("locomotive_diesel_ch_me_3_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_CH_ME_3, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_CLASS_66_SPAWN_EGG = ITEMS.register("locomotive_diesel_class_66_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_CLASS_66, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_DD_35_A_SPAWN_EGG = ITEMS.register("locomotive_diesel_dd_35_a_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_DD_35_A, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_DELTIC_SPAWN_EGG = ITEMS.register("locomotive_diesel_deltic_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_DELTIC, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_EMDF_3_SPAWN_EGG = ITEMS.register("locomotive_diesel_emdf_3_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_EMDF_3, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_EMDF_7_SPAWN_EGG = ITEMS.register("locomotive_diesel_emdf_7_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_EMDF_7, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_FOLM_1_SPAWN_EGG = ITEMS.register("locomotive_diesel_folm_1_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_FOLM_1, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_FOLM_1_B_SPAWN_EGG = ITEMS.register("locomotive_diesel_folm_1_b_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_FOLM_1_B, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_GP_7_RED_SPAWN_EGG = ITEMS.register("locomotive_diesel_gp_7_red_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_GP_7_RED, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_IC_4_DSB_MG_SPAWN_EGG = ITEMS.register("locomotive_diesel_ic_4_dsb_mg_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_IC_4_DSB_MG, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_KOF_DB_SPAWN_EGG = ITEMS.register("locomotive_diesel_kof_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_KOF_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_MILW_H_1044_SPAWN_EGG = ITEMS.register("locomotive_diesel_milw_h_1044_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_MILW_H_1044, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_SD_40_SPAWN_EGG = ITEMS.register("locomotive_diesel_sd_40_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_SD_40, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_SD_70_SPAWN_EGG = ITEMS.register("locomotive_diesel_sd_70_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_SD_70, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_SHUNTER_SPAWN_EGG = ITEMS.register("locomotive_diesel_shunter_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_SHUNTER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_V_60_DB_SPAWN_EGG = ITEMS.register("locomotive_diesel_v_60_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_V_60_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_DIESEL_W_LS_40_SPAWN_EGG = ITEMS.register("locomotive_diesel_w_ls_40_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_DIESEL_W_LS_40, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_BP_4_SPAWN_EGG = ITEMS.register("locomotive_electric_bp_4_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_BP_4, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_BR_185_SPAWN_EGG = ITEMS.register("locomotive_electric_br_185_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_BR_185, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_BR_E_69_SPAWN_EGG = ITEMS.register("locomotive_electric_br_e_69_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_BR_E_69, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_CD_151_SPAWN_EGG = ITEMS.register("locomotive_electric_cd_151_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_CD_151, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_CLASS_85_SPAWN_EGG = ITEMS.register("locomotive_electric_class_85_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_CLASS_85, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_E_103_SPAWN_EGG = ITEMS.register("locomotive_electric_e_103_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_E_103, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_E_10_DB_SPAWN_EGG = ITEMS.register("locomotive_electric_e_10_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_E_10_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_HIGH_SPEED_ZERO_ED_SPAWN_EGG = ITEMS.register("locomotive_electric_high_speed_zero_ed_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_HIGH_SPEED_ZERO_ED, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_ICE_1_SPAWN_EGG = ITEMS.register("locomotive_electric_ice_1_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_ICE_1, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_MINETRAIN_SPAWN_EGG = ITEMS.register("locomotive_electric_minetrain_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_MINETRAIN, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_TRAM_NY_SPAWN_EGG = ITEMS.register("locomotive_electric_tram_ny_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_TRAM_NY, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_TRAM_WOOD_SPAWN_EGG = ITEMS.register("locomotive_electric_tram_wood_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_TRAM_WOOD, new Item.Properties()));
    public static final DeferredHolder<Item, Item> LOCOMOTIVE_ELECTRIC_VL_10_SPAWN_EGG = ITEMS.register("locomotive_electric_vl_10_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.LOCOMOTIVE_ELECTRIC_VL_10, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_4000_SPAWN_EGG = ITEMS.register("tender_4000_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_4000, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_4_4_0_SPAWN_EGG = ITEMS.register("tender_4_4_0_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_4_4_0, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_A_4_SPAWN_EGG = ITEMS.register("tender_a_4_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_A_4, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_ADLER_SPAWN_EGG = ITEMS.register("tender_adler_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_ADLER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_BR_01_DB_SPAWN_EGG = ITEMS.register("tender_br_01_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_BR_01_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_BERK_1225_SPAWN_EGG = ITEMS.register("tender_berk_1225_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_BERK_1225, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_C_62_CLASS_SPAWN_EGG = ITEMS.register("tender_c_62_class_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_C_62_CLASS, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_CORANATION_CLASS_SPAWN_EGG = ITEMS.register("tender_coranation_class_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_CORANATION_CLASS, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_D_51_SPAWN_EGG = ITEMS.register("tender_d_51_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_D_51, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_ER_USSR_SPAWN_EGG = ITEMS.register("tender_er_ussr_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_ER_USSR, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_FOWLER_4_F_SPAWN_EGG = ITEMS.register("tender_fowler_4_f_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_FOWLER_4_F, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_GS_4_SPAWN_EGG = ITEMS.register("tender_gs_4_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_GS_4, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_HEAVY_SPAWN_EGG = ITEMS.register("tender_heavy_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_HEAVY, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_MILW_SPAWN_EGG = ITEMS.register("tender_milw_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_MILW, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_SMALL_SPAWN_EGG = ITEMS.register("tender_small_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_SMALL, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_C_41_SPAWN_EGG = ITEMS.register("tender_c_41_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_C_41, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TENDER_SOUTHERN_1102_SPAWN_EGG = ITEMS.register("tender_southern_1102_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TENDER_SOUTHERN_1102, new Item.Properties()));
}

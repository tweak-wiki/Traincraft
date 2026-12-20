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

public class TCItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.createItems(Traincraft.MOD_ID);

    private static DeferredHolder<Item, Item> registerBlockItem(DeferredHolder<Block, ? extends Block> blockHolder) {
        if (!blockHolder.getId().getNamespace().equals(Traincraft.MOD_ID)) {
            throw new IllegalArgumentException("BlockItem namespace must be " + Traincraft.MOD_ID + ": " + blockHolder.getId());
        }
        // CURVED_RAIL intentionally has no BlockItem: segments are only placed by ItemTrackLayer.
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
    public static final DeferredHolder<Item, Item> MTC_TRANSMITTER_SPEED = registerBlockItem(TCBlocks.MTC_TRANSMITTER_SPEED);
    public static final DeferredHolder<Item, Item> MTC_TRANSMITTER_MTC = registerBlockItem(TCBlocks.MTC_TRANSMITTER_MTC);
    public static final DeferredHolder<Item, Item> ATO_STOP_TRANSMITTER = registerBlockItem(TCBlocks.ATO_STOP_TRANSMITTER);
    public static final DeferredHolder<Item, Item> MTC_RECEIVER = registerBlockItem(TCBlocks.MTC_RECEIVER);
    public static final DeferredHolder<Item, Item> MTC_DESTINATION = registerBlockItem(TCBlocks.MTC_DESTINATION);
    public static final DeferredHolder<Item, Item> PDM_RADIO = registerBlockItem(TCBlocks.PDM_RADIO);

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
    public static final DeferredHolder<Item, Item> GENERATOR = registerSimpleItem("generator");
    public static final DeferredHolder<Item, Item> PISTON = registerSimpleItem("piston");
    public static final DeferredHolder<Item, Item> PROPELLER = registerSimpleItem("propeller");
    public static final DeferredHolder<Item, Item> RAIL_COPPER = registerBlockItem(TCBlocks.RAIL_COPPER);
    public static final DeferredHolder<Item, Item> TRACK_ENERGY = registerBlockItem(TCBlocks.TRACK_ENERGY);
    public static final DeferredHolder<Item, Item> TRACK_DETECTOR_FREIGHT = registerBlockItem(TCBlocks.TRACK_DETECTOR_FREIGHT);
    public static final DeferredHolder<Item, Item> TRACK_DETECTOR_PASSENGER = registerBlockItem(TCBlocks.TRACK_DETECTOR_PASSENGER);
    public static final DeferredHolder<Item, Item> TRACK_DETECTOR_LOCO = registerBlockItem(TCBlocks.TRACK_DETECTOR_LOCO);
    public static final DeferredHolder<Item, Item> TRACK_DETECTOR_STEAM = registerBlockItem(TCBlocks.TRACK_DETECTOR_STEAM);
    public static final DeferredHolder<Item, Item> TRACK_DETECTOR_DIESEL = registerBlockItem(TCBlocks.TRACK_DETECTOR_DIESEL);
    public static final DeferredHolder<Item, Item> TRACK_DETECTOR_TANK = registerBlockItem(TCBlocks.TRACK_DETECTOR_TANK);
    public static final DeferredHolder<Item, Item> TRACK_HORN = registerBlockItem(TCBlocks.TRACK_HORN);
    public static final DeferredHolder<Item, Item> TRACK_BOARDING_ANIMAL = registerBlockItem(TCBlocks.TRACK_BOARDING_ANIMAL);
    public static final DeferredHolder<Item, Item> TRACK_BOARDING_MOB = registerBlockItem(TCBlocks.TRACK_BOARDING_MOB);
    public static final DeferredHolder<Item, Item> TRACK_DISEMBARK = registerBlockItem(TCBlocks.TRACK_DISEMBARK);
    public static final DeferredHolder<Item, Item> TRACK_SPEED = registerBlockItem(TCBlocks.TRACK_SPEED);
    public static final DeferredHolder<Item, Item> TRACK_HOLDING = registerBlockItem(TCBlocks.TRACK_HOLDING);
    public static final DeferredHolder<Item, Item> TRACK_STATION = registerBlockItem(TCBlocks.TRACK_STATION);
    public static final DeferredHolder<Item, Item> TRACK_COUPLER = registerBlockItem(TCBlocks.TRACK_COUPLER);
    public static final DeferredHolder<Item, Item> TRACK_SNOWY = registerBlockItem(TCBlocks.TRACK_SNOWY);
    public static final DeferredHolder<Item, Item> TRACK_SNOWY_STEEL = registerBlockItem(TCBlocks.TRACK_SNOWY_STEEL);
    public static final DeferredHolder<Item, Item> TRACK_SNOWY_COPPER = registerBlockItem(TCBlocks.TRACK_SNOWY_COPPER);
    public static final DeferredHolder<Item, Item> RAIL_STEEL = registerBlockItem(TCBlocks.RAIL_STEEL);
    public static final DeferredHolder<Item, Item> REINFORCED_PLATE = registerSimpleItem("reinforced_plate");
    public static final DeferredHolder<Item, Item> SEATS = registerSimpleItem("seats");
    public static final DeferredHolder<Item, Item> SIGNAL_PART = registerSimpleItem("signal_part");
    public static final DeferredHolder<Item, Item> TRANSFORMER = registerSimpleItem("transformer");
    public static final DeferredHolder<Item, Item> TRANSMISSION = registerSimpleItem("transmission");
    public static final DeferredHolder<Item, Item> FINE_COPPER_WIRE = registerSimpleItem("fine_copper_wire");

    public static final DeferredHolder<Item, Item> COMPOSITE_WRENCH = ITEMS.register("composite_wrench",
        () -> new ItemWrench());
    public static final DeferredHolder<Item, Item> CANISTER = ITEMS.register("canister",
        () -> new ItemCanister());
    /** Stackable water bucket for tender filling (upstream: stack of 16). */
    public static final DeferredHolder<Item, Item> WATER_TANK_BUCKETS = ITEMS.register("water_tank_buckets",
        () -> new net.minecraft.world.item.BucketItem(net.minecraft.world.level.material.Fluids.WATER,
            new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> OIL_BUCKET = ITEMS.register("oil_bucket",
        () -> new net.minecraft.world.item.BucketItem(traincraft.liquids.TCLiquids.OIL.get(),
            new Item.Properties().craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> REFINED_FUEL_BUCKET = ITEMS.register("refined_fuel_bucket",
        () -> new net.minecraft.world.item.BucketItem(traincraft.liquids.TCLiquids.REFINED_FUEL.get(),
            new Item.Properties().craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> DIESEL_BUCKET = ITEMS.register("diesel_bucket",
        () -> new net.minecraft.world.item.BucketItem(traincraft.liquids.TCLiquids.DIESEL.get(),
            new Item.Properties().craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> ZEPPELIN = ITEMS.register("zeppelin",
        () -> new ItemZeppelin(1));
    public static final DeferredHolder<Item, Item> AIRSHIP = ITEMS.register("airship",
        () -> new ItemZeppelin(0));
    public static final DeferredHolder<Item, Item> ROTATIVE_DIGGER = ITEMS.register("rotative_digger",
        () -> new ItemRotativeDigger());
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
    public static final DeferredHolder<Item, Item> ATO_CARD = ITEMS.register("ato_card",
        () -> new ItemATOCard());
    public static final DeferredHolder<Item, Item> RECIPE_BOOK = ITEMS.register("recipe_book",
        () -> new ItemRecipeBook());
    public static final DeferredHolder<Item, Item> ADMIN_BOOK = ITEMS.register("admin_book",
        () -> new ItemAdminBook());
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
    // Historic spelling ("coranation" for Coronation): kept for world/save compat, do not "fix" in isolation.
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
    public static final DeferredHolder<Item, Item> FREIGHT_BOX_CART_PRR_SPAWN_EGG = ITEMS.register("freight_box_cart_prr_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_BOX_CART_PRR, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_BOX_CART_US_SPAWN_EGG = ITEMS.register("freight_box_cart_us_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_BOX_CART_US, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_BULKHEAD_FLAT_CART_SPAWN_EGG = ITEMS.register("freight_bulkhead_flat_cart_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_BULKHEAD_FLAT_CART, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_FLAT_CAR_LOGS_DB_SPAWN_EGG = ITEMS.register("freight_flat_car_logs_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_FLAT_CAR_LOGS_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_FLAT_CAR_RAILS_DB_SPAWN_EGG = ITEMS.register("freight_flat_car_rails_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_FLAT_CAR_RAILS_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_FLAT_CART_WOOD_US_SPAWN_EGG = ITEMS.register("freight_flat_cart_wood_us_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_FLAT_CART_WOOD_US, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_100_TON_HOPPER_SPAWN_EGG = ITEMS.register("freight_100_ton_hopper_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_100_TON_HOPPER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_ASTF_AUTORACK_SPAWN_EGG = ITEMS.register("freight_astf_autorack_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_ASTF_AUTORACK, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_BAGGAGE_MILW_SPAWN_EGG = ITEMS.register("freight_baggage_milw_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_BAGGAGE_MILW, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_BAMBOO_SPAWN_EGG = ITEMS.register("freight_bamboo_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_BAMBOO, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_CART_2_SPAWN_EGG = ITEMS.register("freight_cart_2_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_CART_2, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_CART_L_SPAWN_EGG = ITEMS.register("freight_cart_l_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_CART_L, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_CART_SMALL_SPAWN_EGG = ITEMS.register("freight_cart_small_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_CART_SMALL, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_CART_US_SPAWN_EGG = ITEMS.register("freight_cart_us_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_CART_US, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_CENTERBEAM_EMPTY_SPAWN_EGG = ITEMS.register("freight_centerbeam_empty_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_CENTERBEAM_EMPTY, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_CENTERBEAM_WOOD_1_SPAWN_EGG = ITEMS.register("freight_centerbeam_wood_1_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_CENTERBEAM_WOOD_1, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_CENTERBEAM_WOOD_2_SPAWN_EGG = ITEMS.register("freight_centerbeam_wood_2_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_CENTERBEAM_WOOD_2, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_CLOSED_SPAWN_EGG = ITEMS.register("freight_closed_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_CLOSED, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_DENVER_RIO_GRANDE_SPAWN_EGG = ITEMS.register("freight_denver_rio_grande_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_DENVER_RIO_GRANDE, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_DEPRESSED_FLATBED_SPAWN_EGG = ITEMS.register("freight_depressed_flatbed_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_DEPRESSED_FLATBED, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_GS_4_BAGGAGE_SPAWN_EGG = ITEMS.register("freight_gs_4_baggage_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_GS_4_BAGGAGE, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_GTNG_SPAWN_EGG = ITEMS.register("freight_gtng_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_GTNG, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_GERMAN_POST_SPAWN_EGG = ITEMS.register("freight_german_post_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_GERMAN_POST, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_GONDOLA_DB_SPAWN_EGG = ITEMS.register("freight_gondola_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_GONDOLA_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_GRAIN_SPAWN_EGG = ITEMS.register("freight_grain_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_GRAIN, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_HEAVYWEIGHT_SPAWN_EGG = ITEMS.register("freight_heavyweight_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_HEAVYWEIGHT, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_HEAVYWEIGHT_BAGGAGE_SPAWN_EGG = ITEMS.register("freight_heavyweight_baggage_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_HEAVYWEIGHT_BAGGAGE, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_HOPPER_US_SPAWN_EGG = ITEMS.register("freight_hopper_us_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_HOPPER_US, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_ICE_WAGON_SPAWN_EGG = ITEMS.register("freight_ice_wagon_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_ICE_WAGON, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_K_CLASS_RAIL_BOX_SPAWN_EGG = ITEMS.register("freight_k_class_rail_box_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_K_CLASS_RAIL_BOX, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_LONG_COVERED_HOPPER_SPAWN_EGG = ITEMS.register("freight_long_covered_hopper_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_LONG_COVERED_HOPPER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_MINETRAIN_SPAWN_EGG = ITEMS.register("freight_minetrain_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_MINETRAIN, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_OPEN_2_SPAWN_EGG = ITEMS.register("freight_open_2_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_OPEN_2, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_OPEN_WAGON_SPAWN_EGG = ITEMS.register("freight_open_wagon_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_OPEN_WAGON, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_SHORT_COVERED_HOPPER_SPAWN_EGG = ITEMS.register("freight_short_covered_hopper_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_SHORT_COVERED_HOPPER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_SLATE_WAGON_SPAWN_EGG = ITEMS.register("freight_slate_wagon_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_SLATE_WAGON, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_TRAILER_SPAWN_EGG = ITEMS.register("freight_trailer_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_TRAILER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_WAGEN_DB_SPAWN_EGG = ITEMS.register("freight_wagen_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_WAGEN_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_WELLCAR_SPAWN_EGG = ITEMS.register("freight_wellcar_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_WELLCAR, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_WOOD_SPAWN_EGG = ITEMS.register("freight_wood_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_WOOD, new Item.Properties()));
    public static final DeferredHolder<Item, Item> FREIGHT_WOOD_2_SPAWN_EGG = ITEMS.register("freight_wood_2_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.FREIGHT_WOOD_2, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TANK_DD_35_SPAWN_EGG = ITEMS.register("tank_dd_35_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TANK_DD_35, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TANK_EMDF_3_SPAWN_EGG = ITEMS.register("tank_emdf_3_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TANK_EMDF_3, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TANK_EMDF_7_SPAWN_EGG = ITEMS.register("tank_emdf_7_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TANK_EMDF_7, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TANK_LAVA_SPAWN_EGG = ITEMS.register("tank_lava_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TANK_LAVA, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TANK_WAGON_SPAWN_EGG = ITEMS.register("tank_wagon_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TANK_WAGON, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TANK_WAGON_2_SPAWN_EGG = ITEMS.register("tank_wagon_2_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TANK_WAGON_2, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TANK_WAGON_THREE_DOME_SPAWN_EGG = ITEMS.register("tank_wagon_three_dome_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TANK_WAGON_THREE_DOME, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TANK_WAGON_US_SPAWN_EGG = ITEMS.register("tank_wagon_us_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TANK_WAGON_US, new Item.Properties()));
    public static final DeferredHolder<Item, Item> TANK_WAGON_DB_SPAWN_EGG = ITEMS.register("tank_wagon_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.TANK_WAGON_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_CABOOSE_SPAWN_EGG = ITEMS.register("cart_caboose_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_CABOOSE, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_CABOOSE_3_SPAWN_EGG = ITEMS.register("cart_caboose_3_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_CABOOSE_3, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_CABOOSE_LOGGING_SPAWN_EGG = ITEMS.register("cart_caboose_logging_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_CABOOSE_LOGGING, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_CABOOSE_LOGGING_PRR_SPAWN_EGG = ITEMS.register("cart_caboose_logging_prr_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_CABOOSE_LOGGING_PRR, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_CABOOSE_WORK_SPAWN_EGG = ITEMS.register("cart_caboose_work_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_CABOOSE_WORK, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_FLAT_CAR_DB_SPAWN_EGG = ITEMS.register("cart_flat_car_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_FLAT_CAR_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_FLAT_SPAWN_EGG = ITEMS.register("cart_flat_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_FLAT, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_FLAT_CART_SU_SPAWN_EGG = ITEMS.register("cart_flat_cart_su_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_FLAT_CART_SU, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_FLAT_CART_US_SPAWN_EGG = ITEMS.register("cart_flat_cart_us_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_FLAT_CART_US, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_GWR_BRAKE_SPAWN_EGG = ITEMS.register("cart_gwr_brake_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_GWR_BRAKE, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_JUKE_BOX_SPAWN_EGG = ITEMS.register("cart_juke_box_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_JUKE_BOX, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_MAIL_WAGEN_DB_SPAWN_EGG = ITEMS.register("cart_mail_wagen_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_MAIL_WAGEN_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_PROPAGANDA_BRITAIN_SPAWN_EGG = ITEMS.register("cart_propaganda_britain_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_PROPAGANDA_BRITAIN, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_PROPAGANDA_JAPAN_SPAWN_EGG = ITEMS.register("cart_propaganda_japan_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_PROPAGANDA_JAPAN, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_PROPAGANDA_US_SPAWN_EGG = ITEMS.register("cart_propaganda_us_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_PROPAGANDA_US, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_PROPAGANDA_USSR_SPAWN_EGG = ITEMS.register("cart_propaganda_ussr_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_PROPAGANDA_USSR, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_STOCK_SPAWN_EGG = ITEMS.register("cart_stock_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_STOCK, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_STOCK_CAR_DRWG_SPAWN_EGG = ITEMS.register("cart_stock_car_drwg_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_STOCK_CAR_DRWG, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_TRACKS_BUILDER_SPAWN_EGG = ITEMS.register("cart_tracks_builder_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_TRACKS_BUILDER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> CART_WORK_SPAWN_EGG = ITEMS.register("cart_work_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.CART_WORK, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_5_SPAWN_EGG = ITEMS.register("passenger_5_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_5, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_7_SPAWN_EGG = ITEMS.register("passenger_7_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_7, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_ADLER_SPAWN_EGG = ITEMS.register("passenger_adler_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_ADLER, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_BAMBOO_SPAWN_EGG = ITEMS.register("passenger_bamboo_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_BAMBOO, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_CAR_1_SPAWN_EGG = ITEMS.register("passenger_car_1_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_CAR_1, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_DB_ORIENTAL_SPAWN_EGG = ITEMS.register("passenger_db_oriental_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_DB_ORIENTAL, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_DENVER_RIO_GRANDE_SPAWN_EGG = ITEMS.register("passenger_denver_rio_grande_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_DENVER_RIO_GRANDE, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_DENVER_RIO_GRANDE_COMBO_SPAWN_EGG = ITEMS.register("passenger_denver_rio_grande_combo_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_DENVER_RIO_GRANDE_COMBO, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_GS_4_SPAWN_EGG = ITEMS.register("passenger_gs_4_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_GS_4, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_GS_4_OBSERVATORY_SPAWN_EGG = ITEMS.register("passenger_gs_4_observatory_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_GS_4_OBSERVATORY, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_GS_4_TAIL_SPAWN_EGG = ITEMS.register("passenger_gs_4_tail_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_GS_4_TAIL, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_HIGH_SPEED_CAR_ZERO_ED_SPAWN_EGG = ITEMS.register("passenger_high_speed_car_zero_ed_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_HIGH_SPEED_CAR_ZERO_ED, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_ICE_1_CLASS_SPAWN_EGG = ITEMS.register("passenger_ice_1_class_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_ICE_1_CLASS, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_ICE_2_CLASS_SPAWN_EGG = ITEMS.register("passenger_ice_2_class_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_ICE_2_CLASS, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_ICE_RESTAURANT_SPAWN_EGG = ITEMS.register("passenger_ice_restaurant_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_ICE_RESTAURANT, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_MILW_SPAWN_EGG = ITEMS.register("passenger_milw_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_MILW, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_MILW_TAIL_SPAWN_EGG = ITEMS.register("passenger_milw_tail_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_MILW_TAIL, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_RHEINGOLD_SPAWN_EGG = ITEMS.register("passenger_rheingold_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_RHEINGOLD, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_RHEINGOLD_DINING_1_SPAWN_EGG = ITEMS.register("passenger_rheingold_dining_1_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_RHEINGOLD_DINING_1, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_RHEINGOLD_DINING_2_SPAWN_EGG = ITEMS.register("passenger_rheingold_dining_2_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_RHEINGOLD_DINING_2, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_RHEINGOLD_PANORAMA_SPAWN_EGG = ITEMS.register("passenger_rheingold_panorama_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_RHEINGOLD_PANORAMA, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_TRAM_NY_SPAWN_EGG = ITEMS.register("passenger_tram_ny_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_TRAM_NY, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_1_CLASS_DB_SPAWN_EGG = ITEMS.register("passenger_1_class_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_1_CLASS_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> PASSENGER_2_CLASS_DB_SPAWN_EGG = ITEMS.register("passenger_2_class_db_spawn_egg",
        () -> new RollingStockSpawnEggItem(
            TCEntities.PASSENGER_2_CLASS_DB, new Item.Properties()));
    public static final DeferredHolder<Item, Item> RAIL_SMALL_STRAIGHT = ITEMS.register("rail_small_straight",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.SMALL_STRAIGHT));
    public static final DeferredHolder<Item, Item> RAIL_MEDIUM_STRAIGHT = ITEMS.register("rail_medium_straight",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.MEDIUM_STRAIGHT));
    public static final DeferredHolder<Item, Item> RAIL_LONG_STRAIGHT = ITEMS.register("rail_long_straight",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.LONG_STRAIGHT));
    public static final DeferredHolder<Item, Item> RAIL_ROAD_CROSSING = ITEMS.register("rail_road_crossing",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.SMALL_ROAD_CROSSING));
    public static final DeferredHolder<Item, Item> RAIL_ROAD_CROSSING_1 = ITEMS.register("rail_road_crossing_1",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.SMALL_ROAD_CROSSING_1));
    public static final DeferredHolder<Item, Item> RAIL_ROAD_CROSSING_2 = ITEMS.register("rail_road_crossing_2",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.SMALL_ROAD_CROSSING_2));
    public static final DeferredHolder<Item, Item> RAIL_TURN_MEDIUM = ITEMS.register("rail_turn_medium",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.MEDIUM_TURN));
    public static final DeferredHolder<Item, Item> RAIL_TURN_LARGE = ITEMS.register("rail_turn_large",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.LARGE_TURN));
    public static final DeferredHolder<Item, Item> RAIL_TURN_VERY_LARGE = ITEMS.register("rail_turn_very_large",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.VERY_LARGE_TURN));
    public static final DeferredHolder<Item, Item> RAIL_SWITCH_MEDIUM = ITEMS.register("rail_switch_medium",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.MEDIUM_SWITCH));
    public static final DeferredHolder<Item, Item> RAIL_SWITCH_LARGE = ITEMS.register("rail_switch_large",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.LARGE_SWITCH));
    public static final DeferredHolder<Item, Item> RAIL_SWITCH_PARALLEL = ITEMS.register("rail_switch_parallel",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.MEDIUM_PARALLEL_SWITCH));
    public static final DeferredHolder<Item, Item> RAIL_TWO_WAYS_CROSSING = ITEMS.register("rail_two_ways_crossing",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.TWO_WAYS_CROSSING));
    public static final DeferredHolder<Item, Item> RAIL_SLOPE_WOOD = ITEMS.register("rail_slope_wood",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.SLOPE_WOOD));
    public static final DeferredHolder<Item, Item> RAIL_SLOPE_GRAVEL = ITEMS.register("rail_slope_gravel",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.SLOPE_GRAVEL));
    public static final DeferredHolder<Item, Item> RAIL_SLOPE_BALLAST = ITEMS.register("rail_slope_ballast",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.SLOPE_BALLAST));
    public static final DeferredHolder<Item, Item> RAIL_LARGE_SLOPE_WOOD = ITEMS.register("rail_large_slope_wood",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.LARGE_SLOPE_WOOD));
    public static final DeferredHolder<Item, Item> RAIL_LARGE_SLOPE_GRAVEL = ITEMS.register("rail_large_slope_gravel",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.LARGE_SLOPE_GRAVEL));
    public static final DeferredHolder<Item, Item> RAIL_LARGE_SLOPE_BALLAST = ITEMS.register("rail_large_slope_ballast",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.LARGE_SLOPE_BALLAST));
    public static final DeferredHolder<Item, Item> RAIL_VERY_LARGE_SLOPE_WOOD = ITEMS.register("rail_very_large_slope_wood",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.VERY_LARGE_SLOPE_WOOD));
    public static final DeferredHolder<Item, Item> RAIL_VERY_LARGE_SLOPE_GRAVEL = ITEMS.register("rail_very_large_slope_gravel",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.VERY_LARGE_SLOPE_GRAVEL));
    public static final DeferredHolder<Item, Item> RAIL_VERY_LARGE_SLOPE_BALLAST = ITEMS.register("rail_very_large_slope_ballast",
        () -> new ItemTCRail(traincraft.blocks.rail.TrackType.VERY_LARGE_SLOPE_BALLAST));

}

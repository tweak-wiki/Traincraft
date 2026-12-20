/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import traincraft.Traincraft;
import traincraft.blocks.assemblytable.BlockAssemblyTable;
import traincraft.blocks.distillery.BlockDistillery;
import traincraft.blocks.openhearthfurnace.BlockOpenHearthFurnace;
import traincraft.blocks.signal.BlockSignal;
import traincraft.blocks.switchstand.BlockSwitchStand;
import traincraft.blocks.trainworkbench.BlockTrainWorkbench;
import traincraft.tile.TCTiles;
import traincraft.tile.TileBattery;
import traincraft.tile.TileDieselGenerator;
import traincraft.tile.TileWaterWheel;
import traincraft.tile.TileWindMill;

public class TCBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.createBlocks(Traincraft.MOD_ID);

    public static final DeferredHolder<Block, Block> OIL_SAND = BLOCKS.register("oil_sand",
        () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.SAND)));

    public static final DeferredHolder<Block, Block> PETROL_ORE = BLOCKS.register("petrol_ore",
        () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3.0f, 3.0f)));

    public static final DeferredHolder<Block, Block> COPPER_ORE = BLOCKS.register("copper_ore",
        () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3.0f, 3.0f)));

    // Liquid blocks have no BlockItem (vanilla pattern): place/scoop via buckets.
    public static final DeferredHolder<Block, LiquidBlock> OIL = BLOCKS.register("oil",
        () -> new LiquidBlock(traincraft.liquids.TCLiquids.OIL.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));

    public static final DeferredHolder<Block, LiquidBlock> REFINED_FUEL = BLOCKS.register("refined_fuel",
        () -> new LiquidBlock(traincraft.liquids.TCLiquids.REFINED_FUEL.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));

    public static final DeferredHolder<Block, LiquidBlock> DIESEL = BLOCKS.register("diesel",
        () -> new LiquidBlock(traincraft.liquids.TCLiquids.DIESEL.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));

    public static final DeferredHolder<Block, Block> BALLAST = BLOCKS.register("ballast",
        () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.GRAVEL)));

    public static final DeferredHolder<Block, traincraft.blocks.lantern.BlockLantern> LANTERN = BLOCKS.register("lantern",
        () -> new traincraft.blocks.lantern.BlockLantern(BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).lightLevel(state -> 0)));

    public static final DeferredHolder<Block, Block> BRIDGE_PILLAR = BLOCKS.register("bridge_pillar",
        () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).strength(2.0f, 6.0f)));

    public static final DeferredHolder<Block, Block> STOPPER = BLOCKS.register("stopper",
        () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2.0f, 6.0f)));

    public static final DeferredHolder<Block, BlockDistillery> DISTILLERY = BLOCKS.register("distillery",
        () -> new BlockDistillery(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0f, 6.0f).noOcclusion()));

    public static final DeferredHolder<Block, BlockAssemblyTable> ASSEMBLY_TABLE_I = BLOCKS.register("assembly_table_i",
        () -> new BlockAssemblyTable(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0f, 6.0f).noOcclusion(), 1));

    public static final DeferredHolder<Block, BlockAssemblyTable> ASSEMBLY_TABLE_II = BLOCKS.register("assembly_table_ii",
        () -> new BlockAssemblyTable(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0f, 6.0f).noOcclusion(), 2));

    public static final DeferredHolder<Block, BlockAssemblyTable> ASSEMBLY_TABLE_III = BLOCKS.register("assembly_table_iii",
        () -> new BlockAssemblyTable(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0f, 6.0f).noOcclusion(), 3));

    public static final DeferredHolder<Block, BlockTrainWorkbench> TRAIN_WORKBENCH = BLOCKS.register("train_workbench",
        () -> new BlockTrainWorkbench(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0f, 6.0f).noOcclusion()));

    public static final DeferredHolder<Block, BlockOpenHearthFurnace> OPEN_HEARTH_FURNACE = BLOCKS.register("open_hearth_furnace",
        () -> new BlockOpenHearthFurnace(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0f, 6.0f).noOcclusion().lightLevel(s -> s.getValue(BlockOpenHearthFurnace.ACTIVE) ? 12 : 0)));

    public static final DeferredHolder<Block, BlockTickingEntity<TileWaterWheel>> WATER_WHEEL = BLOCKS.register("water_wheel",
        () -> new BlockTickingEntity<>(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.0f, 3.0f), TCTiles.WATER_WHEEL, TileWaterWheel::new, TileWaterWheel::serverTick));

    public static final DeferredHolder<Block, BlockTickingEntity<TileWindMill>> WIND_MILL = BLOCKS.register("wind_mill",
        () -> new BlockTickingEntity<>(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.0f, 3.0f), TCTiles.WIND_MILL, TileWindMill::new, TileWindMill::serverTick));

    public static final DeferredHolder<Block, BlockTickingEntity<TileDieselGenerator>> GENERATOR_DIESEL = BLOCKS.register("generator_diesel",
        () -> new BlockTickingEntity<>(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0f, 6.0f), TCTiles.GENERATOR_DIESEL, TileDieselGenerator::new, TileDieselGenerator::serverTick));

    public static final DeferredHolder<Block, BlockTickingEntity<TileBattery>> BATTERY = BLOCKS.register("battery",
        () -> new BlockTickingEntity<>(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0f, 6.0f), TCTiles.BATTERY, TileBattery::new, null));

    public static final DeferredHolder<Block, BlockSignal> SIGNAL = BLOCKS.register("signal",
        () -> new BlockSignal(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2.0f, 6.0f).noOcclusion()));

    public static final DeferredHolder<Block, BlockSwitchStand> SWITCH_STAND = BLOCKS.register("switch_stand",
        () -> new BlockSwitchStand(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2.0f, 6.0f).noOcclusion()));

    // Custom rails. The block id matches the historical "rail_steel" / "rail_copper" item ids
    // so existing recipes continue to produce a placeable rail.
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockTCRail> RAIL_STEEL = BLOCKS.register("rail_steel",
        () -> new traincraft.blocks.rail.BlockTCRail(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), 1.5));

    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockTCRail> RAIL_COPPER = BLOCKS.register("rail_copper",
        () -> new traincraft.blocks.rail.BlockTCRail(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), 1.2));

    // Special tracks (Railcraft-style behaviors on vanilla rail shapes).
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_ENERGY = BLOCKS.register("track_energy",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.ENERGY));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_DETECTOR_FREIGHT = BLOCKS.register("track_detector_freight",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.DETECTOR_FREIGHT));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_DETECTOR_PASSENGER = BLOCKS.register("track_detector_passenger",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.DETECTOR_PASSENGER));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_DETECTOR_LOCO = BLOCKS.register("track_detector_loco",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.DETECTOR_LOCO));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_DETECTOR_STEAM = BLOCKS.register("track_detector_steam",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.DETECTOR_STEAM));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_DETECTOR_DIESEL = BLOCKS.register("track_detector_diesel",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.DETECTOR_DIESEL));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_DETECTOR_TANK = BLOCKS.register("track_detector_tank",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.DETECTOR_TANK));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_HORN = BLOCKS.register("track_horn",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.HORN));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_BOARDING_ANIMAL = BLOCKS.register("track_boarding_animal",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.BOARDING_ANIMAL));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_BOARDING_MOB = BLOCKS.register("track_boarding_mob",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.BOARDING_MOB));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_DISEMBARK = BLOCKS.register("track_disembark",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.DISEMBARK));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_SPEED = BLOCKS.register("track_speed",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.SPEED));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_HOLDING = BLOCKS.register("track_holding",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.HOLDING));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_STATION = BLOCKS.register("track_station",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.STATION));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_COUPLER = BLOCKS.register("track_coupler",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.COUPLER));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_SNOWY = BLOCKS.register("track_snowy",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.SNOWY));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_SNOWY_STEEL = BLOCKS.register("track_snowy_steel",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.SNOWY_STEEL));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockSpecialTrack> TRACK_SNOWY_COPPER = BLOCKS.register("track_snowy_copper",
        () -> new traincraft.blocks.rail.BlockSpecialTrack(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), traincraft.blocks.rail.BlockSpecialTrack.Kind.SNOWY_COPPER));

    /** Curved rail block; one per cell along a Bezier track segment. */
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockTCCurvedRail> CURVED_RAIL = BLOCKS.register("curved_rail",
        () -> new traincraft.blocks.rail.BlockTCCurvedRail(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL), 1.5));

    // MTC/PDM control blocks (upstream: rock, hardness 3.5, metal sound).
    public static final DeferredHolder<Block, traincraft.blocks.mtc.BlockMtc> MTC_TRANSMITTER_SPEED = BLOCKS.register("mtc_transmitter_speed",
        () -> new traincraft.blocks.mtc.BlockMtc(mtcProps(), traincraft.blocks.mtc.BlockMtc.Kind.SPEED));
    public static final DeferredHolder<Block, traincraft.blocks.mtc.BlockMtc> MTC_TRANSMITTER_MTC = BLOCKS.register("mtc_transmitter_mtc",
        () -> new traincraft.blocks.mtc.BlockMtc(mtcProps(), traincraft.blocks.mtc.BlockMtc.Kind.MTC));
    public static final DeferredHolder<Block, traincraft.blocks.mtc.BlockMtc> ATO_STOP_TRANSMITTER = BLOCKS.register("ato_stop_transmitter",
        () -> new traincraft.blocks.mtc.BlockMtc(mtcProps(), traincraft.blocks.mtc.BlockMtc.Kind.ATO));
    public static final DeferredHolder<Block, traincraft.blocks.mtc.BlockMtc> MTC_RECEIVER = BLOCKS.register("mtc_receiver",
        () -> new traincraft.blocks.mtc.BlockMtc(mtcProps(), traincraft.blocks.mtc.BlockMtc.Kind.RECEIVER));
    public static final DeferredHolder<Block, traincraft.blocks.mtc.BlockMtc> MTC_DESTINATION = BLOCKS.register("mtc_destination",
        () -> new traincraft.blocks.mtc.BlockMtc(mtcProps(), traincraft.blocks.mtc.BlockMtc.Kind.DESTINATION));
    public static final DeferredHolder<Block, traincraft.blocks.mtc.BlockMtc> PDM_RADIO = BLOCKS.register("pdm_radio",
        () -> new traincraft.blocks.mtc.BlockMtc(mtcProps(), traincraft.blocks.mtc.BlockMtc.Kind.RADIO));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockTCRailMaster> TC_RAIL = BLOCKS.register("tc_rail",
        () -> new traincraft.blocks.rail.BlockTCRailMaster(railProps()));
    public static final DeferredHolder<Block, traincraft.blocks.rail.BlockTCRailGag> TC_RAIL_GAG = BLOCKS.register("tc_rail_gag",
        () -> new traincraft.blocks.rail.BlockTCRailGag(railProps()));

    private static BlockBehaviour.Properties railProps() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL);
    }
    private static BlockBehaviour.Properties mtcProps() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5f, 6.0f);
    }
}

/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import traincraft.blocks.TCBlocks;
import traincraft.blocks.assemblytable.TileAssemblyTable;
import traincraft.items.TCItems;

public class AssemblyGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    private static TileAssemblyTable place(GameTestHelper helper, BlockPos rel, net.minecraft.world.level.block.Block block) {
        helper.setBlock(rel, block);
        return helper.getBlockEntity(rel);
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void tierOneCrafts(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TileAssemblyTable be = place(helper, new BlockPos(2, 1, 2), TCBlocks.ASSEMBLY_TABLE_I.get());
        if (be == null) {
            helper.fail("assembly table block entity missing");
            return;
        }
        var grid = be.getItemHandler();
        grid.setStackInSlot(0, new ItemStack(Items.OAK_PLANKS, 4));
        grid.setStackInSlot(1, new ItemStack(Items.IRON_INGOT, 2));
        if (be.getCurrentRecipe() == null) {
            helper.fail("no tier-1 recipe matched");
            return;
        }
        if (!grid.getStackInSlot(TileAssemblyTable.OUTPUT_START).is(TCItems.BOGIE_WOOD.get())) {
            helper.fail("output preview is not the wooden bogie");
            return;
        }
        be.onItemCrafted();
        if (!grid.getStackInSlot(0).isEmpty() || !grid.getStackInSlot(1).isEmpty()) {
            helper.fail("ingredients not consumed");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void tierTwoCrafts(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TileAssemblyTable be = place(helper, new BlockPos(2, 1, 2), TCBlocks.ASSEMBLY_TABLE_II.get());
        if (be == null) {
            helper.fail("assembly table block entity missing");
            return;
        }
        // Camshaft grid is unambiguous: no other tier<=2 recipe is a positional subset of it.
        var grid = be.getItemHandler();
        grid.setStackInSlot(0, new ItemStack(TCItems.STEEL_INGOT.get(), 4));
        grid.setStackInSlot(1, new ItemStack(Items.IRON_INGOT, 2));
        if (be.getCurrentRecipe() == null) {
            helper.fail("no tier-2 recipe matched");
            return;
        }
        if (!grid.getStackInSlot(TileAssemblyTable.OUTPUT_START).is(TCItems.CAMSHAFT.get())) {
            helper.fail("output preview is not the camshaft");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void tierThreeCrafts(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TileAssemblyTable be = place(helper, new BlockPos(2, 1, 2), TCBlocks.ASSEMBLY_TABLE_III.get());
        if (be == null) {
            helper.fail("assembly table block entity missing");
            return;
        }
        var grid = be.getItemHandler();
        grid.setStackInSlot(0, new ItemStack(TCItems.COPPER_INGOT.get(), 4));
        grid.setStackInSlot(1, new ItemStack(Items.IRON_INGOT, 2));
        grid.setStackInSlot(2, new ItemStack(TCItems.FINE_COPPER_WIRE.get(), 2));
        if (be.getCurrentRecipe() == null) {
            helper.fail("no tier-3 recipe matched");
            return;
        }
        if (!grid.getStackInSlot(TileAssemblyTable.OUTPUT_START).is(TCItems.TRANSFORMER.get())) {
            helper.fail("output preview is not the transformer");
            return;
        }
        helper.succeed();
    }
}

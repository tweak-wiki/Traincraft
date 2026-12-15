/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import traincraft.blocks.TCBlocks;
import traincraft.blocks.trainworkbench.TileTrainWorkbench;
import traincraft.items.TCItems;

public class WorkbenchGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    private static TileTrainWorkbench bench(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.TRAIN_WORKBENCH.get());
        return helper.getBlockEntity(new BlockPos(2, 1, 2));
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void selectAndCraft(GameTestHelper helper) {
        TileTrainWorkbench be = bench(helper);
        if (be == null) {
            helper.fail("workbench block entity missing");
            return;
        }
        be.select(ResourceLocation.fromNamespaceAndPath(NS, "freight_cart"));
        // Converted 1.7.10 freight recipe with counts.
        var grid = be.getItemHandler();
        grid.setStackInSlot(0, new ItemStack(Items.OAK_PLANKS, 6));
        grid.setStackInSlot(1, new ItemStack(TCItems.BOGIE_IRON.get(), 2));
        grid.setStackInSlot(2, new ItemStack(TCItems.FRAME_IRON.get(), 2));
        grid.setStackInSlot(3, new ItemStack(Items.IRON_INGOT, 2));
        grid.setStackInSlot(8, new ItemStack(Items.CHEST, 2));
        if (be.getCurrentRecipe() == null) {
            helper.fail("no recipe matched the grid");
            return;
        }
        if (!grid.getStackInSlot(TileTrainWorkbench.OUTPUT_SLOT).is(TCItems.FREIGHT_CART_SPAWN_EGG.get())) {
            helper.fail("output preview is not the freight cart egg");
            return;
        }
        be.consumeIngredients();
        if (!grid.getStackInSlot(0).isEmpty() || !grid.getStackInSlot(8).isEmpty()) {
            helper.fail("ingredients not consumed by count");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void wrongGridEmpty(GameTestHelper helper) {
        TileTrainWorkbench be = bench(helper);
        if (be == null) {
            helper.fail("workbench block entity missing");
            return;
        }
        be.select(ResourceLocation.fromNamespaceAndPath(NS, "freight_cart"));
        be.getItemHandler().setStackInSlot(0, new ItemStack(Items.OAK_PLANKS, 6));
        if (be.getCurrentRecipe() != null
            || !be.getItemHandler().getStackInSlot(TileTrainWorkbench.OUTPUT_SLOT).isEmpty()) {
            helper.fail("partial grid produced a preview");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void noSelectionEmpty(GameTestHelper helper) {
        TileTrainWorkbench be = bench(helper);
        if (be == null) {
            helper.fail("workbench block entity missing");
            return;
        }
        var grid = be.getItemHandler();
        grid.setStackInSlot(0, new ItemStack(Items.OAK_PLANKS, 6));
        grid.setStackInSlot(1, new ItemStack(TCItems.BOGIE_IRON.get(), 2));
        grid.setStackInSlot(2, new ItemStack(TCItems.FRAME_IRON.get(), 2));
        grid.setStackInSlot(3, new ItemStack(Items.IRON_INGOT, 2));
        grid.setStackInSlot(8, new ItemStack(Items.CHEST, 2));
        if (be.getCurrentRecipe() != null) {
            helper.fail("grid matched without a selection");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void dupePairDisambiguates(GameTestHelper helper) {
        // Southern 1102 and Shay share identical 1.7.10 materials; the selection picks the output.
        TileTrainWorkbench be = bench(helper);
        if (be == null) {
            helper.fail("workbench block entity missing");
            return;
        }
        var grid = be.getItemHandler();
        grid.setStackInSlot(1, new ItemStack(TCItems.BOGIE_IRON.get(), 3));
        grid.setStackInSlot(2, new ItemStack(TCItems.FRAME_IRON.get(), 2));
        grid.setStackInSlot(3, new ItemStack(Items.IRON_INGOT, 2));
        grid.setStackInSlot(4, new ItemStack(TCItems.CHIMNEY_IRON.get()));
        grid.setStackInSlot(5, new ItemStack(TCItems.CAB_IRON.get()));
        grid.setStackInSlot(6, new ItemStack(TCItems.BOILER_IRON.get(), 2));
        grid.setStackInSlot(7, new ItemStack(TCItems.FIREBOX_IRON.get()));
        grid.setStackInSlot(8, new ItemStack(Items.COAL));
        be.select(ResourceLocation.fromNamespaceAndPath(NS, "locomotive_steam_southern_1102"));
        if (!grid.getStackInSlot(TileTrainWorkbench.OUTPUT_SLOT).is(TCItems.LOCOMOTIVE_STEAM_SOUTHERN_1102_SPAWN_EGG.get())) {
            helper.fail("southern selection did not preview southern egg");
            return;
        }
        be.select(ResourceLocation.fromNamespaceAndPath(NS, "locomotive_steam_shay"));
        if (!grid.getStackInSlot(TileTrainWorkbench.OUTPUT_SLOT).is(TCItems.LOCOMOTIVE_STEAM_SHAY_SPAWN_EGG.get())) {
            helper.fail("shay selection did not preview shay egg");
            return;
        }
        helper.succeed();
    }
}

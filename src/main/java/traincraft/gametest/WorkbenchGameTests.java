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
import traincraft.blocks.TCBlocks;
import traincraft.blocks.trainworkbench.TileTrainWorkbench;
import traincraft.items.TCItems;

public class WorkbenchGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void positionalCraft(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.TRAIN_WORKBENCH.get());
        TileTrainWorkbench be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        if (be == null) {
            helper.fail("workbench block entity missing");
            return;
        }
        // Freight-cart recipe: chest/iron bogies/iron frame/steel ingot in fixed slots.
        var grid = be.getItemHandler();
        grid.setStackInSlot(1, new ItemStack(Items.CHEST));
        grid.setStackInSlot(3, new ItemStack(TCItems.BOGIE_IRON.get()));
        grid.setStackInSlot(4, new ItemStack(TCItems.FRAME_IRON.get()));
        grid.setStackInSlot(5, new ItemStack(TCItems.BOGIE_IRON.get()));
        grid.setStackInSlot(7, new ItemStack(TCItems.STEEL_INGOT.get()));
        if (be.getCurrentRecipe() == null) {
            helper.fail("no recipe matched the grid");
            return;
        }
        ItemStack preview = grid.getStackInSlot(TileTrainWorkbench.OUTPUT_SLOT);
        if (!preview.is(TCItems.FREIGHT_CART_SPAWN_EGG.get())) {
            helper.fail("output preview is not the freight cart egg");
            return;
        }
        be.consumeIngredients();
        if (!grid.getStackInSlot(1).isEmpty() || !grid.getStackInSlot(4).isEmpty()) {
            helper.fail("ingredients not consumed");
            return;
        }
        helper.succeed();
    }
}

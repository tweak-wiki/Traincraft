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
import traincraft.blocks.openhearthfurnace.TileOpenHearthFurnace;

public class FurnaceGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 500, required = true)
    public static void smeltsInput(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.OPEN_HEARTH_FURNACE.get());
        TileOpenHearthFurnace be = helper.getBlockEntity(new BlockPos(2, 1, 2));
        if (be == null) {
            helper.fail("furnace block entity missing");
            return;
        }
        be.getItemHandler().insertItem(TileOpenHearthFurnace.INPUT_SLOT, new ItemStack(Items.IRON_ORE, 2), false);
        be.getItemHandler().insertItem(TileOpenHearthFurnace.FUEL_SLOT, new ItemStack(Items.COAL, 2), false);
        helper.succeedWhen(() -> {
            if (!be.getItemHandler().getStackInSlot(TileOpenHearthFurnace.OUTPUT_SLOT).is(Items.IRON_INGOT)) {
                helper.fail("furnace has not smelted iron yet");
            }
        });
    }
}

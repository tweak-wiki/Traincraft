/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import traincraft.items.TCItems;

public class RecipeBookGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void showsRecipe(GameTestHelper helper) {
        FakePlayer player = TCGameTests.fakePlayer(helper, "tc-reader");
        ItemStack book = new ItemStack(TCItems.RECIPE_BOOK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, book);
        var result = TCItems.RECIPE_BOOK.get().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        if (!result.getResult().consumesAction()) {
            helper.fail("recipe book use did not open");
            return;
        }
        helper.succeed();
    }
}

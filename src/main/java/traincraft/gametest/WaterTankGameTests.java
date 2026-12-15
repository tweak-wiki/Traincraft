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
import net.minecraft.world.phys.Vec3;
import traincraft.api.AbstractRollingStock;
import traincraft.entity.TCEntities;
import traincraft.items.TCItems;

public class WaterTankGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void fillsTender(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        AbstractRollingStock<?> tender = (AbstractRollingStock<?>) helper.spawn(
                TCEntities.TENDER_4000.get(), new BlockPos(2, 2, 2));
        var player = TCGameTests.fakePlayer(helper, "tc-fireman");
        player.getAbilities().instabuild = true;
        ItemStack buckets = new ItemStack(TCItems.WATER_TANK_BUCKETS.get(), 16);
        boolean filled = tender.handlePlayerClickWithItem(
                player, InteractionHand.MAIN_HAND, buckets, Vec3.ZERO);
        if (!filled) {
            helper.fail("bucket did not fill tender");
            return;
        }
        int amount = tender.getFluidTank(null).getFluidInTank(0).getAmount();
        if (amount <= 0) {
            helper.fail("tender tank still empty");
            return;
        }
        helper.succeed();
    }
}

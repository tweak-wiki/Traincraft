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
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import traincraft.api.LocomotiveSteam;
import traincraft.entity.TCEntities;

public class HudGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void locoHudRenders(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        var loco = (LocomotiveSteam<?>) helper.spawn(
                TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), new BlockPos(8, 2, 8));
        String cold = loco.statusForDriver().getString();
        if (!cold.contains("Water: 0%")) {
            helper.fail("dry loco misreported: " + cold);
            return;
        }
        loco.getFluidTank(null).fill(new FluidStack(Fluids.WATER, 1000),
                net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        loco.getInventory(null).insertItem(LocomotiveSteam.BURN_SLOT,
                new ItemStack(Items.COAL, 1), false);
        helper.runAfterDelay(120, () -> {
            String hot = loco.statusForDriver().getString();
            if (loco.burnTime <= 0 && loco.getTemperature() <= 300) {
                helper.fail("loco never lit: " + hot);
                return;
            }
            if (!hot.contains("Water:") || !hot.contains("Burn:")) {
                helper.fail("hud missing fields: " + hot);
                return;
            }
            helper.succeed();
        });
    }
}

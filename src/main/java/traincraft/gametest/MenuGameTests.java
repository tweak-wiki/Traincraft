/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.common.util.FakePlayer;
import traincraft.blocks.assemblytable.ContainerAssemblyTable;
import traincraft.blocks.distillery.ContainerDistillery;
import traincraft.blocks.openhearthfurnace.ContainerOpenHearthFurnace;
import traincraft.blocks.trainworkbench.ContainerTrainWorkbench;

public class MenuGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void nullTileSafe(GameTestHelper helper) {
        // Client-side menus are built without a tile; they must not throw and must expose
        // the same slot layout the server uses so shift-clicks stay aligned.
        Inventory inv = new Inventory(TCGameTests.fakePlayer(helper, "tc-guest"));
        if (new ContainerDistillery(0, inv).slots.size() != 5 + 36) {
            helper.fail("distillery client slots wrong");
            return;
        }
        if (new ContainerOpenHearthFurnace(0, inv).slots.size() != 3 + 36) {
            helper.fail("furnace client slots wrong");
            return;
        }
        if (new ContainerAssemblyTable(0, inv).slots.size() != 26 + 36) {
            helper.fail("assembly client slots wrong");
            return;
        }
        if (new ContainerTrainWorkbench(0, inv).slots.size() != 10 + 36) {
            helper.fail("workbench client slots wrong");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void vehicleSlots(GameTestHelper helper) {
        // Server-side vehicle menus expose stock slots plus the player inventory.
        Inventory inv = new Inventory(TCGameTests.fakePlayer(helper, "tc-driver"));
        var pos = new net.minecraft.core.BlockPos(2, 2, 2);
        var loco = (traincraft.api.AbstractRollingStock<?>) helper.spawn(
                traincraft.entity.TCEntities.LOCOMOTIVE_STEAM_SMALL.get(), pos);
        var tender = (traincraft.api.AbstractRollingStock<?>) helper.spawn(
                traincraft.entity.TCEntities.TENDER_4000.get(), pos);
        var tank = (traincraft.api.AbstractRollingStock<?>) helper.spawn(
                traincraft.entity.TCEntities.TANK_WAGON.get(), pos);
        var work = (traincraft.api.AbstractRollingStock<?>) helper.spawn(
                traincraft.entity.TCEntities.CART_WORK.get(), pos);
        var builder = (traincraft.api.AbstractRollingStock<?>) helper.spawn(
                traincraft.entity.TCEntities.CART_TRACKS_BUILDER.get(), pos);
        var jukebox = (traincraft.api.AbstractRollingStock<?>) helper.spawn(
                traincraft.entity.TCEntities.CART_JUKE_BOX.get(), pos);
        check(helper, "loco", new traincraft.gui.ContainerLocoMenu(0, inv, loco, false), 11 + 36);
        check(helper, "tender", new traincraft.gui.ContainerTenderMenu(0, inv, tender), 10 + 36);
        check(helper, "liquid", new traincraft.gui.ContainerLiquidMenu(0, inv, tank), 2 + 36);
        check(helper, "work", new traincraft.gui.ContainerWorkMenu(0, inv, work), 3 + 36);
        check(helper, "builder", new traincraft.gui.ContainerBuilderMenu(0, inv, builder), 8 + 36);
        // Jukebox has no slots: URL field only, as upstream.
        check(helper, "jukebox", new traincraft.gui.ContainerJukeboxMenu(0, inv, jukebox), 0);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, String name,
                              net.minecraft.world.inventory.AbstractContainerMenu menu, int expected) {
        if (menu.slots.size() != expected) {
            helper.fail(name + " slots " + menu.slots.size() + ", expected " + expected);
        }
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void jukeboxUrlValidation(GameTestHelper helper) {
        var level = helper.getLevel();
        if (traincraft.network.TCPackets.setJukeboxUrl(level, -1, "http://x/stream.mp3", null)) {
            helper.fail("missing cart accepted");
            return;
        }
        if (traincraft.network.TCPackets.setJukeboxUrl(level, -1, "x".repeat(1001), null)) {
            helper.fail("oversize URL accepted");
            return;
        }
        var jukebox = (traincraft.entity.stock.JukeBoxBase) helper.spawn(
                traincraft.entity.TCEntities.CART_JUKE_BOX.get(),
                new net.minecraft.core.BlockPos(2, 2, 2));
        var player = TCGameTests.fakePlayer(helper, "tc-dj");
        var at = helper.absolutePos(new net.minecraft.core.BlockPos(2, 2, 2));
        player.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        if (!traincraft.network.TCPackets.setJukeboxUrl(
                level, jukebox.getId(), "http://x/stream.mp3", player)) {
            helper.fail("valid URL rejected");
            return;
        }
        if (!"http://x/stream.mp3".equals(jukebox.getStreamURL())) {
            helper.fail("URL not applied");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 500, required = true)
    public static void workCartSmelts(GameTestHelper helper) {
        var work = (traincraft.entity.stock.WorkCartBase<?>) helper.spawn(
                traincraft.entity.TCEntities.CART_WORK.get(),
                new net.minecraft.core.BlockPos(2, 2, 2));
        var handler = (net.neoforged.neoforge.items.ItemStackHandler) work.getInventory(null);
        handler.setStackInSlot(traincraft.entity.stock.WorkCartBase.INPUT_SLOT,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_ORE));
        handler.setStackInSlot(traincraft.entity.stock.WorkCartBase.FUEL_SLOT,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL));
        helper.runAfterDelay(300, () -> {
            var out = handler.getStackInSlot(traincraft.entity.stock.WorkCartBase.OUTPUT_SLOT);
            if (!out.is(net.minecraft.world.item.Items.IRON_INGOT)) {
                helper.fail("work cart did not smelt, got " + out);
                return;
            }
            helper.succeed();
        });
    }
}

/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayer;
import traincraft.entity.TCEntities;
import traincraft.entity.rollingstock.EntityFreightCart;

import java.util.List;
import java.util.OptionalInt;
import java.util.UUID;

public class FreightGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    /** FakePlayer stubs openMenu (no connection); the spy records the provider instead. */
    static class MenuSpyPlayer extends FakePlayer {
        MenuProvider opened;

        MenuSpyPlayer(ServerLevel level, GameProfile profile) {
            super(level, profile);
        }

        @Override
        public OptionalInt openMenu(MenuProvider provider) {
            this.opened = provider;
            return OptionalInt.of(1);
        }
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void chestOpens(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        EntityFreightCart cart = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 4));
        MenuSpyPlayer player = new MenuSpyPlayer(helper.getLevel(),
            new GameProfile(UUID.randomUUID(), "tc-loader"));
        player.setShiftKeyDown(true);
        InteractionResult result = cart.interact(player, InteractionHand.MAIN_HAND);
        if (!result.consumesAction()) {
            helper.fail("sneak + empty-hand did not open cargo");
            return;
        }
        if (player.opened == null) {
            helper.fail("cargo menu provider never passed to player");
            return;
        }
        java.util.Optional<String> key = player.opened.getDisplayName().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t
            ? java.util.Optional.of(t.getKey()) : java.util.Optional.empty();
        if (!key.map("entity.traincraft.freight_cart"::equals).orElse(false)) {
            helper.fail("wrong cargo menu: " + player.opened.getDisplayName().getString());
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void dropsOnDeath(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        EntityFreightCart cart = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 4));
        cart.getInventory(null).insertItem(0, new ItemStack(Items.DIRT, 3), false);
        cart.remove(Entity.RemovalReason.KILLED);
        BlockPos abs = helper.absolutePos(new BlockPos(2, 2, 4));
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
            new AABB(abs).inflate(4.0));
        if (drops.stream().noneMatch(e -> e.getItem().is(Items.DIRT))) {
            helper.fail("cargo did not drop on death");
            return;
        }
        helper.succeed();
    }
}

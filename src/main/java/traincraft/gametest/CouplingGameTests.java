/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import traincraft.entity.TCEntities;
import traincraft.entity.rollingstock.EntityFreightCart;

public class CouplingGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void linksTwoStock(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        EntityFreightCart a = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 4));
        EntityFreightCart b = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 6));
        if (!a.canLinkToAnotherRollingStock(b, null)) {
            helper.fail("carts refused to link");
            return;
        }
        a.linkToAnotherRollingStock(b, null);
        if (a.getNext() != b || b.getPrevious() != a) {
            helper.fail("link not reciprocal");
            return;
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void persistAcrossReload(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        EntityFreightCart a = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 4));
        EntityFreightCart b = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 6));
        a.linkToAnotherRollingStock(b, null);

        CompoundTag tag = new CompoundTag();
        a.saveWithoutId(tag);
        if (!tag.hasUUID("link_next")) {
            helper.fail("link_next missing from NBT");
            return;
        }

        EntityFreightCart restored = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 8));
        restored.load(tag);
        helper.succeedWhen(() -> {
            if (restored.getNext() == null) {
                helper.fail("link UUID did not resolve after load");
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void breaksWhenFar(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        EntityFreightCart a = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 2));
        EntityFreightCart b = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 4));
        a.linkToAnotherRollingStock(b, null);
        // Yank the follower far away: coupling must not teleport it back.
        Vec3 flung = helper.absolutePos(new BlockPos(13, 2, 13)).getCenter();
        b.setPos(flung.x, flung.y, flung.z);
        helper.runAtTickTime(20, () -> {
            Vec3 now = b.position();
            double dx = now.x - flung.x;
            double dz = now.z - flung.z;
            if (dx * dx + dz * dz > 0.25) {
                helper.fail("distant follower was yanked toward leader");
            } else {
                helper.succeed();
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void unlinksOnRemove(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        EntityFreightCart a = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 2));
        EntityFreightCart b = helper.spawn(TCEntities.FREIGHT_CART.get(), new BlockPos(2, 2, 4));
        a.linkToAnotherRollingStock(b, null);
        a.remove(net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        if (b.getPrevious() != null) {
            helper.fail("follower kept link to removed leader");
            return;
        }
        helper.succeed();
    }
}

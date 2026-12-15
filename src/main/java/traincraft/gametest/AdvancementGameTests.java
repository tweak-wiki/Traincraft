/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import traincraft.advancement.ObtainTrigger;
import traincraft.items.TCItems;

import java.util.UUID;

public class AdvancementGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void steelTriggers(GameTestHelper helper) {
        // Real player: NeoForge refuses advancement grants for FakePlayers.
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "tc-smith"), ClientInformation.createDefault());
        var advancement = helper.getLevel().getServer().getAdvancements()
                .get(ResourceLocation.fromNamespaceAndPath(NS, "steel"));
        if (advancement == null) {
            helper.fail("traincraft:steel advancement missing");
            return;
        }
        // Simulate login: listeners attach on reload, not on progress start.
        player.getAdvancements().reload(helper.getLevel().getServer().getAdvancements());
        ObtainTrigger.INSTANCE.trigger(player, new ItemStack(TCItems.STEEL_INGOT.get()));
        if (!player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            helper.fail("steel advancement did not trigger");
            return;
        }
        helper.succeed();
    }
}

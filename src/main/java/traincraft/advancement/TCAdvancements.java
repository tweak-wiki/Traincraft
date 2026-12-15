/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.advancement;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Fires {@link ObtainTrigger} for server-side players; no-op otherwise. */
public final class TCAdvancements {

    private TCAdvancements() {
    }

    public static void fire(Player player, ItemStack stack) {
        if (player instanceof ServerPlayer serverPlayer && !stack.isEmpty()) {
            ObtainTrigger.INSTANCE.trigger(serverPlayer, stack);
        }
    }
}

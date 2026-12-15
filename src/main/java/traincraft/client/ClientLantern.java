/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.client;

import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Client-only screen openers. Never touch from server-running code paths. */
@OnlyIn(Dist.CLIENT)
public class ClientLantern {

    public static void open(BlockPos pos, String hex) {
        net.minecraft.client.Minecraft.getInstance()
                .setScreen(new traincraft.gui.LanternScreen(pos, hex));
    }
}

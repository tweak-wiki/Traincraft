/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import traincraft.Traincraft;
import traincraft.api.AbstractRollingStock;

/** Speedometer while riding rolling stock. */
@EventBusSubscriber(modid = Traincraft.MOD_ID, value = Dist.CLIENT)
public class SpeedOverlay {

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || minecraft.screen != null) {
            return;
        }
        if (!(minecraft.player.getVehicle() instanceof AbstractRollingStock<?> stock)) {
            return;
        }
        double kmh = stock.getSpeedKmh();
        String text = traincraft.config.TCConfig.REAL_TRAIN_SPEED.get()
                ? String.format(java.util.Locale.ROOT, "%.0f km/h", kmh)
                : String.format(java.util.Locale.ROOT, "%.0f m/s", kmh / 3.6);
        event.getGuiGraphics().drawString(minecraft.font,
                Component.literal(text), 10, 10, 0xFFFFFF, true);
    }
}

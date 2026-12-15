/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import traincraft.Traincraft;
import traincraft.api.AbstractRollingStock;

/**
 * MTC cab overlay (upstream HUDMTC): speed limits, ATO state, stop
 * distances, destination, and the overspeed/MTC status icons.
 */
@EventBusSubscriber(modid = Traincraft.MOD_ID, value = Dist.CLIENT)
public class MtcOverlay {

    private static final int COLOR = 14737632;

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui
                || minecraft.screen != null) {
            return;
        }
        if (!(minecraft.player.getVehicle() instanceof AbstractRollingStock<?> stock)
                || !stock.isMtcCapable()) {
            return;
        }
        int status = stock.getMtcStatus();
        if (status != 1 && status != 2) {
            return;
        }
        var graphics = event.getGuiGraphics();
        int margin = 4;
        int y = margin + 12;
        String ato = stock.getAtoStatus() == 1 ? ", ATO on" : "";
        graphics.drawString(minecraft.font, Component.literal(
                "Speed Limit: " + stock.getSpeedLimit() + " km/h" + ato), margin, y, COLOR, false);
        y += 10;
        graphics.drawString(minecraft.font, Component.literal(
                "Next Speed Limit: " + stock.getNextSpeedLimit() + " km/h"), margin, y, COLOR, false);
        y += 10;
        if (stock.hasStopPoint()) {
            graphics.drawString(minecraft.font, Component.literal("Stop in "
                    + Math.round(distance(stock, stock.getStopX(), stock.getStopY(), stock.getStopZ()))
                    + " blocks."), margin, y, COLOR, false);
            y += 10;
        } else if (stock.hasStationStop()) {
            graphics.drawString(minecraft.font, Component.literal("Station stop in "
                    + Math.round(distance(stock, stock.getStationX(), stock.getStationY(),
                            stock.getStationZ())) + " blocks."), margin, y, COLOR, false);
            y += 10;
        }
        if (stock.hasSpeedChange()) {
            graphics.drawString(minecraft.font, Component.literal("Next speed limit in "
                    + Math.round(distance(stock, stock.getChangeX(), stock.getChangeY(),
                            stock.getChangeZ())) + " blocks."), margin, y, COLOR, false);
            y += 10;
        }
        if (!stock.getDestination().isEmpty()) {
            graphics.drawString(minecraft.font,
                    Component.literal("Destination: " + stock.getDestination()), margin, y, COLOR, false);
        }
        boolean speeding = stock.getSpeedLimit() < stock.getSpeedKmh();
        ResourceLocation icon;
        if (speeding && !stock.isOverspeedOverride()) {
            icon = texture("mtcspeeding.png");
        } else if (stock.isOverspeedOverride()) {
            icon = texture("mtcspeedingoverride.png");
        } else {
            icon = null;
        }
        if (icon != null) {
            graphics.blit(icon, 30, 45, 0, 0, 16, 16, 64, 64);
        }
        ResourceLocation mtc;
        if (stock.isMtcOverride()) {
            mtc = texture("mtcdisable.png");
        } else if (stock.getMtcType() == 2) {
            mtc = texture("mtcicon2.png");
        } else {
            mtc = texture("mtcicon.png");
        }
        boolean blink = status != 2 || (minecraft.player.tickCount / 21) % 2 == 0;
        if (blink) {
            graphics.blit(mtc, margin, y + 4, 0, 0, 16, 16, 64, 64);
        }
    }

    private static double distance(AbstractRollingStock<?> stock, double x, double y, double z) {
        double dx = x - stock.getX();
        double dy = y - stock.getY();
        double dz = z - stock.getZ();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private static ResourceLocation texture(String file) {
        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "textures/gui/" + file);
    }
}

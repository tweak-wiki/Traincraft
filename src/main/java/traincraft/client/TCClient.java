/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */
package traincraft.client;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import traincraft.api.AbstractRollingStock;
import traincraft.network.KeyPressPayload;

/** Driver keys. Bindings match 1.7.10 (H/R/F/O/T/L/M). */
@OnlyIn(Dist.CLIENT)
public class TCClient {

    public static final KeyMapping HORN =
            new KeyMapping("key.traincraft.horn", GLFW.GLFW_KEY_H, "key.categories.traincraft");
    public static final KeyMapping INVENTORY =
            new KeyMapping("key.traincraft.inventory", GLFW.GLFW_KEY_R, "key.categories.traincraft");
    public static final KeyMapping FURNACE =
            new KeyMapping("key.traincraft.furnace", GLFW.GLFW_KEY_F, "key.categories.traincraft");
    public static final KeyMapping ATO =
            new KeyMapping("key.traincraft.toggleATO", GLFW.GLFW_KEY_O, "key.categories.traincraft");
    public static final KeyMapping MTC_OVERRIDE =
            new KeyMapping("key.traincraft.mtcOverride", GLFW.GLFW_KEY_T, "key.categories.traincraft");
    public static final KeyMapping OVERSPEED_OVERRIDE = new KeyMapping(
            "key.traincraft.overspeedOverride", GLFW.GLFW_KEY_L, "key.categories.traincraft");
    public static final KeyMapping MTC_SCREEN =
            new KeyMapping("key.traincraft.showMTCScreen", GLFW.GLFW_KEY_M, "key.categories.traincraft");

    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(HORN);
        event.register(INVENTORY);
        event.register(FURNACE);
        event.register(ATO);
        event.register(MTC_OVERRIDE);
        event.register(OVERSPEED_OVERRIDE);
        event.register(MTC_SCREEN);
    }

    public static void clientTick(ClientTickEvent.Post event) {
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || !(player.getVehicle() instanceof AbstractRollingStock stock)) {
            return;
        }
        if (HORN.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(8));
        }
        if (INVENTORY.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(7));
        }
        if (FURNACE.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(9));
        }
        if (ATO.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(16));
        }
        if (MTC_OVERRIDE.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(17));
        }
        if (OVERSPEED_OVERRIDE.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(18));
        }
        if (MTC_SCREEN.consumeClick() && stock.isMtcCapable()
                && minecraft.screen == null) {
            minecraft.setScreen(new traincraft.gui.MtcInfoScreen(stock.getId()));
        }
    }
}

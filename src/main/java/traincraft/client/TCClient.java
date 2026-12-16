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

/** Driver keys. Bindings match 1.7.10 (H/R/F/O/T/L/M/Y/X/C). */
@OnlyIn(Dist.CLIENT)
public class TCClient {

    public static final KeyMapping HORN =
            new KeyMapping("key.traincraft.horn", GLFW.GLFW_KEY_H, "key.categories.traincraft");
    public static final KeyMapping INVENTORY =
            new KeyMapping("key.traincraft.inventory", GLFW.GLFW_KEY_R, "key.categories.traincraft");
    public static final KeyMapping FURNACE =
            new KeyMapping("key.traincraft.furnace", GLFW.GLFW_KEY_UNKNOWN, "key.categories.traincraft");
    public static final KeyMapping ATO =
            new KeyMapping("key.traincraft.toggleATO", GLFW.GLFW_KEY_O, "key.categories.traincraft");
    public static final KeyMapping MTC_OVERRIDE =
            new KeyMapping("key.traincraft.mtcOverride", GLFW.GLFW_KEY_UNKNOWN, "key.categories.traincraft");
    public static final KeyMapping OVERSPEED_OVERRIDE = new KeyMapping(
            "key.traincraft.overspeedOverride", GLFW.GLFW_KEY_L, "key.categories.traincraft");
    public static final KeyMapping MTC_SCREEN =
            new KeyMapping("key.traincraft.showMTCScreen", GLFW.GLFW_KEY_M, "key.categories.traincraft");
    public static final KeyMapping UP =
            new KeyMapping("key.traincraft.up", GLFW.GLFW_KEY_Y, "key.categories.traincraft");
    public static final KeyMapping DOWN =
            new KeyMapping("key.traincraft.down", GLFW.GLFW_KEY_X, "key.categories.traincraft");
    public static final KeyMapping IDLE =
            new KeyMapping("key.traincraft.idle", GLFW.GLFW_KEY_C, "key.categories.traincraft");

    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(HORN);
        event.register(INVENTORY);
        event.register(FURNACE);
        event.register(ATO);
        event.register(MTC_OVERRIDE);
        event.register(OVERSPEED_OVERRIDE);
        event.register(MTC_SCREEN);
        event.register(UP);
        event.register(DOWN);
        event.register(IDLE);
    }

    public static void clientTick(ClientTickEvent.Post event) {
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null) {
            return;
        }
        var vehicle = player.getVehicle();
        boolean stock = vehicle instanceof AbstractRollingStock;
        boolean flyer = vehicle instanceof traincraft.entity.zeppelin.AbstractZeppelin
                || vehicle instanceof traincraft.entity.digger.EntityRotativeDigger;
        if (!stock && !flyer) {
            drain();
            return;
        }
        if (minecraft.screen != null) {
            drain();
            return;
        }
        if (HORN.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(KeyPressPayload.KEY_HORN));
        }
        if (INVENTORY.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(KeyPressPayload.KEY_INVENTORY));
        }
        if (FURNACE.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(KeyPressPayload.KEY_WORK_GUI));
        }
        if (ATO.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(KeyPressPayload.KEY_ATO));
        }
        if (MTC_OVERRIDE.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(KeyPressPayload.KEY_MTC_OVERRIDE));
        }
        if (OVERSPEED_OVERRIDE.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(KeyPressPayload.KEY_OVERSPEED_OVERRIDE));
        }
        if (UP.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(0));
        }
        if (DOWN.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(2));
        }
        if (IDLE.consumeClick()) {
            PacketDistributor.sendToServer(new KeyPressPayload(6));
        }
        if (MTC_SCREEN.consumeClick() && vehicle instanceof AbstractRollingStock ridden
                && ridden.isMtcCapable() && minecraft.screen == null) {
            minecraft.setScreen(new traincraft.gui.MtcInfoScreen(ridden.getId()));
        }
    }

    private static void drain() {
        while (HORN.consumeClick()) { }
        while (INVENTORY.consumeClick()) { }
        while (FURNACE.consumeClick()) { }
        while (ATO.consumeClick()) { }
        while (MTC_OVERRIDE.consumeClick()) { }
        while (OVERSPEED_OVERRIDE.consumeClick()) { }
        while (MTC_SCREEN.consumeClick()) { }
        while (UP.consumeClick()) { }
        while (DOWN.consumeClick()) { }
        while (IDLE.consumeClick()) { }
    }
}

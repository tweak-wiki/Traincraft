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

/** Driver keys. Bindings match 1.7.10 (H/R/F); MTC keys arrive with MTC. */
@OnlyIn(Dist.CLIENT)
public class TCClient {

    public static final KeyMapping HORN =
            new KeyMapping("key.traincraft.horn", GLFW.GLFW_KEY_H, "key.categories.traincraft");
    public static final KeyMapping INVENTORY =
            new KeyMapping("key.traincraft.inventory", GLFW.GLFW_KEY_R, "key.categories.traincraft");
    public static final KeyMapping FURNACE =
            new KeyMapping("key.traincraft.furnace", GLFW.GLFW_KEY_F, "key.categories.traincraft");

    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(HORN);
        event.register(INVENTORY);
        event.register(FURNACE);
    }

    public static void clientTick(ClientTickEvent.Post event) {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player == null || !(player.getVehicle() instanceof AbstractRollingStock)) {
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
    }
}

/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.network;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import traincraft.tile.TileLantern;

/** Custom packet registration + server-side applicators (also used by tests). */
public class TCPackets {

    public static void register(IEventBus bus) {
        bus.addListener(TCPackets::registerPayloads);
    }
    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(LanternColorPayload.TYPE, LanternColorPayload.STREAM_CODEC,
                (payload, context) -> setLanternColor(context, payload.pos(), payload.color()));
        registrar.playToServer(KeyPressPayload.TYPE, KeyPressPayload.STREAM_CODEC,
                TCPackets::handleKeyPress);
        registrar.playToServer(JukeboxUrlPayload.TYPE, JukeboxUrlPayload.STREAM_CODEC,
                TCPackets::handleJukeboxUrl);
    }

    private static void handleJukeboxUrl(JukeboxUrlPayload payload, IPayloadContext context) {
        if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
            setJukeboxUrl(player.serverLevel(), payload.entityId(), payload.url(), player);
        }
    }

    /** Validate range + cart, then apply. Returns false when rejected. */
    public static boolean setJukeboxUrl(net.minecraft.server.level.ServerLevel level, int entityId,
                                        String url, net.minecraft.server.level.ServerPlayer player) {
        if (url == null || url.length() > 1000) {
            return false;
        }
        if (level.getEntity(entityId) instanceof traincraft.entity.stock.JukeBoxBase jukebox
                && player.distanceToSqr(jukebox) <= 64.0) {
            jukebox.setStreamURL(url.trim());
            return true;
        }
        return false;
    }

    private static void handleKeyPress(KeyPressPayload payload, IPayloadContext context) {
        if (context.player() instanceof net.minecraft.server.level.ServerPlayer player
                && player.getVehicle() instanceof traincraft.api.AbstractRollingStock<?> stock) {
            pressKey(stock, payload.key(), player);
        }
    }

    /** Testable core: route a key code to the ridden stock. */
    public static void pressKey(traincraft.api.AbstractRollingStock<?> stock, int key,
                                net.minecraft.server.level.ServerPlayer player) {
        stock.pressKey(key, player);
    }

    /** Validate range + tile, then apply. Returns false when rejected. */
    public static boolean setLanternColor(IPayloadContext context, BlockPos pos, int color) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return false;
        }
        if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0) {
            return false;
        }
        return setLanternColor(player.serverLevel(), pos, color);
    }

    /** Testable core: apply a validated color write. */
    public static boolean setLanternColor(ServerLevel level, BlockPos pos, int color) {
        if (level.getBlockEntity(pos) instanceof TileLantern lantern) {
            lantern.setColor(color & 0xFFFFFF);
            return true;
        }
        return false;
    }
}

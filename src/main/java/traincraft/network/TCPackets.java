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

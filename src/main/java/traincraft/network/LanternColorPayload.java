/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import traincraft.Traincraft;

/** Client-to-server lantern color write (replaces 1.7.10's PacketLantern). */
public record LanternColorPayload(BlockPos pos, int color) implements CustomPacketPayload {

    public static final Type<LanternColorPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "lantern_color"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LanternColorPayload> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, LanternColorPayload::pos,
                    ByteBufCodecs.INT, LanternColorPayload::color, LanternColorPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import traincraft.Traincraft;

/** Client-to-server MTC info write: destination, level, train id. */
public record MtcInfoPayload(int entityId, String destination, String level, String trainId)
        implements CustomPacketPayload {

    public static final Type<MtcInfoPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "mtc_info"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MtcInfoPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, MtcInfoPayload::entityId,
                    ByteBufCodecs.stringUtf8(64), MtcInfoPayload::destination,
                    ByteBufCodecs.stringUtf8(8), MtcInfoPayload::level,
                    ByteBufCodecs.stringUtf8(64), MtcInfoPayload::trainId, MtcInfoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

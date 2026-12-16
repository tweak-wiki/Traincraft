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

/** Client-to-server jukebox stream URL write (replaces 1.7.10's PacketJukeBox). */
public record JukeboxUrlPayload(int entityId, String url) implements CustomPacketPayload {

    public static final Type<JukeboxUrlPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "jukebox_url"));

    public static final StreamCodec<RegistryFriendlyByteBuf, JukeboxUrlPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, JukeboxUrlPayload::entityId,
                    ByteBufCodecs.stringUtf8(1000), JukeboxUrlPayload::url, JukeboxUrlPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

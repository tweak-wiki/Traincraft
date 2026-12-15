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

/**
 * Client-to-server key press while riding stock. Codes are verbatim 1.7.10:
 * 7 = inventory GUI (R), 8 = horn (H), 9 = work GUI (F).
 */
public record KeyPressPayload(int key) implements CustomPacketPayload {

    public static final Type<KeyPressPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "key_press"));

    public static final StreamCodec<RegistryFriendlyByteBuf, KeyPressPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, KeyPressPayload::key, KeyPressPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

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
 * 7 = inventory GUI (R), 8 = horn (H), 9 = work GUI (F), 16 = ATO toggle (O),
 * 17 = MTC override (T), 18 = overspeed override (L).
 */
public record KeyPressPayload(int key) implements CustomPacketPayload {
    public static final int KEY_INVENTORY = 7;
    public static final int KEY_HORN = 8;
    public static final int KEY_WORK_GUI = 9;
    public static final int KEY_ATO = 16;
    public static final int KEY_MTC_OVERRIDE = 17;
    public static final int KEY_OVERSPEED_OVERRIDE = 18;

    public static final Type<KeyPressPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "key_press"));

    public static final StreamCodec<RegistryFriendlyByteBuf, KeyPressPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, KeyPressPayload::key, KeyPressPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

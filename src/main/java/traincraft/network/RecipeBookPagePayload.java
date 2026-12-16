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

/** Client-to-server recipe book page write (server stack is authoritative). */
public record RecipeBookPagePayload(int page) implements CustomPacketPayload {

    public static final Type<RecipeBookPagePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "recipe_book_page"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeBookPagePayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, RecipeBookPagePayload::page,
                    RecipeBookPagePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

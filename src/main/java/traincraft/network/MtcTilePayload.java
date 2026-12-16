/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.network;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import traincraft.Traincraft;

/** Client-to-server MTC tile config write (one payload for all six tiles). */
public record MtcTilePayload(BlockPos pos, CompoundTag tag) implements CustomPacketPayload {
    public MtcTilePayload {
        tag = tag == null ? new CompoundTag() : tag;
    }

    public static final Type<MtcTilePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "mtc_tile"));

    /** GUI tags are a few short scalars; cap decode well below packet limits. */
    private static final StreamCodec<RegistryFriendlyByteBuf, CompoundTag> TAG_CODEC = StreamCodec.of(
            (buf, tag) -> buf.writeNbt(tag),
            buf -> buf.readNbt(net.minecraft.nbt.NbtAccounter.create(65_536L))
                    instanceof CompoundTag read ? read : new CompoundTag());

    public static final StreamCodec<RegistryFriendlyByteBuf, MtcTilePayload> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, MtcTilePayload::pos,
                    TAG_CODEC, MtcTilePayload::tag, MtcTilePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;
import traincraft.Traincraft;

import java.util.function.Supplier;

/**
 * Typed data components for Traincraft item state. These replace the untyped
 * {@code CUSTOM_DATA} grab-bag, which collides with other mods and datapacks.
 * Each reader falls back to the legacy {@code CUSTOM_DATA} keys for items
 * already in players' inventories; writers only write the typed form.
 */
public class TCDataComponents {

    public static final DeferredRegister<DataComponentType<?>> TYPES =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Traincraft.MOD_ID);

    /** Canister contents. Immutable by design: NeoForge's FluidStack is mutable and cannot be a component. */
    public static final Supplier<DataComponentType<StoredFluid>> STORED_FLUID = TYPES.register("stored_fluid",
        () -> DataComponentType.<StoredFluid>builder()
            .persistent(StoredFluid.CODEC)
            .networkSynchronized(StoredFluid.STREAM_CODEC)
            .build());

    /** Dyeable armor color (RGB int). */
    public static final Supplier<DataComponentType<Integer>> DYE_COLOR = TYPES.register("dye_color",
        () -> DataComponentType.<Integer>builder()
            .persistent(Codec.intRange(0, 0xFFFFFF))
            .networkSynchronized(ByteBufCodecs.INT)
            .build());

    /** Connector's saved rolling-stock entity id. */
    public static final Supplier<DataComponentType<Integer>> CONNECTOR_ENTITY = TYPES.register("connector_entity",
        () -> DataComponentType.<Integer>builder()
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.INT)
            .build());

    /** Connector's saved rolling-stock UUID (stable across sessions; legacy int id kept as fallback). */
    public static final Supplier<DataComponentType<java.util.UUID>> CONNECTOR_ENTITY_UUID = TYPES.register("connector_entity_uuid",
        () -> DataComponentType.<java.util.UUID>builder()
            .persistent(net.minecraft.core.UUIDUtil.CODEC)
            .networkSynchronized(StreamCodec.of(
                (buf, uuid) -> buf.writeUUID(uuid),
                buf -> buf.readUUID()))
            .build());

    /** Recipe book's last-viewed page. */
    public static final Supplier<DataComponentType<Integer>> BOOK_PAGE = TYPES.register("book_page",
        () -> DataComponentType.<Integer>builder()
            .persistent(Codec.intRange(0, Integer.MAX_VALUE))
            .networkSynchronized(ByteBufCodecs.INT)
            .build());

    /** Track layer's first-click anchor. */
    public static final Supplier<DataComponentType<TrackCursor>> TRACK_CURSOR = TYPES.register("track_cursor",
        () -> DataComponentType.<TrackCursor>builder()
            .persistent(TrackCursor.CODEC)
            .networkSynchronized(TrackCursor.STREAM_CODEC)
            .build());

    public record StoredFluid(ResourceLocation fluidId, int amount) {
        /** Upper bound shared with ItemCanister.CAPACITY. */
        public static final int MAX_AMOUNT = 16_000;

        public StoredFluid {
            java.util.Objects.requireNonNull(fluidId, "fluidId");
            if (amount < 1 || amount > MAX_AMOUNT) {
                throw new IllegalArgumentException("amount out of range: " + amount);
            }
        }

        public static final Codec<StoredFluid> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("fluid").forGetter(StoredFluid::fluidId),
            Codec.intRange(1, MAX_AMOUNT).fieldOf("amount").forGetter(StoredFluid::amount)
        ).apply(i, StoredFluid::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, StoredFluid> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, StoredFluid::fluidId,
            ByteBufCodecs.VAR_INT, StoredFluid::amount,
            StoredFluid::new);

        public static StoredFluid of(FluidStack stack) {
            ResourceLocation id = java.util.Objects.requireNonNull(
                BuiltInRegistries.FLUID.getKey(stack.getFluid()), "unregistered fluid");
            return new StoredFluid(id, stack.getAmount());
        }

        /** Resolves to a stack, or null when the fluid id is unknown (stale content). */
        @Nullable
        public FluidStack toStack() {
            if (amount <= 0) return null;
            // FLUID is a DefaultedRegistry: get() returns Fluids.EMPTY for unknown ids, never null.
            return BuiltInRegistries.FLUID.getOptional(fluidId)
                .filter(fluid -> fluid != net.minecraft.world.level.material.Fluids.EMPTY)
                .map(fluid -> new FluidStack(fluid, amount))
                .orElse(null);
        }
    }

    public record TrackCursor(BlockPos pos, Direction dir) {
        public TrackCursor {
            java.util.Objects.requireNonNull(pos, "pos");
            java.util.Objects.requireNonNull(dir, "dir");
        }

        public static final Codec<TrackCursor> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockPos.CODEC.fieldOf("pos").forGetter(TrackCursor::pos),
            Direction.CODEC.fieldOf("dir").forGetter(TrackCursor::dir)
        ).apply(i, TrackCursor::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, TrackCursor> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TrackCursor::pos,
            Direction.STREAM_CODEC, TrackCursor::dir,
            TrackCursor::new);
    }
}

/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.assemblytable;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class BlockAssemblyTable extends BaseEntityBlock {

    private final int tier;

    public BlockAssemblyTable(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }

    public int getTier() {
        return this.tier;
    }

     public static final MapCodec<BlockAssemblyTable> CODEC_I = MapCodec.unit(() -> new BlockAssemblyTable(Properties.of(), 1));
     public static final MapCodec<BlockAssemblyTable> CODEC_II = MapCodec.unit(() -> new BlockAssemblyTable(Properties.of(), 2));
     public static final MapCodec<BlockAssemblyTable> CODEC_III = MapCodec.unit(() -> new BlockAssemblyTable(Properties.of(), 3));

     @Override
     protected MapCodec<? extends BaseEntityBlock> codec() {
         return switch (this.tier) {
             case 2 -> CODEC_II;
             case 3 -> CODEC_III;
             default -> CODEC_I;
         };
     }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileAssemblyTable(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

        @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof TileAssemblyTable tile) {
                player.openMenu(tile);
            }
        }
        return InteractionResult.SUCCESS;
    }

    // No ticker: the assembly table is event-driven (crafts on click), ticking would be pure overhead.
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return null;
    }
}

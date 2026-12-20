/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.trainworkbench;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class BlockTrainWorkbench extends BaseEntityBlock {

     public BlockTrainWorkbench(Properties properties) {
         super(properties);
     }

     public static final MapCodec<BlockTrainWorkbench> CODEC = simpleCodec(BlockTrainWorkbench::new);

     @Override
     protected MapCodec<? extends BaseEntityBlock> codec() {
         return CODEC;
     }

     @Nullable
     @Override
     public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
         return new TileTrainWorkbench(pos, state);
     }

     @Override
     protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
         if (!level.isClientSide && !movedByPiston && !state.is(newState.getBlock())
                 && level.getBlockEntity(pos) instanceof TileTrainWorkbench tile) {
             var handler = tile.getItemHandler();
             for (int i = 0; i < TileTrainWorkbench.GRID_SIZE; i++) {
                 var stack = handler.getStackInSlot(i);
                 if (!stack.isEmpty()) {
                     net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
                 }
             }
         }
         super.onRemove(state, level, pos, newState, movedByPiston);
     }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            if (traincraft.config.TCConfig.DISABLE_TRAIN_WORKBENCH.get()) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("The train workbench is disabled in the config."), true);
                return InteractionResult.SUCCESS;
            }
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof TileTrainWorkbench tile) {
                player.openMenu(tile);
            }
        }
        return InteractionResult.SUCCESS;
    }
}

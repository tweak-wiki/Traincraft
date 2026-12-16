/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.lantern;

 import com.mojang.serialization.MapCodec;
 import net.minecraft.core.BlockPos;
 import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import traincraft.tile.TileLantern;

/**
 * Colored signal lamp. Wrench-click opens the color editor; sneak-click does
 * nothing. Emits no light, as upstream.
 */
public class BlockLantern extends Block implements EntityBlock {

    protected static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 14, 13);

    public BlockLantern(Properties properties) {
        super(properties);
    }

    public static final MapCodec<BlockLantern> CODEC = simpleCodec(BlockLantern::new);

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileLantern(pos, state);
    }

     @Override
     protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                                            BlockPos pos, CollisionContext context) {
         return SHAPE;
     }

     @Override
     protected VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                                            BlockPos pos, CollisionContext context) {
         return SHAPE;
     }

    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state,
            Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand,
            BlockHitResult hitResult) {
        if (player.isShiftKeyDown()) {
            return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(stack.getItem() instanceof traincraft.items.ItemWrench)
                || !(level.getBlockEntity(pos) instanceof TileLantern lantern)) {
            return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            traincraft.client.ClientLantern.open(pos, lantern.getColorHex());
        }
        return net.minecraft.world.ItemInteractionResult.SUCCESS;
    }
}

/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;

public class ItemWrench extends Item {

    public ItemWrench() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().isClientSide) {
            return InteractionResult.PASS;
        }
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var state = level.getBlockState(pos);
        // RotatedPillarBlock.AXIS is the same property instance, so one branch covers pillars.
        if (state.hasProperty(BlockStateProperties.AXIS)) {
            var rotated = switch (state.getValue(BlockStateProperties.AXIS)) {
                case X -> net.minecraft.core.Direction.Axis.Y;
                case Y -> net.minecraft.core.Direction.Axis.Z;
                case Z -> net.minecraft.core.Direction.Axis.X;
            };
            level.setBlock(pos, state.setValue(BlockStateProperties.AXIS, rotated), 3);
            return InteractionResult.SUCCESS;
        }
        if (state.hasProperty(BlockStateProperties.FACING)) {
            var rotated = state.getValue(BlockStateProperties.FACING).getClockWise();
            level.setBlock(pos, state.setValue(BlockStateProperties.FACING, rotated), 3);
            return InteractionResult.SUCCESS;
        }
        // Beds are two-cell (head/foot share one facing); rotating one half strands the other.
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                && !(state.getBlock() instanceof net.minecraft.world.level.block.BedBlock)) {
            var facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            var rotated = switch (facing) {
                case NORTH -> net.minecraft.core.Direction.EAST;
                case EAST -> net.minecraft.core.Direction.SOUTH;
                case SOUTH -> net.minecraft.core.Direction.WEST;
                case WEST -> net.minecraft.core.Direction.NORTH;
                default -> facing;
            };
            level.setBlock(pos, state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotated), 3);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7Use to rotate certain blocks."));
    }
}

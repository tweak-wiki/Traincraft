/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import traincraft.blocks.rail.TcRailPlacer;
import traincraft.blocks.rail.TrackType;

import java.util.List;

/** Places a tcRail footprint; generic turn/switch items resolve by yaw. */
public class ItemTCRail extends Item {

    private final TrackType type;

    public ItemTCRail(TrackType type) {
        super(new Item.Properties());
        this.type = type;
    }

    public TrackType trackType() {
        return this.type;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines,
                                TooltipFlag flag) {
        super.appendHoverText(stack, ctx, lines, flag);
        lines.add(Component.literal(sizeHint(this.type)));
    }

    private static String sizeHint(TrackType type) {
        return switch (type) {
            case MEDIUM_TURN -> "3x3";
            case MEDIUM_SWITCH -> "4x4";
            case LARGE_SWITCH -> "6x6";
            case MEDIUM_PARALLEL_SWITCH -> "4x11";
            case LARGE_TURN -> "5x5";
            case VERY_LARGE_TURN -> "10x10";
            case LONG_STRAIGHT -> "1x6";
            case MEDIUM_STRAIGHT -> "1x3";
            case SMALL_STRAIGHT, SMALL_ROAD_CROSSING, SMALL_ROAD_CROSSING_1,
                 SMALL_ROAD_CROSSING_2 -> "1x1";
            case TWO_WAYS_CROSSING -> "3x3";
            case SLOPE_WOOD, SLOPE_GRAVEL, SLOPE_BALLAST -> "1x6";
            case LARGE_SLOPE_WOOD, LARGE_SLOPE_GRAVEL, LARGE_SLOPE_BALLAST -> "1x12";
            case VERY_LARGE_SLOPE_WOOD, VERY_LARGE_SLOPE_GRAVEL, VERY_LARGE_SLOPE_BALLAST -> "1x18";
            default -> "";
        };
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        Player player = ctx.getPlayer();
        float yaw = player == null ? 0 : player.getYRot();
        // Upstream facing from raw yaw: 0 south, 1 west, 2 north, 3 east.
        int facing = Mth.floor(yaw * 4.0F / 360.0F + 0.5F) & 3;
        TrackType resolved = resolve(this.type, facing, Mth.wrapDegrees(yaw));
        BlockPos clicked = ctx.getClickedPos();
        BlockPos ground = level.getBlockState(clicked).canBeReplaced()
                ? clicked.below() : clicked;
        boolean placed = TcRailPlacer.place(player, level, ground, resolved, facing,
                ctx.getItemInHand());
        if (!placed) {
            return InteractionResult.FAIL;
        }
        if (player == null || !player.isCreative()) {
            ctx.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    static TrackType resolve(TrackType type, int facing, float yaw) {
        String hand = orientation(facing, yaw);
        return switch (type) {
            case MEDIUM_TURN -> hand.equals("left")
                    ? TrackType.MEDIUM_LEFT_TURN : TrackType.MEDIUM_RIGHT_TURN;
            case LARGE_TURN -> hand.equals("left")
                    ? TrackType.LARGE_LEFT_TURN : TrackType.LARGE_RIGHT_TURN;
            case VERY_LARGE_TURN -> hand.equals("left")
                    ? TrackType.VERY_LARGE_LEFT_TURN : TrackType.VERY_LARGE_RIGHT_TURN;
            case MEDIUM_SWITCH -> hand.equals("left")
                    ? TrackType.MEDIUM_LEFT_SWITCH : TrackType.MEDIUM_RIGHT_SWITCH;
            case LARGE_SWITCH -> hand.equals("left")
                    ? TrackType.LARGE_LEFT_SWITCH : TrackType.LARGE_RIGHT_SWITCH;
            case MEDIUM_PARALLEL_SWITCH -> hand.equals("left")
                    ? TrackType.MEDIUM_LEFT_PARALLEL_SWITCH
                    : TrackType.MEDIUM_RIGHT_PARALLEL_SWITCH;
            default -> type;
        };
    }

    static String orientation(int facing, float yaw) {
        if (facing == 2 && yaw >= -180 && yaw <= -135) {
            return "right";
        }
        if (facing == 2 && yaw <= 180 && yaw >= 135) {
            return "left";
        }
        if (facing == 3 && yaw > -135 && yaw <= -90) {
            return "left";
        }
        if (facing == 3 && yaw > -90 && yaw <= -45) {
            return "right";
        }
        if (facing == 0 && yaw > -45 && yaw <= 0) {
            return "left";
        }
        if (facing == 0 && yaw > 0 && yaw <= 45) {
            return "right";
        }
        if (facing == 1 && yaw > 45 && yaw <= 90) {
            return "left";
        }
        if (facing == 1 && yaw > 90 && yaw <= 135) {
            return "right";
        }
        return "";
    }
}

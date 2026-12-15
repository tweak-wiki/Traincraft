/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Airship item: type 0 spawns the two-balloon ship, type 1 the one-balloon
 * ship. Honors ENABLE_ZEPPELIN with a chat message, as upstream.
 */
public class ItemZeppelin extends Item {

    private final int type;

    public ItemZeppelin(int type) {
        super(new Properties().stacksTo(5));
        this.type = type;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        if (!traincraft.config.TCConfig.ENABLE_ZEPPELIN.get()) {
            player.displayClientMessage(Component.literal("Zeppelins are disabled."), true);
            return InteractionResultHolder.fail(stack);
        }
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        var pos = hit.getBlockPos();
        var entity = (this.type == 0
                ? traincraft.entity.TCEntities.ZEPPELIN_TWO_BALLOONS.get()
                : traincraft.entity.TCEntities.ZEPPELIN_ONE_BALLOON.get()).create(level);
        if (entity == null) {
            return InteractionResultHolder.fail(stack);
        }
        entity.moveTo(pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, player.getYRot(), 0);
        level.addFreshEntity(entity);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, false);
    }
}

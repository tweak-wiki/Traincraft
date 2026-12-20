/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import traincraft.api.AbstractRollingStock;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.List;
import java.util.function.Supplier;

public class RollingStockSpawnEggItem extends Item {

    private final Supplier<? extends EntityType<?>> typeSupplier;

    public RollingStockSpawnEggItem(Supplier<? extends EntityType<?>> typeSupplier, Item.Properties properties) {
        super(properties);
        this.typeSupplier = typeSupplier;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        ItemStack itemstack = context.getItemInHand();
        BlockPos blockpos = context.getClickedPos();
        net.minecraft.world.entity.player.Player player = context.getPlayer();
        EntityType<?> entitytype = this.typeSupplier.get();
        if (!isFamilyEnabled(entitytype)) {
            if (player != null) {
                player.displayClientMessage(
                        Component.literal("That locomotive family is disabled in the Traincraft config."),
                        true);
            }
            return InteractionResult.PASS;
        }

        Entity entity = entitytype.create(level);

        if (entity == null) {
            return InteractionResult.PASS;
        }

        BlockPos spawnPos = blockpos.relative(context.getClickedFace());
        float yaw = player != null ? player.getYRot() : 0.0F;
        entity.moveTo(spawnPos.getX() + 0.5, spawnPos.getY() + 0.5, spawnPos.getZ() + 0.5, yaw, 0.0F);
        level.addFreshEntity(entity);
        if (entity instanceof AbstractRollingStock<?> stock && player != null) {
            stock.setOwner(player.getUUID());
        }
        level.gameEvent(player, GameEvent.ENTITY_PLACE, spawnPos);
        if (player == null || !player.getAbilities().instabuild) {
            itemstack.shrink(1);
        }

        if (player != null) {
            player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
        }
        return InteractionResult.CONSUME;
    }

    /** Dead upstream; the egg (the only player spawn path besides /summon) honors it. */
    public static boolean isFamilyEnabled(EntityType<?> type) {
        String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
        if (id.startsWith("locomotive_steam_")) {
            return traincraft.config.TCConfig.ENABLE_STEAM_TRAINS.get();
        }
        if (id.startsWith("locomotive_diesel_")) {
            return traincraft.config.TCConfig.ENABLE_DIESEL_TRAINS.get();
        }
        if (id.startsWith("locomotive_electric_")) {
            return traincraft.config.TCConfig.ENABLE_ELECTRIC_TRAINS.get();
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.traincraft.rolling_stock_spawn_egg").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}

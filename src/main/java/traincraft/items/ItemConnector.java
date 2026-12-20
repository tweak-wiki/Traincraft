/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import traincraft.api.AbstractRollingStock;

import java.util.List;

public class ItemConnector extends Item {

    private static final String ROLLING_STOCK_ID_KEY = "rolling_stock_id";

    public ItemConnector() {
        super(new Properties().stacksTo(1).durability(200));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && hasRollingStockOnStack(stack)) {
            removeRollingStockFromStack(stack);
            player.sendSystemMessage(Component.literal("Connector cleared."));
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return hasRollingStockOnStack(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7Right-click on a rolling stock"));
        tooltip.add(Component.literal("§7 to enter attaching mode."));
        tooltip.add(Component.literal("§7Sneak+Right-click to clear."));
        if (hasRollingStockOnStack(stack)) {
            tooltip.add(Component.literal("§aLinked to a rolling stock"));
        }
    }

    private static Integer readLink(ItemStack stack) {
        Integer typed = stack.get(traincraft.data.TCDataComponents.CONNECTOR_ENTITY.get());
        if (typed != null) return typed;
        // Legacy fallback: pre-typed CUSTOM_DATA entity id.
        CustomData customData = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag tag = customData.copyTag();
            if (tag.contains(ROLLING_STOCK_ID_KEY, 3)) {
                return tag.getInt(ROLLING_STOCK_ID_KEY);
            }
        }
        return null;
    }

    private static void stripLegacy(ItemStack stack) {
        stack.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> {
            CompoundTag tag = data.copyTag();
            tag.remove(ROLLING_STOCK_ID_KEY);
            return CustomData.of(tag);
        });
    }

    public static boolean hasRollingStockOnStack(ItemStack stack) {
        return stack.get(traincraft.data.TCDataComponents.CONNECTOR_ENTITY_UUID.get()) != null
                || readLink(stack) != null;
    }

    public static void putRollingStockOnStack(ItemStack stack, AbstractRollingStock<?> rollingStock) {
        stack.set(traincraft.data.TCDataComponents.CONNECTOR_ENTITY_UUID.get(), rollingStock.getUUID());
        stack.remove(traincraft.data.TCDataComponents.CONNECTOR_ENTITY.get());
        stripLegacy(stack);
    }

    public static void removeRollingStockFromStack(ItemStack stack) {
        stack.remove(traincraft.data.TCDataComponents.CONNECTOR_ENTITY_UUID.get());
        stack.remove(traincraft.data.TCDataComponents.CONNECTOR_ENTITY.get());
        stripLegacy(stack);
    }

    public static AbstractRollingStock<?> getRollingStockFromStack(ItemStack stack, Level level) {
        java.util.UUID uuid = stack.get(traincraft.data.TCDataComponents.CONNECTOR_ENTITY_UUID.get());
        if (uuid != null) {
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                Entity entity = serverLevel.getEntity(uuid);
                if (entity instanceof AbstractRollingStock<?> rollingStock) {
                    return rollingStock;
                }
            }
            return null;
        }
        Integer entityId = readLink(stack);
        if (entityId != null) {
            Entity entity = level.getEntity(entityId);
            if (entity instanceof AbstractRollingStock<?> rollingStock) {
                return rollingStock;
            }
        }
        return null;
    }

    public static void handleEntityClick(AbstractRollingStock<?> rollingStock, Player player, InteractionHand hand, ItemStack connectorStack) {
        // UUID resolution is server-side only; the client copy syncs from the server result.
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel)) return;
        if (hasRollingStockOnStack(connectorStack)) {
            AbstractRollingStock<?> other = getRollingStockFromStack(connectorStack, player.level());
            if (other != null && other != rollingStock) {
                if (other.distanceToSqr(rollingStock) > 36.0) {
                    player.sendSystemMessage(Component.literal("Those rolling stocks are too far apart to connect."));
                } else if (other.passesRestriction(player) && rollingStock.passesRestriction(player) &&
                        other.canLinkToAnotherRollingStock(rollingStock, player)) {
                    // Single call: implementations set both directions
                    // (other.next + rollingStock.previous), so a second call
                    // would create a 2-cycle instead of one chain link.
                    other.linkToAnotherRollingStock(rollingStock, player);
                    if (other.getNext() == rollingStock && rollingStock.getPrevious() == other) {
                        removeRollingStockFromStack(connectorStack);
                        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                            && player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                            connectorStack.hurtAndBreak(1, serverLevel, serverPlayer, item -> {});
                        }
                        player.sendSystemMessage(Component.literal("Connection established."));
                    } else {
                        player.sendSystemMessage(Component.literal("These rolling stocks can't be connected."));
                    }
                } else {
                    player.sendSystemMessage(Component.literal("These rolling stocks can't be connected."));
                }
            } else {
                removeRollingStockFromStack(connectorStack);
                player.sendSystemMessage(Component.literal("The saved rolling stock was invalid."));
            }
        } else if (!rollingStock.passesRestriction(player)) {
            player.sendSystemMessage(Component.literal("That rolling stock is restricted to its owner."));
        } else {
            putRollingStockOnStack(connectorStack, rollingStock);
            player.sendSystemMessage(Component.literal("Rolling stock saved. Click another to link."));
        }
    }
}

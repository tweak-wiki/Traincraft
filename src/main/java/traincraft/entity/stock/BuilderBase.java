/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.stock;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;
import traincraft.api.AbstractRollingStock;

/**
 * Track-layer cart storage: 8 slots (fuel/rail/tunnel/ballast/roof). The
 * auto-laying behavior arrives separately; slot type restrictions with it.
 */
public abstract class BuilderBase<A extends BuilderBase<A>> extends AbstractRollingStock<A> {

    private final ItemStackHandler inventory = new ItemStackHandler(8);

    protected BuilderBase(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide && reason == RemovalReason.KILLED) {
            for (int i = 0; i < inventory.getSlots(); i++) {
                var stack = inventory.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    this.spawnAtLocation(stack);
                }
            }
        }
        super.remove(reason);
    }

    @Override
    public net.neoforged.neoforge.items.IItemHandler getInventory(
            @org.jetbrains.annotations.Nullable net.minecraft.core.Direction side) {
        return inventory;
    }

    @Override
    protected void openVehicleMenu(net.minecraft.server.level.ServerPlayer player) {
        if (!passesRestriction(player)) {
            return;
        }
        openStockMenu(player, traincraft.network.TCMenus.BUILDER_MENU.get(),
                traincraft.gui.ContainerBuilderMenu::new, getDisplayName());
    }

    @Override
    public net.minecraft.world.InteractionResult interact(
            net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {
        if (player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()
                && passesRestriction(player)
                && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            openVehicleMenu(serverPlayer);
            return net.minecraft.world.InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.interact(player, hand);
    }
}

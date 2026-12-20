/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.stock;

import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.Nullable;
import traincraft.api.AbstractRollingStock;

/**
 * Rolling stock with a rows-driven cargo inventory (freight wagons).
 * Row count comes from the 1.7.10 {@code getInventoryRows()}.
 */
public abstract class CatalogueContainerCart<A extends CatalogueContainerCart<A>> extends AbstractRollingStock<A> {

    private final SimpleContainer cargo = new SimpleContainer(Math.max(1, getCargoRows() * 9)) {
        @Override
        public void setChanged() {
            super.setChanged();
        }
    };

    private final IItemHandler cargoHandler = new InvWrapper(cargo);

    protected CatalogueContainerCart(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Cargo rows of 9 slots. */
    protected int getCargoRows() {
        return 3;
    }

    @Override
    public IItemHandler getInventory(@Nullable Direction side) {
        return cargoHandler;
    }

    @Override
    public void remove(RemovalReason reason) {
        // Drop cargo when the entity is destroyed (matches vanilla minecart-with-chest behaviour).
        if (!this.level().isClientSide && reason == RemovalReason.KILLED) {
            for (int i = 0; i < cargo.getContainerSize(); i++) {
                net.minecraft.world.item.ItemStack stack = cargo.getItem(i);
                if (!stack.isEmpty()) {
                    this.spawnAtLocation(stack);
                }
            }
            cargo.clearContent();
        }
        super.remove(reason);
    }

    protected SimpleContainer cargo() {
        return cargo;
    }
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        // Sneak + empty-hand right-click opens the cargo inventory; otherwise fall through to seat/link logic.
        if (player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()
                && passesRestriction(player)) {
            if (!this.level().isClientSide
                    && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                openCargoMenu(serverPlayer);
                traincraft.admin.TCAdmin.logWagon(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.interact(player, hand);
    }

    @Override
    protected void openVehicleMenu(net.minecraft.server.level.ServerPlayer player) {
        openCargoMenu(player);
    }

    private void openCargoMenu(net.minecraft.server.level.ServerPlayer player) {
        if (!passesRestriction(player)) {
            return;
        }
        int rows = Math.max(1, Math.min(6, getCargoRows()));
        var type = switch (rows) {
            case 1 -> net.minecraft.world.inventory.MenuType.GENERIC_9x1;
            case 2 -> net.minecraft.world.inventory.MenuType.GENERIC_9x2;
            case 4 -> net.minecraft.world.inventory.MenuType.GENERIC_9x4;
            case 5 -> net.minecraft.world.inventory.MenuType.GENERIC_9x5;
            case 6 -> net.minecraft.world.inventory.MenuType.GENERIC_9x6;
            default -> net.minecraft.world.inventory.MenuType.GENERIC_9x3;
        };
        player.openMenu(new SimpleMenuProvider(
            (containerId, playerInventory, p) -> new ChestMenu(type, containerId, playerInventory, this.cargo, rows),
            getDisplayName()
        ));
    }

    @Override
    public boolean canLinkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        return other != null && other != this && this.next == null && other.getPrevious() == null && !inSameConsist(other);
    }

    @Override
    public void linkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        if (!canLinkToAnotherRollingStock(other, linker)) {
            return;
        }
        this.setNextRollingStock(other);
        other.setPreviousRollingStock(this);
    }

    @Override
    protected void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        if (!nbt.contains("cargo_wrap")) return;
        int size = cargo.getContainerSize();
        NonNullList<ItemStack> items = NonNullList.withSize(size, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(nbt.getCompound("cargo_wrap"), items, this.registryAccess());
        for (int i = 0; i < size && i < items.size(); i++) cargo.setItem(i, items.get(i));
    }

    @Override
    protected void writeToNBT(CompoundTag nbt) {
        super.writeToNBT(nbt);
        int size = cargo.getContainerSize();
        boolean empty = true;
        for (int i = 0; i < size; i++) {
            if (!cargo.getItem(i).isEmpty()) {
                empty = false;
                break;
            }
        }
        if (empty) return;
        NonNullList<ItemStack> items = NonNullList.withSize(size, ItemStack.EMPTY);
        for (int i = 0; i < size; i++) items.set(i, cargo.getItem(i));
        CompoundTag wrap = new CompoundTag();
        ContainerHelper.saveAllItems(wrap, items, this.registryAccess());
        nbt.put("cargo_wrap", wrap);
    }
}

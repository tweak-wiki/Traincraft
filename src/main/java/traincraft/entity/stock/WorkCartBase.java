/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.stock;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import traincraft.api.AbstractRollingStock;

/**
 * Work carts (yellow work cart, work caboose, logging cabooses, GWR brake van,
 * mail wagon): portable furnace. Slots 0/1/2 = input/fuel/output, vanilla
 * smelting recipes, 200-tick cook. R opens a vanilla crafting table instead.
 */
public abstract class WorkCartBase<A extends WorkCartBase<A>> extends AbstractRollingStock<A> {

    public static final int INPUT_SLOT = 0;
    public static final int FUEL_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;

    private final ItemStackHandler inventory = new ItemStackHandler(3);
    private int burnTime = 0;
    private int cookTime = 0;

    protected WorkCartBase(EntityType<?> type, Level level) {
        super(type, level);
    }

    public int getBurnTime() {
        return this.burnTime;
    }

    public int getCookTime() {
        return this.cookTime;
    }

    @Override
    public net.neoforged.neoforge.items.IItemHandler getInventory(@Nullable net.minecraft.core.Direction side) {
        return inventory;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.burnTime > 0) {
            this.burnTime--;
        }
        ItemStack input = this.inventory.getStackInSlot(INPUT_SLOT);
        var match = input.isEmpty() ? null : this.level().getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), this.level())
                .orElse(null);
        ItemStack result = match == null ? ItemStack.EMPTY
                : match.value().getResultItem(this.level().registryAccess());
        ItemStack currentOutput = this.inventory.getStackInSlot(OUTPUT_SLOT);
        boolean fits = !result.isEmpty() && (currentOutput.isEmpty()
                || (ItemStack.isSameItemSameComponents(currentOutput, result)
                        && currentOutput.getCount() + result.getCount() <= result.getMaxStackSize()));
        if (this.burnTime <= 0 && fits) {
            ItemStack fuel = this.inventory.getStackInSlot(FUEL_SLOT);
            int fuelTime = fuel.isEmpty() ? 0 : fuel.getBurnTime(null);
            if (fuelTime > 0) {
                this.burnTime = fuelTime;
                ItemStack remainder = fuel.getCraftingRemainingItem();
                fuel.shrink(1);
                this.inventory.setStackInSlot(FUEL_SLOT, fuel);
                if (!remainder.isEmpty()) {
                    ItemStack left = this.inventory.insertItem(FUEL_SLOT, remainder, false);
                    if (!left.isEmpty()) {
                        var drop = new net.minecraft.world.entity.item.ItemEntity(
                                this.level(), getX(), getY(), getZ(), left);
                        this.level().addFreshEntity(drop);
                    }
                }
            }
        }
        if (this.burnTime > 0 && fits) {
            this.cookTime++;
            if (this.cookTime >= 200) {
                this.cookTime = 0;
                input.shrink(1);
                this.inventory.setStackInSlot(INPUT_SLOT, input);
                if (currentOutput.isEmpty()) {
                    this.inventory.setStackInSlot(OUTPUT_SLOT, result.copy());
                } else {
                    currentOutput.grow(result.getCount());
                }
            }
        } else {
            this.cookTime = 0;
        }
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
    protected void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        this.burnTime = nbt.getInt("workBurn");
        this.cookTime = nbt.getInt("workCook");
    }

    @Override
    protected void writeToNBT(CompoundTag nbt) {
        super.writeToNBT(nbt);
        nbt.putInt("workBurn", this.burnTime);
        nbt.putInt("workCook", this.cookTime);
    }

    @Override
    protected void openVehicleMenu(net.minecraft.server.level.ServerPlayer player) {
        if (!passesRestriction(player)) {
            return;
        }
        var access = new net.minecraft.world.inventory.ContainerLevelAccess() {
            @Override
            public <T> java.util.Optional<T> evaluate(java.util.function.BiFunction<Level, net.minecraft.core.BlockPos, T> func) {
                return java.util.Optional.empty();
            }
        };
        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                (containerId, inventory, p) -> new net.minecraft.world.inventory.CraftingMenu(
                        containerId, inventory, access) {
                    @Override
                    public boolean stillValid(net.minecraft.world.entity.player.Player p) {
                        return isAlive() && p.distanceToSqr(WorkCartBase.this) <= 64.0;
                    }
                },
                getDisplayName()));
    }

    @Override
    protected void openWorkMenu(net.minecraft.server.level.ServerPlayer player) {
        openStockMenu(player, traincraft.network.TCMenus.WORK_MENU.get(),
                traincraft.gui.ContainerWorkMenu::new, getDisplayName());
    }
}

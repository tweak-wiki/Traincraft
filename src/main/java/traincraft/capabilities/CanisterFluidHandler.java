/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.capabilities;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;
import traincraft.items.ItemCanister;

/**
 * Exposes the canister's component-backed fluid store as an item fluid
 * handler so tank menus, pipes, and other mods can fill/drain it through
 * {@code FluidUtil}. SIMULATE computes against the stored fluid without
 * mutating; EXECUTE delegates to {@link ItemCanister}'s statics.
 */
public class CanisterFluidHandler implements IFluidHandlerItem {

    private final ItemStack container;

    public CanisterFluidHandler(ItemStack stack) {
        this.container = stack.copyWithCount(1);
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public @NotNull FluidStack getFluidInTank(int tank) {
        return ItemCanister.getStored(container);
    }

    @Override
    public int getTankCapacity(int tank) {
        return ItemCanister.CAPACITY;
    }

    @Override
    public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        FluidStack stored = ItemCanister.getStored(container);
        return stored.isEmpty() || stored.isFluidEqual(stack);
    }

    @Override
    public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
        if (action.simulate()) {
            if (resource.isEmpty() || !isFluidValid(0, resource)) {
                return 0;
            }
            int space = ItemCanister.CAPACITY - ItemCanister.getStored(container).getAmount();
            return Math.min(resource.getAmount(), Math.max(space, 0));
        }
        return ItemCanister.fill(container, resource, resource.getAmount());
    }

    @Override
    public @NotNull FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action) {
        FluidStack stored = ItemCanister.getStored(container);
        if (stored.isEmpty() || (!resource.isEmpty() && !stored.isFluidEqual(resource))) {
            return FluidStack.EMPTY;
        }
        int max = resource.isEmpty() ? stored.getAmount() : resource.getAmount();
        return drain(max, action);
    }

    @Override
    public @NotNull FluidStack drain(int maxDrain, IFluidHandler.FluidAction action) {
        FluidStack stored = ItemCanister.getStored(container);
        if (stored.isEmpty() || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        int taken = Math.min(stored.getAmount(), maxDrain);
        if (action.simulate()) {
            return new FluidStack(stored.getFluid(), taken);
        }
        return ItemCanister.drain(container, taken);
    }

    @Override
    public @NotNull ItemStack getContainer() {
        return container;
    }
}

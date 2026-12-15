/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.capabilities;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;
import traincraft.items.TCItems;

/**
 * All-or-nothing bucket handler: vanilla buckets carry no fluid NBT, so map
 * item type to contents directly. Lets every tank interaction use
 * {@code FluidUtil} without bucket special-cases.
 */
public class BucketFluidHandler implements IFluidHandlerItem {

    private final ItemStack stack;
    private ItemStack container;

    public BucketFluidHandler(ItemStack stack) {
        this.stack = stack;
        this.container = stack;
    }

    private boolean isWaterBucket() {
        return this.stack.is(Items.WATER_BUCKET)
                || this.stack.getItem() == TCItems.WATER_TANK_BUCKETS.get();
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public @NotNull FluidStack getFluidInTank(int tank) {
        if (isWaterBucket()) {
            return new FluidStack(Fluids.WATER, 1000);
        }
        if (this.stack.is(Items.LAVA_BUCKET)) {
            return new FluidStack(Fluids.LAVA, 1000);
        }
        return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return 1000;
    }

    @Override
    public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        return this.stack.is(Items.BUCKET)
                && (stack.getFluid() == Fluids.WATER || stack.getFluid() == Fluids.LAVA);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (!this.stack.is(Items.BUCKET) || resource.getAmount() < 1000) {
            return 0;
        }
        if (resource.getFluid() == Fluids.WATER) {
            if (action.execute()) {
                this.container = new ItemStack(Items.WATER_BUCKET);
            }
            return 1000;
        }
        if (resource.getFluid() == Fluids.LAVA) {
            if (action.execute()) {
                this.container = new ItemStack(Items.LAVA_BUCKET);
            }
            return 1000;
        }
        return 0;
    }

    @Override
    public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
        FluidStack contained = getFluidInTank(0);
        if (contained.isEmpty() || !contained.getFluid().isSame(resource.getFluid())
                || resource.getAmount() < 1000) {
            return FluidStack.EMPTY;
        }
        if (action.execute()) {
            this.container = new ItemStack(Items.BUCKET);
        }
        return new FluidStack(contained.getFluid(), 1000);
    }

    @Override
    public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain < 1000) {
            return FluidStack.EMPTY;
        }
        return drain(getFluidInTank(0), action);
    }

    @Override
    public @NotNull ItemStack getContainer() {
        return this.container;
    }
}

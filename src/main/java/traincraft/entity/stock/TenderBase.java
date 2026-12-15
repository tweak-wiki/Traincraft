/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.stock;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import traincraft.api.AbstractRollingStock;

/**
 * Water tender: a hauled water tank. Capacity from the 1.7.10
 * {@code getTankCapacity()[0]}.
 */
public abstract class TenderBase<A extends TenderBase<A>> extends AbstractRollingStock<A> {

    private final FluidTank waterTank = new FluidTank(getWaterTankCapacity()) {
        @Override
        public boolean isFluidValid(@NotNull FluidStack stack) {
            return stack.getFluid() == Fluids.WATER;
        }
    };

    protected TenderBase(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Water capacity in mB. */
    public int getWaterTankCapacity() {
        return 8000;
    }

    @Override
    public IFluidHandler getFluidTank(@Nullable net.minecraft.core.Direction side) {
        return waterTank;
    }

    @Override
    public boolean canLinkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        return true;
    }

    @Override
    public void linkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        if (this.next == null && other != this && other.getPrevious() == null) {
            this.setNextRollingStock(other);
            other.setPreviousRollingStock(this);
        }
    }

    @Override
    protected void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        waterTank.readFromNBT(this.registryAccess(), nbt.getCompound("tenderTank"));
    }

    @Override
    protected void writeToNBT(CompoundTag nbt) {
        super.writeToNBT(nbt);
        nbt.put("tenderTank", waterTank.writeToNBT(this.registryAccess(), new CompoundTag()));
    }
}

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
import traincraft.liquids.TCLiquids;

/**
 * Tank wagon: a hauled fluid tank. Capacity from the 1.7.10
 * {@code getTankCapacity()[0]}. Accepts water and Traincraft fluids; B-units
 * narrow it to diesel.
 */
public abstract class LiquidTankBase<A extends LiquidTankBase<A>> extends AbstractRollingStock<A> {

    private final FluidTank tank = new FluidTank(getFluidCapacity()) {
        @Override
        public boolean isFluidValid(@NotNull FluidStack stack) {
            return isTankFluidValid(stack);
        }
    };
    protected LiquidTankBase(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Container in/out pair for the liquid menu. */
    private final net.neoforged.neoforge.items.ItemStackHandler containers =
            new net.neoforged.neoforge.items.ItemStackHandler(2);

    @Override
    public net.neoforged.neoforge.items.IItemHandler getInventory(
            @org.jetbrains.annotations.Nullable net.minecraft.core.Direction side) {
        return containers;
    }

    /** Tank capacity in mB. */
    public int getFluidCapacity() {
        return 8000;
    }

    protected boolean isTankFluidValid(FluidStack stack) {
        return stack.getFluid() == Fluids.WATER
            || stack.getFluid() == TCLiquids.OIL.get()
            || stack.getFluid() == TCLiquids.REFINED_FUEL.get()
            || stack.getFluid() == TCLiquids.DIESEL.get();
    }

    @Override
    public IFluidHandler getFluidTank(@Nullable net.minecraft.core.Direction side) {
        return tank;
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
        // Legacy fallback: superclass already loads 'fluid_tank' into this same tank.
        if (!nbt.contains("fluid_tank") && nbt.contains("wagonTank")) {
            tank.readFromNBT(this.registryAccess(), nbt.getCompound("wagonTank"));
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide && reason == RemovalReason.KILLED) {
            for (int i = 0; i < containers.getSlots(); i++) {
                var stack = containers.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    this.spawnAtLocation(stack);
                }
            }
        }
        super.remove(reason);
    }

    @Override
    protected void writeToNBT(CompoundTag nbt) {
        super.writeToNBT(nbt);
        // Tank is persisted by AbstractRollingStock as 'fluid_tank'.
    }
    @Override
    protected void openVehicleMenu(net.minecraft.server.level.ServerPlayer player) {
        openStockMenu(player, traincraft.network.TCMenus.LIQUID_MENU.get(),
                traincraft.gui.ContainerLiquidMenu::new, getDisplayName());
    }
}

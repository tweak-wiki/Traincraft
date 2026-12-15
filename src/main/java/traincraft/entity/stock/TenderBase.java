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

    /** Coal/coke storage shared with coupled locomotives (slot 0 + 3x3). */
    private final net.neoforged.neoforge.items.ItemStackHandler storage = new net.neoforged.neoforge.items.ItemStackHandler(10);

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
    public net.neoforged.neoforge.items.IItemHandler getInventory(
            @org.jetbrains.annotations.Nullable net.minecraft.core.Direction side) {
        return storage;
    }

    @Override
    public boolean canLinkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        return true;
    }

    @Override
    public boolean handlePlayerClickWithItem(net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand, net.minecraft.world.item.ItemStack stack,
            net.minecraft.world.phys.Vec3 hitVector) {
        // Refill from any fluid container holding water (buckets, tanks, ...).
        var container = net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(stack);
        if (container.isPresent()) {
            int space = this.waterTank.getCapacity() - this.waterTank.getFluidAmount();
            var simulated = container.get().drain(
                    new net.neoforged.neoforge.fluids.FluidStack(
                            net.minecraft.world.level.material.Fluids.WATER, space),
                    net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE);
            if (!simulated.isEmpty()
                    && simulated.getFluid() == net.minecraft.world.level.material.Fluids.WATER) {
                container.get().drain(simulated,
                        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                this.waterTank.fill(simulated,
                        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                if (!player.getAbilities().instabuild) {
                    var drained = container.get().getContainer();
                    if (stack.getCount() == 1) {
                        player.setItemInHand(hand, drained);
                    } else {
                        stack.shrink(1);
                        if (!player.getInventory().add(drained)) {
                            player.drop(drained, false);
                        }
                    }
                }
                return true;
            }
        }
        return super.handlePlayerClickWithItem(player, hand, stack, hitVector);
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

    @Override
    protected void openVehicleMenu(net.minecraft.server.level.ServerPlayer player) {
        openStockMenu(player, traincraft.network.TCMenus.TENDER_MENU.get(),
                traincraft.gui.ContainerTenderMenu::new, getDisplayName());
    }
}

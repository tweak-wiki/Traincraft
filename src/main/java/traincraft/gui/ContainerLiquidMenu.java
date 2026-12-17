/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import traincraft.api.AbstractRollingStock;
import traincraft.entity.stock.LiquidTankBase;
import traincraft.network.TCMenus;

/**
 * Tank wagon: container input/output pair. Draining a filled container moves
 * the emptied container to the output slot; an empty container is filled from
 * the tank. Upstream slot coords.
 */
public class ContainerLiquidMenu extends ContainerStockMenu {

    private final net.minecraft.world.inventory.SimpleContainerData data =
            new net.minecraft.world.inventory.SimpleContainerData(3);

    public ContainerLiquidMenu(MenuType<ContainerLiquidMenu> type, int containerId,
                               Inventory playerInventory, AbstractRollingStock<?> stock) {
        super(type, containerId, playerInventory, stock);
        var handler = handlerOf(stock);
        if (handler == null) {
            // Client stock-resolution race: keep 2 slots so client/server
            // slot indices stay aligned; stillValid() already rejects null stock.
            handler = new net.neoforged.neoforge.items.ItemStackHandler(2);
        }
        addSlot(new SlotItemHandler(handler, 0, 8, 53));
        addSlot(new SlotItemHandler(handler, 1, 153, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addDataSlots(data);
        addPlayerSlots(playerInventory, 8, 84);
    }

    @Override
    public void broadcastChanges() {
        if (this.stock != null) {
            var tank = this.stock.getFluidTank(null);
            if (tank != null) {
                var fluid = tank.getFluidInTank(0);
                this.data.set(0, fluid.getAmount());
                this.data.set(1, tank.getTankCapacity(0));
                this.data.set(2, net.minecraft.core.registries.BuiltInRegistries.FLUID
                        .getId(fluid.isEmpty() ? net.minecraft.world.level.material.Fluids.EMPTY
                                : fluid.getFluid()));
            }
        }
        super.broadcastChanges();
    }

    public int fluidAmount() {
        return this.data.get(0);
    }

    public int fluidCapacity() {
        return this.data.get(1);
    }

    public int fluidId() {
        return this.data.get(2);
    }

    public ContainerLiquidMenu(int containerId, Inventory playerInventory,
                               AbstractRollingStock<?> stock) {
        this(TCMenus.LIQUID_MENU.get(), containerId, playerInventory, stock);
    }

    @Override
    public void slotsChanged(net.minecraft.world.Container ignored) {
        super.slotsChanged(ignored);
        if (this.stock instanceof LiquidTankBase tank
                && this.stock.level() instanceof net.minecraft.server.level.ServerLevel) {
            var raw = this.stock.getInventory(null);
            if (!(raw instanceof net.neoforged.neoforge.items.IItemHandlerModifiable handler)) {
                return;
            }
            ItemStack input = handler.getStackInSlot(0);
            if (input.isEmpty() || !handler.getStackInSlot(1).isEmpty()) {
                return;
            }
            var tankCap = tank.getFluidTank(null);
            if (tankCap == null) {
                return;
            }
            // Filled container -> tank, or empty container <- tank. Process one
            // container; the remainder stays in the input slot.
            boolean moved = FluidUtil.getFluidHandler(input.copyWithCount(1)).map(cap -> {
                net.neoforged.neoforge.fluids.FluidStack contained =
                        cap.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.SIMULATE);
                if (!contained.isEmpty()) {
                    // Simulate first: executing the tank fill before validating
                    // the container drain would duplicate fluid on partial fills.
                    int filled = tankCap.fill(contained, IFluidHandler.FluidAction.SIMULATE);
                    if (filled > 0
                            && cap.drain(filled, IFluidHandler.FluidAction.SIMULATE).getAmount() == filled) {
                        int executed = tankCap.fill(contained, IFluidHandler.FluidAction.EXECUTE);
                        cap.drain(executed, IFluidHandler.FluidAction.EXECUTE);
                        handler.setStackInSlot(1, cap.getContainer());
                        input.shrink(1);
                        handler.setStackInSlot(0, input);
                        return true;
                    }
                    return false;
                }
                var drained = tankCap.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.SIMULATE);
                if (!drained.isEmpty()) {
                    int filled = cap.fill(drained, IFluidHandler.FluidAction.SIMULATE);
                    if (filled > 0
                            && tankCap.drain(filled, IFluidHandler.FluidAction.SIMULATE).getAmount() == filled) {
                        int executed = cap.fill(drained, IFluidHandler.FluidAction.EXECUTE);
                        tankCap.drain(executed, IFluidHandler.FluidAction.EXECUTE);
                        handler.setStackInSlot(1, cap.getContainer());
                        input.shrink(1);
                        handler.setStackInSlot(0, input);
                        return true;
                    }
                }
                return false;
            }).orElse(false);
            if (moved) {
                broadcastChanges();
            }
        }
    }
}

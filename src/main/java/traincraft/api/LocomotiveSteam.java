/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.api;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class LocomotiveSteam<A extends LocomotiveSteam<A>> extends AbstractRollingStock<A> {

    public static final int BURN_SLOT = 0;
    public static final int WATER_SLOT = 1;
    public static final int INVENTORY_SIZE = 11;

    private final ItemStackHandler inventory = new ItemStackHandler(INVENTORY_SIZE) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return LocomotiveSteam.this.isItemValidForInventory(slot, stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == BURN_SLOT ? 1 : 64;
        }
    };

    private final FluidTank waterTank = new FluidTank(getWaterTankCapacity()) {
        @Override
        public boolean isFluidValid(@NotNull FluidStack stack) {
            return stack.getFluid() == getWaterFluid();
        }
    };

    public int maxBurnTime = 0;
    public int burnTime = 0;
    public double temperature = getDefaultTemperature();
    private int whistleBlasts = 0;

    protected LocomotiveSteam(EntityType<?> type, Level level) {
        super(type, level);
    }

    public double getTemperature() {
        return this.temperature;
    }

    public void setTemperature(double temperature) {
        double t = Double.isFinite(temperature) ? temperature : getDefaultTemperature();
        this.temperature = Math.max(getMinimumTemperature(), Math.min(getMaximumTemperature(), t));
    }

    public double getMaximumTemperature() {
        return 473.15;
    }

    public double getMinimumTemperature() {
        return 253.15;
    }

    public double getDefaultTemperature() {
        return 293.15;
    }

    public int getWaterTankCapacity() {
        return 16000;
    }

    protected net.minecraft.world.level.material.Fluid getWaterFluid() {
        return net.minecraft.world.level.material.Fluids.WATER;
    }

    protected boolean isItemValidForInventory(int slot, ItemStack stack) {
        return slot == BURN_SLOT && stack.getBurnTime(null) > 0;
    }

    @Override
    public boolean canApplyThrottle() {
        // Need a hot boiler (fuel actively burning or recently burned) and water in the tank.
        return this.temperature > 373.15 && this.waterTank.getFluidAmount() > 0;
    }

    @Override
    public net.minecraft.network.chat.Component statusForDriver() {
        int waterPct = (int) (100.0 * this.waterTank.getFluidAmount() / this.waterTank.getCapacity());
        int tempC = (int) (this.temperature - 273.15);
        return net.minecraft.network.chat.Component.literal(
            String.format("Steam: %d°C  Water: %d%%  Burn: %d", tempC, waterPct, this.burnTime)
        );
    }

    @Override
    public IItemHandler getInventory(@Nullable Direction side) {
        return this.inventory;
    }

    @Override
    public IFluidHandler getFluidTank(@Nullable Direction side) {
        return this.waterTank;
    }

        @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) {
            return;
        }


        if (this.burnTime > 0) {
            this.burnTime--;
            this.temperature = Math.min(this.temperature + 0.5, getMaximumTemperature());
        } else {
            this.temperature = Math.max(this.temperature - 0.1, getDefaultTemperature());
        }

        if (this.burnTime <= 0) {
            ItemStack burnStack = this.inventory.getStackInSlot(BURN_SLOT);
            if (!burnStack.isEmpty()) {
                int burnTime = burnStack.getBurnTime(null);
                if (burnTime > 0) {
                    this.maxBurnTime = burnTime;
                    this.burnTime = burnTime;
                    burnStack.shrink(1);
                    this.inventory.setStackInSlot(BURN_SLOT, burnStack);
                }
            }
            // Coupled tenders feed the firebox when our own slot runs dry.
            if (this.burnTime <= 0) {
                burnFromTender();
            }
        }

        if (this.tickCount % 10 == 0) {
            drinkFromTender();
        }
        if (this.temperature > 373.15 && this.waterTank.getFluidAmount() > 0) {
            this.waterTank.drain(1, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** Burn one fuel item from the first coupled tender holding any. */
    private void burnFromTender() {
        for (AbstractRollingStock<?> neighbor : new AbstractRollingStock<?>[]{this.next, this.previous}) {
            if (!(neighbor instanceof traincraft.entity.stock.TenderBase)) {
                continue;
            }
            var storage = neighbor.getInventory(null);
            if (storage == null) {
                continue;
            }
            for (int i = 0; i < storage.getSlots(); i++) {
                ItemStack probe = storage.getStackInSlot(i);
                int burnTime = probe.isEmpty() ? 0 : probe.getBurnTime(null);
                if (burnTime > 0 && !storage.extractItem(i, 1, true).isEmpty()) {
                    storage.extractItem(i, 1, false);
                    this.maxBurnTime = burnTime;
                    this.burnTime = burnTime;
                    return;
                }
            }
        }
    }

    /** Top up from coupled tender water tanks, 100 mB per neighbor per call. */
    private void drinkFromTender() {
        for (AbstractRollingStock<?> neighbor : new AbstractRollingStock<?>[]{this.next, this.previous}) {
            if (!(neighbor instanceof traincraft.entity.stock.TenderBase)) {
                continue;
            }
            var tank = neighbor.getFluidTank(null);
            if (tank == null) {
                continue;
            }
            net.neoforged.neoforge.fluids.FluidStack drained = tank.drain(100, IFluidHandler.FluidAction.SIMULATE);
            if (drained.getAmount() == 100 && drained.getFluid() == getWaterFluid()
                    && this.waterTank.fill(new net.neoforged.neoforge.fluids.FluidStack(
                            drained.getFluid(), 100), IFluidHandler.FluidAction.SIMULATE) == 100) {
                tank.drain(100, IFluidHandler.FluidAction.EXECUTE);
                this.waterTank.fill(new net.neoforged.neoforge.fluids.FluidStack(
                        drained.getFluid(), 100), IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }
    /**
     * Whistle blast hook. Sounds the horn; the counter keeps it observable.
     */
    public void playWhistleSound() {
        if (playHorn() != null) {
            this.whistleBlasts++;
        }
    }

    @Override
    protected boolean hasSoundFuel() {
        return this.burnTime > 0;
    }

    @Override
    public boolean isMtcCapable() {
        return true;
    }

    @Override
    protected void openVehicleMenu(net.minecraft.server.level.ServerPlayer player) {
        openStockMenu(player, traincraft.network.TCMenus.LOCO_MENU.get(),
                (type, id, inv, stock) -> new traincraft.gui.ContainerLocoMenu(
                        type, id, inv, stock, stock.isForney()),
                getDisplayName());
    }

    public int whistleBlasts() {
        return this.whistleBlasts;
    }

    
    @Override
    public boolean handlePlayerClickWithItem(Player player, InteractionHand hand, ItemStack stack, Vec3 hitVector) {
        if (!passesRestriction(player)) return super.handlePlayerClickWithItem(player, hand, stack, hitVector);
        // 1) Refill the water tank from any fluid container holding water (buckets, tanks, ...).
        java.util.Optional<net.neoforged.neoforge.fluids.capability.IFluidHandlerItem> container =
            net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(stack);
        if (container.isPresent()) {
            int space = this.waterTank.getCapacity() - this.waterTank.getFluidAmount();
            if (space > 0) {
                net.neoforged.neoforge.fluids.FluidStack simulated = container.get().drain(
                    new net.neoforged.neoforge.fluids.FluidStack(getWaterFluid(), space),
                    net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE);
                if (!simulated.isEmpty() && simulated.getFluid() == getWaterFluid()) {
                    net.neoforged.neoforge.fluids.FluidStack drained = container.get().drain(
                        new net.neoforged.neoforge.fluids.FluidStack(getWaterFluid(), simulated.getAmount()),
                        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                    int filled = this.waterTank.fill(drained,
                        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                    if (filled <= 0) {
                        return false;
                    }
                    if (!player.getAbilities().instabuild) {
                        ItemStack empty = container.get().getContainer();
                        if (stack.getCount() == 1) {
                            player.setItemInHand(hand, empty);
                        } else {
                            stack.shrink(1);
                            if (!player.getInventory().add(empty)) {
                                player.drop(empty, false);
                            }
                        }
                    }
                    return true;
                }
            }
        }

        // 2) Refill the water tank from a Traincraft canister holding the loco's water fluid.
        if (stack.getItem() instanceof traincraft.items.ItemCanister) {
            FluidStack stored = traincraft.items.ItemCanister.getStored(stack);
            if (!stored.isEmpty() && stored.getFluid() == getWaterFluid()) {
                int space = this.waterTank.getCapacity() - this.waterTank.getFluidAmount();
                int transfer = Math.min(stored.getAmount(), space);
                if (transfer > 0) {
                    int filled = this.waterTank.fill(new FluidStack(getWaterFluid(), transfer),
                        IFluidHandler.FluidAction.EXECUTE);
                    if (filled > 0) {
                        traincraft.items.ItemCanister.drain(stack, filled);
                        return true;
                    }
                }
            }
        }

        // 3) Push coal or charcoal into the burn slot.
        if (stack.is(net.minecraft.world.item.Items.COAL) || stack.is(net.minecraft.world.item.Items.CHARCOAL)) {
            ItemStack burn = this.inventory.getStackInSlot(BURN_SLOT);
            if (burn.isEmpty()) {
                ItemStack one = stack.copy();
                one.setCount(1);
                this.inventory.setStackInSlot(BURN_SLOT, one);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                return true;
            }
        }

        // 4) Otherwise, sneak + click plays the whistle.
        if (player.isShiftKeyDown()) {
            playWhistleSound();
            return true;
        }

        return super.handlePlayerClickWithItem(player, hand, stack, hitVector);
    }

    @Override
    protected void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        this.burnTime = Math.max(0, nbt.getInt("burnTime"));
        this.maxBurnTime = Math.max(0, nbt.getInt("maxBurnTime"));
        setTemperature(nbt.contains("temperature", 99) ? nbt.getDouble("temperature") : getDefaultTemperature());
        this.whistleBlasts = Math.max(0, nbt.getInt("whistleBlasts"));
    }

    @Override
    protected void writeToNBT(CompoundTag nbt) {
        super.writeToNBT(nbt);
        nbt.putInt("burnTime", this.burnTime);
        nbt.putInt("maxBurnTime", this.maxBurnTime);
        nbt.putDouble("temperature", this.temperature);
        nbt.putInt("whistleBlasts", this.whistleBlasts);
        // Inventory and water tank are persisted by AbstractRollingStock ('inventory' / 'fluid_tank').
    }
}

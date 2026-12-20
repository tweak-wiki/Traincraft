/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.api;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;

/**
 * Base class for electric locomotives. 1.7.10 fueling, ported: redstone,
 * redstone blocks, or FE items charge the internal battery, via slot 0 or
 * click-to-fuel, plus a trickle from FE blocks two below / two-to-four above.
 * Upstream overhead wires were dead code — never instantiated, charging
 * commented out — so there is no catenary here.
 */
public abstract class LocomotiveElectric<A extends LocomotiveElectric<A>> extends AbstractRollingStock<A> {

    /** 1.7.10 fuelTrain cap. */
    public static final int MAX_ENERGY = 20000;
    /** Charge per redstone dust / redstone block, as upstream. */
    public static final int REDSTONE_CHARGE = 2000;
    public static final int REDSTONE_BLOCK_CHARGE = 18000;
    /** FE granted per RF drawn from an FE item (upstream x10 rate). */
    public static final int RF_TO_FE = 10;

    /** 1.7.10 EnumTrains fuelConsumption per stock (fuel/tick while moving). */
    private static final java.util.Map<String, Integer> DRAIN = java.util.Map.ofEntries(
            java.util.Map.entry("locomotive_electric_vl_10", 8),
            java.util.Map.entry("locomotive_electric_br_e_69", 5),
            java.util.Map.entry("locomotive_electric_minetrain", 80),
            java.util.Map.entry("locomotive_electric_high_speed_zero_ed", 3),
            java.util.Map.entry("locomotive_electric_ice_1", 4),
            java.util.Map.entry("locomotive_electric_tram_wood", 10),
            java.util.Map.entry("locomotive_electric_tram_ny", 10),
            java.util.Map.entry("locomotive_electric_br_185", 6),
            java.util.Map.entry("locomotive_electric_e_10_db", 8),
            java.util.Map.entry("locomotive_electric_e_103", 8),
            java.util.Map.entry("locomotive_electric_class_85", 10),
            java.util.Map.entry("locomotive_electric_cd_151", 10),
            java.util.Map.entry("locomotive_electric_bp_4", 60));

    private final EnergyStorage energy = new EnergyStorage(MAX_ENERGY, MAX_ENERGY, 80);
    private int cachedDrain = -1;

    private final net.neoforged.neoforge.items.ItemStackHandler inventory =
            new net.neoforged.neoforge.items.ItemStackHandler(11);

    @Override
    public net.neoforged.neoforge.items.IItemHandler getInventory(
            @org.jetbrains.annotations.Nullable net.minecraft.core.Direction side) {
        return inventory;
    }

    /** Slot 0 auto-fuel; shared with click-to-fuel. Returns true when fueled. */
    private boolean tryFuel(net.minecraft.world.item.ItemStack stack, boolean consume) {
        if (stack.isEmpty()) {
            return false;
        }
        int space = this.energy.getMaxEnergyStored() - this.energy.getEnergyStored();
        if (stack.is(net.minecraft.world.item.Items.REDSTONE) && space >= REDSTONE_CHARGE) {
            this.energy.receiveEnergy(REDSTONE_CHARGE, false);
            if (consume) stack.shrink(1);
            return true;
        }
        if (stack.is(net.minecraft.world.item.Items.REDSTONE_BLOCK) && space >= REDSTONE_BLOCK_CHARGE) {
            this.energy.receiveEnergy(REDSTONE_BLOCK_CHARGE, false);
            if (consume) stack.shrink(1);
            return true;
        }
        var fe = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (fe != null && fe.canExtract() && space > 0) {
            int want = Math.min(space / RF_TO_FE, fe.getEnergyStored());
            if (want <= 0) {
                return false;
            }
            int accepted = this.energy.receiveEnergy(want * RF_TO_FE, true);
            int units = accepted / RF_TO_FE;
            if (units <= 0) {
                return false;
            }
            if (consume) {
                fe.extractEnergy(units, false);
            }
            this.energy.receiveEnergy(units * RF_TO_FE, false);
            return true;
        }
        return false;
    }

    protected LocomotiveElectric(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Fuel drained per tick while moving; per-stock upstream values. */
    public int getDrainPerTick() {
        if (this.cachedDrain < 0) {
            this.cachedDrain = DRAIN.getOrDefault(
                    net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.getType())
                            .getPath(),
                    8);
        }
        return this.cachedDrain;
    }

    /** Internal battery; also exposed as the entity FE capability, so external FE networks can drain/charge it. */
    public EnergyStorage getEnergyStorage() {
        return this.energy;
    }

    @Override
    public boolean canApplyThrottle() {
        return this.energy.getEnergyStored() > 0;
    }

    @Override
    protected boolean hasSoundFuel() {
        return canApplyThrottle();
    }

    @Override
    public boolean isMtcCapable() {
        return true;
    }

    @Override
    protected void openVehicleMenu(net.minecraft.server.level.ServerPlayer player) {
        openStockMenu(player, traincraft.network.TCMenus.LOCO_MENU.get(),
                (type, id, inv, stock) -> new traincraft.gui.ContainerLocoMenu(
                        type, id, inv, stock, false),
                getDisplayName());
    }

    @Override
    public boolean handlePlayerClickWithItem(net.minecraft.world.entity.player.Player player,
                                             net.minecraft.world.InteractionHand hand,
                                             net.minecraft.world.item.ItemStack stack,
                                             net.minecraft.world.phys.Vec3 hitVector) {
        if (!passesRestriction(player)) return super.handlePlayerClickWithItem(player, hand, stack, hitVector);
        // Slot-0 fueling without the GUI: redstone, redstone blocks, FE items.
        if (!this.level().isClientSide && fuelFromHand(player, stack)) {
            return true;
        }
        // Sneak + click sounds the horn (H key also works while riding).
        if (player.isShiftKeyDown()) {
            playHorn();
            return true;
        }
        return super.handlePlayerClickWithItem(player, hand, stack, hitVector);
    }

    private boolean fuelFromHand(net.minecraft.world.entity.player.Player player,
                                 net.minecraft.world.item.ItemStack stack) {
        return tryFuel(stack, !player.getAbilities().instabuild);
    }

    @Override
    public net.minecraft.network.chat.Component statusForDriver() {
        int pct = (int) (100.0 * this.energy.getEnergyStored() / this.energy.getMaxEnergyStored());
        return net.minecraft.network.chat.Component.literal(
            String.format("Charge: %d%% (%d FE)", pct, this.energy.getEnergyStored())
        );
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        if (this.getDeltaMovement().horizontalDistance() > 0.01) {
            this.energy.extractEnergy(getDrainPerTick(), false);
        }
        tryFuel(this.inventory.getStackInSlot(0), true);
        tickVerticalCharge();
    }

    /**
     * Upstream RF-tile trickle: first FE block at two below / two-to-four above
     * feeds the battery at {@code floor(min(200, space) * 0.2)} per tick.
     */
    private void tickVerticalCharge() {
        int space = this.energy.getMaxEnergyStored() - this.energy.getEnergyStored();
        if (space <= 0) {
            return;
        }
        int want = Math.min(200, space) * 2 / 10;
        if (want <= 0) {
            return;
        }
        BlockPos here = this.blockPosition();
        for (int dy : new int[]{-2, 2, 3, 4}) {
            var provider = this.level().getCapability(Capabilities.EnergyStorage.BLOCK,
                    here.offset(0, dy, 0), null);
            if (provider != null && provider.canExtract()) {
                int pulled = provider.extractEnergy(Math.min(want, provider.getEnergyStored()),
                        false);
                this.energy.receiveEnergy(pulled, false);
                if (pulled > 0) {
                    break;
                }
            }
        }
    }

    @Override
    protected void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        this.energy.deserializeNBT(this.registryAccess(), nbt.getCompound("locoEnergy"));
    }

    @Override
    protected void writeToNBT(CompoundTag nbt) {
        super.writeToNBT(nbt);
        nbt.put("locoEnergy", this.energy.serializeNBT(this.registryAccess()));
    }
}

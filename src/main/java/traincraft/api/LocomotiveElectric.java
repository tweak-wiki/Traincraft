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
 * Base class for electric locomotives. 5.0.0 has no catenary, so electrics run
 * on an internal FE battery that trickle-charges from any adjacent FE block
 * (e.g. the battery block). Mirrors {@link LocomotiveDiesel} energetics: a full
 * charge lasts about as long as a full diesel tank.
 */
public abstract class LocomotiveElectric<A extends LocomotiveElectric<A>> extends AbstractRollingStock<A> {

    /** FE drained per tick while moving. */
    public static final int DRAIN_PER_TICK = 8;
    /** FE pulled per tick from each adjacent FE block. */
    public static final int CHARGE_PER_TICK = 50;

    private final EnergyStorage energy = new EnergyStorage(getEnergyCapacity(), CHARGE_PER_TICK * 4, DRAIN_PER_TICK * 4);

    protected LocomotiveElectric(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** Internal battery capacity in FE. Subclasses may override. */
    public int getEnergyCapacity() {
        return 100000;
    }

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
    public boolean handlePlayerClickWithItem(net.minecraft.world.entity.player.Player player,
                                             net.minecraft.world.InteractionHand hand,
                                             net.minecraft.world.item.ItemStack stack,
                                             net.minecraft.world.phys.Vec3 hitVector) {
        // Sneak + click sounds the horn (1.7.10 used the H key; keybinds unported).
        if (player.isShiftKeyDown()) {
            playHorn();
            return true;
        }
        return super.handlePlayerClickWithItem(player, hand, stack, hitVector);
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
            this.energy.extractEnergy(DRAIN_PER_TICK, false);
        }
        if (this.energy.getEnergyStored() < this.energy.getMaxEnergyStored()) {
            BlockPos here = this.blockPosition();
            for (BlockPos target : BlockPos.betweenClosed(here.offset(-1, -1, -1), here.offset(1, 1, 1))) {
                if (target.equals(here)) continue;
                var provider = this.level().getCapability(Capabilities.EnergyStorage.BLOCK, target, null);
                if (provider != null && provider.canExtract()) {
                    int pulled = provider.extractEnergy(Math.min(CHARGE_PER_TICK,
                        this.energy.getMaxEnergyStored() - this.energy.getEnergyStored()), false);
                    this.energy.receiveEnergy(pulled, false);
                    if (pulled > 0) break;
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

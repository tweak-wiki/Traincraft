/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.liquids;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.core.registries.Registries;
import traincraft.Traincraft;

public class TCLiquids {

    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Traincraft.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, Traincraft.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> OIL_TYPE = FLUID_TYPES.register("oil",
        () -> new FluidType(FluidType.Properties.create()));

    public static final DeferredHolder<FluidType, FluidType> REFINED_FUEL_TYPE = FLUID_TYPES.register("refined_fuel",
        () -> new FluidType(FluidType.Properties.create()));

    public static final DeferredHolder<FluidType, FluidType> DIESEL_TYPE = FLUID_TYPES.register("diesel",
        () -> new FluidType(FluidType.Properties.create()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> OIL = FLUIDS.register("oil",
        () -> new BaseFlowingFluid.Source(oilProperties()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> OIL_FLOWING = FLUIDS.register("oil_flowing",
        () -> new BaseFlowingFluid.Flowing(oilFlowingProperties()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> REFINED_FUEL = FLUIDS.register("refined_fuel",
        () -> new BaseFlowingFluid.Source(refinedFuelProperties()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> REFINED_FUEL_FLOWING = FLUIDS.register("refined_fuel_flowing",
        () -> new BaseFlowingFluid.Flowing(refinedFuelFlowingProperties()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> DIESEL = FLUIDS.register("diesel",
        () -> new BaseFlowingFluid.Source(dieselProperties()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> DIESEL_FLOWING = FLUIDS.register("diesel_flowing",
        () -> new BaseFlowingFluid.Flowing(dieselFlowingProperties()));

    private static BaseFlowingFluid.Properties fluidProperties(
            java.util.function.Supplier<? extends FluidType> type,
            java.util.function.Supplier<? extends Fluid> still,
            java.util.function.Supplier<? extends Fluid> flowing,
            java.util.function.Supplier<? extends net.minecraft.world.level.block.LiquidBlock> block) {
        return new BaseFlowingFluid.Properties(type, still, flowing)
            .block(block).slopeFindDistance(4).levelDecreasePerBlock(2);
    }

    private static BaseFlowingFluid.Properties oilProperties() {
        return fluidProperties(OIL_TYPE, OIL, OIL_FLOWING, traincraft.blocks.TCBlocks.OIL);
    }

    private static BaseFlowingFluid.Properties oilFlowingProperties() {
        return fluidProperties(OIL_TYPE, OIL, OIL_FLOWING, traincraft.blocks.TCBlocks.OIL);
    }

    private static BaseFlowingFluid.Properties refinedFuelProperties() {
        return fluidProperties(REFINED_FUEL_TYPE, REFINED_FUEL, REFINED_FUEL_FLOWING, traincraft.blocks.TCBlocks.REFINED_FUEL);
    }

    private static BaseFlowingFluid.Properties refinedFuelFlowingProperties() {
        return fluidProperties(REFINED_FUEL_TYPE, REFINED_FUEL, REFINED_FUEL_FLOWING, traincraft.blocks.TCBlocks.REFINED_FUEL);
    }

    private static BaseFlowingFluid.Properties dieselProperties() {
        return fluidProperties(DIESEL_TYPE, DIESEL, DIESEL_FLOWING, traincraft.blocks.TCBlocks.DIESEL);
    }

    private static BaseFlowingFluid.Properties dieselFlowingProperties() {
        return fluidProperties(DIESEL_TYPE, DIESEL, DIESEL_FLOWING, traincraft.blocks.TCBlocks.DIESEL);
    }
}

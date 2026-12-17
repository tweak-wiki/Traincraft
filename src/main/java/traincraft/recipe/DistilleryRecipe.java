/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

public class DistilleryRecipe implements Recipe<RecipeInput> {

    private final Ingredient input;
    private final int inputAmount;
    private final ItemStack output;
    private final int byproductChance;
    @Nullable
    private final FluidStack fluidInput;
    @Nullable
    private final FluidStack fluidOutput;
    private final int burnTime;

    public DistilleryRecipe(Ingredient input, int inputAmount, ItemStack output, int byproductChance,
                            @Nullable FluidStack fluidInput, @Nullable FluidStack fluidOutput, int burnTime) {
        this.input = java.util.Objects.requireNonNull(input, "input");
        if (inputAmount < 1) throw new IllegalArgumentException("input_amount must be >= 1: " + inputAmount);
        if (byproductChance < 1) throw new IllegalArgumentException("byproduct_chance must be >= 1: " + byproductChance);
        if (burnTime < 1) throw new IllegalArgumentException("burn_time must be >= 1: " + burnTime);
        if (input.isEmpty() && (fluidInput == null || fluidInput.isEmpty())) {
            throw new IllegalArgumentException("Distillery recipe must require an item or fluid input");
        }
        this.inputAmount = inputAmount;
        this.output = java.util.Objects.requireNonNull(output, "output");
        this.byproductChance = byproductChance;
        this.fluidInput = fluidInput == null || fluidInput.isEmpty() ? null : fluidInput.copy();
        this.fluidOutput = fluidOutput == null || fluidOutput.isEmpty() ? null : fluidOutput.copy();
        this.burnTime = burnTime;
    }

    public boolean matches(ItemStack stack, FluidStack tank, Level level) {
        boolean itemOk = this.input.isEmpty()
                || (this.input.test(stack) && stack.getCount() >= this.inputAmount);
        boolean fluidOk = this.fluidInput == null || this.fluidInput.isEmpty()
                || (!tank.isEmpty() && FluidStack.isSameFluidSameComponents(tank, this.fluidInput)
                        && tank.getAmount() >= this.fluidInput.getAmount());
        return itemOk && fluidOk;
    }

    public boolean needsItem() {
        return !this.input.isEmpty();
    }

    public int getInputAmount() {
        return this.inputAmount;
    }

    public int getByproductChance() {
        return this.byproductChance;
    }

    @Nullable
    public FluidStack getFluidInput() {
        return this.fluidInput == null ? null : this.fluidInput.copy();
    }

    @Nullable
    public FluidStack getFluidOutput() {
        return this.fluidOutput == null ? null : this.fluidOutput.copy();
    }

    public int getBurnTime() {
        return this.burnTime;
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return this.output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.output.copy();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        // NonNullList.of(default, vararg...) creates a populated list; NonNullList.of(default) alone
        // creates an empty list, which JEI then crashes on with index-out-of-bounds. Be explicit.
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(this.input);
        return list;
    }

    public static class Type implements RecipeType<DistilleryRecipe> {
        public static final Type INSTANCE = new Type();
        private Type() {}
    }

    public static class Serializer implements RecipeSerializer<DistilleryRecipe> {
        public static final Serializer INSTANCE = new Serializer();

        private static final MapCodec<DistilleryRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.optionalFieldOf("input", Ingredient.EMPTY).forGetter((DistilleryRecipe r) -> r.input),
            com.mojang.serialization.Codec.INT.fieldOf("input_amount").orElse(1).forGetter((DistilleryRecipe r) -> r.inputAmount),
            ItemStack.CODEC.fieldOf("output").forGetter((DistilleryRecipe r) -> r.output),
            com.mojang.serialization.Codec.INT.fieldOf("byproduct_chance").orElse(1).forGetter((DistilleryRecipe r) -> r.byproductChance),
            FluidStack.CODEC.optionalFieldOf("fluid_input").forGetter((DistilleryRecipe r) -> java.util.Optional.ofNullable(r.fluidInput)),
            FluidStack.CODEC.optionalFieldOf("fluid_output").forGetter((DistilleryRecipe r) -> java.util.Optional.ofNullable(r.fluidOutput)),
            com.mojang.serialization.Codec.INT.fieldOf("burn_time").orElse(200).forGetter((DistilleryRecipe r) -> r.burnTime)
        ).apply(instance, (input, inputAmount, output, byproductChance, fluidInput, fluidOutput, burnTime) ->
            new DistilleryRecipe(input, inputAmount, output, byproductChance, fluidInput.orElse(null), fluidOutput.orElse(null), burnTime)));

        private static final StreamCodec<RegistryFriendlyByteBuf, DistilleryRecipe> STREAM_CODEC =
                new StreamCodec<>() {
                    @Override
                    public DistilleryRecipe decode(RegistryFriendlyByteBuf buf) {
                        return new DistilleryRecipe(
                                Ingredient.CONTENTS_STREAM_CODEC.decode(buf),
                                ByteBufCodecs.INT.decode(buf),
                                ItemStack.STREAM_CODEC.decode(buf),
                                ByteBufCodecs.INT.decode(buf),
                                FluidStack.OPTIONAL_STREAM_CODEC.decode(buf),
                                FluidStack.OPTIONAL_STREAM_CODEC.decode(buf),
                                ByteBufCodecs.INT.decode(buf));
                    }

                    @Override
                    public void encode(RegistryFriendlyByteBuf buf, DistilleryRecipe recipe) {
                        Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.input);
                        ByteBufCodecs.INT.encode(buf, recipe.inputAmount);
                        ItemStack.STREAM_CODEC.encode(buf, recipe.output);
                        ByteBufCodecs.INT.encode(buf, recipe.byproductChance);
                        FluidStack.OPTIONAL_STREAM_CODEC.encode(buf,
                                recipe.fluidInput == null ? FluidStack.EMPTY : recipe.fluidInput);
                        FluidStack.OPTIONAL_STREAM_CODEC.encode(buf,
                                recipe.fluidOutput == null ? FluidStack.EMPTY : recipe.fluidOutput);
                        ByteBufCodecs.INT.encode(buf, recipe.burnTime);
                    }
                };

        private Serializer() {}

        @Override
        public MapCodec<DistilleryRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DistilleryRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}

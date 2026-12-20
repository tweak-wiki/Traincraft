/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */
package traincraft.compat.jei.categories;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import traincraft.Traincraft;
import traincraft.blocks.TCBlocks;
import traincraft.recipe.DistilleryRecipe;

public class DistilleryRecipeCategory implements IRecipeCategory<DistilleryRecipe> {
    
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "distillery");
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "textures/gui/gui_distillation_tower2.png");
    public static final RecipeType<DistilleryRecipe> TYPE = new RecipeType<>(UID, DistilleryRecipe.class);
    
    private final IDrawable background;
    private final IDrawable icon;
    private final Component title;
    
    public DistilleryRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createDrawable(TEXTURE, 0, 0, 166, 60);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(TCBlocks.DISTILLERY.get()));
        this.title = Component.translatable("gui.jei.category.distillery");
    }
    
    @Override
    public RecipeType<DistilleryRecipe> getRecipeType() {
        return TYPE;
    }
    
    @Override
    public Component getTitle() {
        return this.title;
    }
    
    @Override
    public int getWidth() {
        return 166;
    }
    
    @Override
    public int getHeight() {
        return 60;
    }
    
    @Override
    public IDrawable getBackground() {
        return this.background;
    }
    
    @Override
    public IDrawable getIcon() {
        return this.icon;
    }
    
    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, DistilleryRecipe recipe, IFocusGroup focuses) {
        // Add input slot
        var ingredients = recipe.getIngredients();
        if (!ingredients.isEmpty() && !ingredients.get(0).isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 30, 20)
                .addIngredients(ingredients.get(0))
                .addTooltipCallback((recipeSlotView, tooltip) -> {
                    if (recipe.getInputAmount() > 1) {
                        tooltip.add(Component.literal(recipe.getInputAmount() + "x"));
                    }
                });
        }
        if (recipe.getFluidInput() != null && !recipe.getFluidInput().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 30, 38)
                .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.getFluidInput())
                .setFluidRenderer(recipe.getFluidInput().getAmount(), true, 16, 16);
        }

        // Add output slot
        var level = net.minecraft.client.Minecraft.getInstance().level;
        builder.addSlot(RecipeIngredientRole.OUTPUT, 90, 20)
            .addIngredient(VanillaTypes.ITEM_STACK, recipe.getResultItem(level == null ? null : level.registryAccess()).copy())
            .addTooltipCallback((recipeSlotView, tooltip) -> {
                if (recipe.getByproductChance() > 1) {
                    tooltip.add(Component.translatable("gui.jei.distillery.byproduct_chance", recipe.getByproductChance()));
                }
            });
        if (recipe.getFluidOutput() != null && !recipe.getFluidOutput().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 90, 38)
                .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.getFluidOutput().copy())
                .setFluidRenderer(recipe.getFluidOutput().getAmount(), false, 16, 16);
        }
    }
}

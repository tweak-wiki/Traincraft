/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */
package traincraft.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.constants.VanillaTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import traincraft.Traincraft;
import traincraft.blocks.TCBlocks;
import traincraft.recipe.AssemblyTableRecipe;
import traincraft.recipe.DistilleryRecipe;
import traincraft.compat.jei.categories.AssemblyTableRecipeCategory;
import traincraft.compat.jei.categories.DistilleryRecipeCategory;
import traincraft.compat.jei.categories.TrainWorkbenchRecipeCategory;

import java.util.List;
import java.util.ArrayList;

@JeiPlugin
public class TraincraftJEIPlugin implements IModPlugin {
    
    public static final String MOD_ID = "traincraft";
    
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, "jei_plugin");
    }
    
    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
            new AssemblyTableRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
            new DistilleryRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
            new TrainWorkbenchRecipeCategory(registration.getJeiHelpers().getGuiHelper())
        );
    }
    
    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (traincraft.config.TCConfig.DISABLE_JEI_RECIPES.get()) {
            return;
        }
        if (level == null) {
            return;
        }
        // Register assembly table recipes
        List<AssemblyTableRecipe> assemblyRecipes = new ArrayList<>();
        level.getRecipeManager()
            .getAllRecipesFor(AssemblyTableRecipe.Type.INSTANCE)
            .forEach(recipe -> assemblyRecipes.add(recipe.value()));
        registration.addRecipes(AssemblyTableRecipeCategory.TYPE, assemblyRecipes);
        
        // Register distillery recipes
        List<DistilleryRecipe> distilleryRecipes = new ArrayList<>();
        level.getRecipeManager()
            .getAllRecipesFor(DistilleryRecipe.Type.INSTANCE)
            .forEach(recipe -> distilleryRecipes.add(recipe.value()));
        registration.addRecipes(DistilleryRecipeCategory.TYPE, distilleryRecipes);

        // Register train workbench recipes
        List<traincraft.recipe.TrainWorkbenchRecipe> workbenchRecipes = new ArrayList<>();
        level.getRecipeManager()
            .getAllRecipesFor(traincraft.recipe.TCRecipes.TRAIN_WORKBENCH_TYPE.get())
            .forEach(recipe -> workbenchRecipes.add(recipe.value()));
        registration.addRecipes(TrainWorkbenchRecipeCategory.TYPE, workbenchRecipes);
    }
    
    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        // Register recipe catalysts (blocks that can process recipes)
        registration.addRecipeCatalyst(new ItemStack(TCBlocks.ASSEMBLY_TABLE_I.get()), AssemblyTableRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(TCBlocks.ASSEMBLY_TABLE_II.get()), AssemblyTableRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(TCBlocks.ASSEMBLY_TABLE_III.get()), AssemblyTableRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(TCBlocks.DISTILLERY.get()), DistilleryRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(TCBlocks.TRAIN_WORKBENCH.get()), TrainWorkbenchRecipeCategory.TYPE);
    }
}

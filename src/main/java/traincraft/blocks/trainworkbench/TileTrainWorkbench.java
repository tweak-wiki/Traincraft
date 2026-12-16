/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.trainworkbench;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import traincraft.recipe.TCRecipes;
import traincraft.recipe.TrainWorkbenchRecipe;

public class TileTrainWorkbench extends BlockEntity implements MenuProvider {

    public static final int GRID_SIZE = 9;
    public static final int OUTPUT_SLOT = 9;
    public static final int INVENTORY_SIZE = 10;

    @Nullable
    private TrainWorkbenchRecipe currentRecipe;

    @Nullable
    private net.minecraft.resources.ResourceLocation selected;

    private final ItemStackHandler itemHandler = new ItemStackHandler(INVENTORY_SIZE) {
        @Override
        protected void onContentsChanged(int slot) {
            // Re-evaluate the recipe whenever the input grid is changed.
            // The output slot is recomputed each time and never directly persisted as recipe state.
            if (slot >= 0 && slot < GRID_SIZE) {
                refreshRecipe();
            }
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            // Player should not be able to insert into the output slot.
            return slot != OUTPUT_SLOT;
        }
    };

    public TileTrainWorkbench(BlockPos pos, BlockState state) {
        super(traincraft.tile.TCTiles.TRAIN_WORKBENCH.get(), pos, state);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    private final net.neoforged.neoforge.items.wrapper.RangedWrapper automationHandler =
            new net.neoforged.neoforge.items.wrapper.RangedWrapper(itemHandler, 0, OUTPUT_SLOT);

    /** Automation view: input grid only; the output preview is not real inventory. */
    public net.neoforged.neoforge.items.IItemHandler getAutomationHandler() {
        return automationHandler;
    }

     /** All workbench recipes sorted by id. Client and server share this order for button indices. */
     public static java.util.List<net.minecraft.resources.ResourceLocation> sortedRecipeIds(net.minecraft.world.level.Level level) {
         return level.getRecipeManager().getAllRecipesFor(TCRecipes.TRAIN_WORKBENCH_TYPE.get()).stream()
             .filter(h -> h.value() instanceof TrainWorkbenchRecipe)
             .map(net.minecraft.world.item.crafting.RecipeHolder::id)
             .sorted(java.util.Comparator.comparing(Object::toString))
             .toList();
     }

    public void select(@Nullable net.minecraft.resources.ResourceLocation id) {
        this.selected = id;
        refreshRecipe();
        setChanged();
    }

    @Nullable
    public net.minecraft.resources.ResourceLocation getSelected() {
        return selected;
    }

    public int selectedIndex() {
        if (level == null || selected == null) return -1;
        return sortedRecipeIds(level).indexOf(selected);
    }

    private void refreshRecipe() {
        if (level == null) return;
        currentRecipe = null;
        // 1.7.10-faithful: the player picks stock from a list; many stock share
        // materials, so matching runs against the selection, never the grid alone.
        if (selected != null) {
            var holder = level.getRecipeManager().byKey(selected);
            if (holder.isPresent() && holder.get().value() instanceof TrainWorkbenchRecipe recipe
                && recipe.matches(itemHandler)) {
                currentRecipe = recipe;
            }
        }
        ItemStack preview = currentRecipe == null
            ? ItemStack.EMPTY
            : currentRecipe.getResultItem(level.registryAccess()).copy();
        // Set silently — onContentsChanged is fired but slot index is OUTPUT_SLOT so we won't recurse.
        itemHandler.setStackInSlot(OUTPUT_SLOT, preview);
    }

    /**
     * Consume one of each ingredient in the grid. Called by the output slot when the player takes the result.
     */
    public void consumeIngredients() {
        // Snapshot: extracting below re-triggers refreshRecipe, which can null the field mid-loop.
        TrainWorkbenchRecipe recipe = currentRecipe;
        if (recipe == null) return;
        for (int i = 0; i < GRID_SIZE; i++) {
            if (!recipe.ingredient(i).isEmpty()) {
                itemHandler.extractItem(i, recipe.count(i), false);
            }
        }
        // Re-evaluate; if grid still matches, output slot will be repopulated for the next craft.
        refreshRecipe();
    }

    @Nullable
    public TrainWorkbenchRecipe getCurrentRecipe() {
        return currentRecipe;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", itemHandler.serializeNBT(registries));
        if (selected != null) tag.putString("selected", selected.toString());
    }

    @Override
     protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
         super.loadAdditional(tag, registries);
         itemHandler.deserializeNBT(registries, tag.getCompound("inventory"));
         selected = tag.contains("selected") ? net.minecraft.resources.ResourceLocation.tryParse(tag.getString("selected")) : null;
        // The output preview is not real inventory: drop it; onLoad recomputes.
        itemHandler.setStackInSlot(OUTPUT_SLOT, ItemStack.EMPTY);
        currentRecipe = null;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        refreshRecipe();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.traincraft.train_workbench");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ContainerTrainWorkbench(containerId, playerInventory, this);
    }
}

/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.assemblytable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import traincraft.recipe.AssemblyTableRecipe;
import traincraft.blocks.TCBlocks;
import traincraft.tile.TCTiles;

public class TileAssemblyTable extends BlockEntity implements MenuProvider {

    public static final int CRAFTING_START = 0;
    public static final int CRAFTING_END = 9;
    public static final int STORAGE_START = 10;
    public static final int STORAGE_END = 17;
    public static final int OUTPUT_START = 18;
    public static final int OUTPUT_END = 25;
    public static final int INVENTORY_SIZE = 26;

    private final ItemStackHandler itemHandler = new ItemStackHandler(INVENTORY_SIZE) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (slot >= CRAFTING_START && slot <= CRAFTING_END) {
                checkForRecipe();
            }
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }
    };

    @Nullable
    private AssemblyTableRecipe currentRecipe;

    public TileAssemblyTable(BlockPos pos, BlockState state) {
        super(resolveType(state), pos, state);
    }

    private static BlockEntityType<?> resolveType(BlockState state) {
        if (state.getBlock() == TCBlocks.ASSEMBLY_TABLE_II.get()) {
            return TCTiles.ASSEMBLY_TABLE_II.get();
        }
        if (state.getBlock() == TCBlocks.ASSEMBLY_TABLE_III.get()) {
            return TCTiles.ASSEMBLY_TABLE_III.get();
        }
        return TCTiles.ASSEMBLY_TABLE_I.get();
    }

    public int getTier() {
        if (level != null) {
            BlockState state = level.getBlockState(worldPosition);
            if (state.getBlock() instanceof BlockAssemblyTable block) {
                return block.getTier();
            }
        }
        return 1;
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    private final net.neoforged.neoforge.items.wrapper.RangedWrapper automationHandler =
            new net.neoforged.neoforge.items.wrapper.RangedWrapper(itemHandler, 0, OUTPUT_START);

    /**
     * Automation view: crafting grid + storage only. Output slots hold a
     * non-real preview that must only leave via the GUI take path.
     */
    public net.neoforged.neoforge.items.IItemHandler getAutomationHandler() {
        return automationHandler;
    }

    @Nullable
    public AssemblyTableRecipe getCurrentRecipe() {
        return currentRecipe;
    }

     private boolean consuming = false;

     private void checkForRecipe() {
         if (level == null || consuming) return;

         for (int i = OUTPUT_START; i <= OUTPUT_END; i++) {
             itemHandler.setStackInSlot(i, ItemStack.EMPTY);
         }

         var recipeManager = level.getRecipeManager();
         for (var holder : recipeManager.getAllRecipesFor(traincraft.recipe.TCRecipes.ASSEMBLY_TABLE_TYPE.get())) {
             AssemblyTableRecipe recipe = holder.value();
             if (recipe.getTier() > getTier()) continue;

             boolean matches = true;
             for (int i = 0; i < 10; i++) {
                 var ingredient = recipe.getIngredient(i);
                 ItemStack stack = itemHandler.getStackInSlot(i);
                 if (!ingredient.test(stack)) {
                     matches = false;
                     break;
                 }
             }

             if (matches) {
                 currentRecipe = recipe;
                 ItemStack output = recipe.getResultItem(level.registryAccess());
                 itemHandler.setStackInSlot(OUTPUT_START, output.copy());
                 setChanged();
                 return;
             }
         }
         currentRecipe = null;
     }

         public void onItemCrafted() {
         AssemblyTableRecipe recipe = currentRecipe;
         if (recipe == null || level == null) return;

         // Re-validate against the live grid before consuming anything.
         for (int i = 0; i < 10; i++) {
             var ingredient = recipe.getIngredient(i);
             ItemStack stack = itemHandler.getStackInSlot(i);
             if (!ingredient.test(stack)
                     || itemHandler.extractItem(i, ingredient.count(), true).getCount() != ingredient.count()) {
                 return;
             }
         }

         consuming = true;
         try {
             for (int i = 0; i < 10; i++) {
                 var ingredient = recipe.getIngredient(i);
                 ItemStack extracted = itemHandler.extractItem(i, ingredient.count(), false);
                 if (extracted.getCount() != ingredient.count()) {
                     break;
                 }
             }
         } finally {
             consuming = false;
         }

         currentRecipe = null;
         checkForRecipe();
         setChanged();
     }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", itemHandler.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        itemHandler.deserializeNBT(registries, tag.getCompound("inventory"));
        // The output preview is not real inventory: drop it and recompute
        // from the grid so a reload can never yield a free take.
        for (int i = OUTPUT_START; i <= OUTPUT_END; i++) {
            itemHandler.setStackInSlot(i, ItemStack.EMPTY);
        }
        currentRecipe = null;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        checkForRecipe();
    }
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.traincraft.assembly_table_"
                + new String[] {"", "i", "ii", "iii"}[Math.max(1, Math.min(3, getTier()))]);
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ContainerAssemblyTable(containerId, playerInventory, this);
    }
}

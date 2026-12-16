/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.distillery;

 import net.minecraft.core.BlockPos;
 import net.minecraft.core.HolderLookup;
 import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
 import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import traincraft.recipe.DistilleryRecipe;

public class TileDistillery extends BlockEntity implements MenuProvider {

    public static final int INPUT_SLOT = 0;
    public static final int BURN_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;
    public static final int CONTAINER_INPUT_SLOT = 3;
    public static final int CONTAINER_OUTPUT_SLOT = 4;
    public static final int INVENTORY_SIZE = 5;
    public static final int FLUID_TANK_CAPACITY = 16000;

     private final ItemStackHandler itemHandler = createItemHandler();
     private final FluidTank fluidTank = new FluidTank(FLUID_TANK_CAPACITY) {
         @Override
         protected void onContentsChanged() {
             TileDistillery.this.setChanged();
         }
     };

    private int burnTime = 0;
     private int maxBurnTime = 0;
     private int recipeBurnTime = 0;
     private int maxRecipeBurnTime = 0;
     private ItemStack lastRecipeInput = ItemStack.EMPTY;
     private FluidStack lastTankFluid = FluidStack.EMPTY;
     private int lastTankAmount = 0;
     private @Nullable DistilleryRecipe cachedRecipe = null;
     private @Nullable DistilleryRecipe currentRecipe = null;
     private @Nullable String currentRecipeId = null;
     private boolean paysItemResult = false;

     private @Nullable String currentRecipeIdFor(DistilleryRecipe recipe) {
         if (level == null) return null;
         for (RecipeHolder<DistilleryRecipe> holder : level.getRecipeManager().getAllRecipesFor(DistilleryRecipe.Type.INSTANCE)) {
             if (holder.value() == recipe) return holder.id().toString();
         }
         return null;
     }

     private @Nullable DistilleryRecipe recipeForId(@Nullable String id) {
         if (level == null || id == null) return null;
         var key = net.minecraft.resources.ResourceLocation.tryParse(id);
         if (key == null) return null;
         var holder = level.getRecipeManager().byKey(key);
         if (holder.isPresent() && holder.get().value() instanceof DistilleryRecipe recipe) return recipe;
         return null;
     }

    public TileDistillery(BlockPos pos, BlockState state) {
        super(traincraft.tile.TCTiles.DISTILLERY.get(), pos, state);
    }

    private ItemStackHandler createItemHandler() {
        return new ItemStackHandler(INVENTORY_SIZE) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return switch (slot) {
                    case INPUT_SLOT -> true;
                     case BURN_SLOT -> stack.getBurnTime(null) > 0;
                    case OUTPUT_SLOT, CONTAINER_OUTPUT_SLOT -> false;
                    default -> true;
                };
            }
        };
    }

         public static void serverTick(Level level, BlockPos pos, BlockState state, TileDistillery entity) {
         if (entity.currentRecipe == null && entity.currentRecipeId != null) {
             entity.currentRecipe = entity.recipeForId(entity.currentRecipeId);
             if (entity.currentRecipe == null) {
                 entity.currentRecipeId = null;
                 entity.recipeBurnTime = entity.maxRecipeBurnTime = 0;
                 entity.paysItemResult = false;
             }
         }
         boolean busy = entity.burnTime > 0 || entity.recipeBurnTime > 0;
         if (entity.burnTime > 0) {
             entity.burnTime--;
             if (entity.burnTime <= 0) {
                 entity.burnTime = entity.maxBurnTime = 0;
             }
         }

         if (entity.recipeBurnTime > 0 && entity.burnTime > 0) {
             entity.recipeBurnTime--;
             if (entity.recipeBurnTime <= 0 && entity.completeRecipe()) {
                 entity.recipeBurnTime = entity.maxRecipeBurnTime = 0;
                 if (state.getValue(BlockDistillery.ACTIVE)) {
                     level.setBlock(pos, state.setValue(BlockDistillery.ACTIVE, false), 3);
                 }
             }
         }

         if (entity.burnTime <= 0 && (entity.recipeBurnTime > 0 || entity.hasPendingRecipe())) {
             entity.tryConsumeFuel();
         }

         if (entity.burnTime > 0 && entity.recipeBurnTime <= 0) {
             entity.tryStartRecipe();
         }

         // Never drain the reserved fluid while a recipe is burning or blocked in retry.
         if (entity.currentRecipe == null && entity.recipeBurnTime <= 0) {
             entity.tryFillContainer();
         }

         // Idle machines skip the save entirely; the completion tick still persists final state.
         if (busy || entity.burnTime > 0 || entity.recipeBurnTime > 0) {
             entity.setChanged();
         }
     }

     private boolean hasPendingRecipe() {
         if (level == null) return false;
         ItemStack input = itemHandler.getStackInSlot(INPUT_SLOT);
         FluidStack tankFluid = fluidTank.getFluid();
         if (input.isEmpty() && tankFluid.isEmpty()) return false;
         if (!ItemStack.isSameItemSameComponents(input, lastRecipeInput)
                 || input.getCount() != lastRecipeInput.getCount()
                 || tankFluid.getFluid() != lastTankFluid.getFluid()
                 || tankFluid.getAmount() != lastTankAmount) {
             lastRecipeInput = input.copy();
             lastTankFluid = tankFluid.copy();
             lastTankAmount = tankFluid.getAmount();
             cachedRecipe = findRecipe(input, tankFluid);
         }
         return cachedRecipe != null;
     }

    private void tryConsumeFuel() {
        ItemStack burnStack = itemHandler.getStackInSlot(BURN_SLOT);
        if (!burnStack.isEmpty()) {
            int fuelTime = burnStack.getBurnTime(null);
            if (fuelTime > 0) {
                this.burnTime = fuelTime;
                this.maxBurnTime = fuelTime;
                burnStack.shrink(1);
                itemHandler.setStackInSlot(BURN_SLOT, burnStack);
                setChanged();
            }
        }
    }

     private void tryStartRecipe() {
         if (level == null) return;
         ItemStack input = itemHandler.getStackInSlot(INPUT_SLOT);
         FluidStack tankFluid = fluidTank.getFluid();
         if (input.isEmpty() && tankFluid.isEmpty()) return;
         if (!ItemStack.isSameItemSameComponents(input, lastRecipeInput)
                 || input.getCount() != lastRecipeInput.getCount()
                 || tankFluid.getFluid() != lastTankFluid.getFluid()
                 || tankFluid.getAmount() != lastTankAmount) {
             lastRecipeInput = input.copy();
             lastTankFluid = tankFluid.copy();
             lastTankAmount = tankFluid.getAmount();
             cachedRecipe = findRecipe(input, tankFluid);
         }
         DistilleryRecipe recipe = cachedRecipe;
         if (recipe == null || !recipe.matches(input, tankFluid, level)) return;
         if (recipe.needsItem() && input.isEmpty()) return;
         // Reserve item inputs now; fluid drains and all outputs pay at completion.
         if (recipe.needsItem()) {
             input.shrink(recipe.getInputAmount());
             itemHandler.setStackInSlot(INPUT_SLOT, input);
         }
         this.currentRecipe = recipe;
         int chance = recipe.getByproductChance();
         this.paysItemResult = chance > 0 && level.random.nextInt(chance) == 0;
         this.currentRecipeId = currentRecipeIdFor(recipe);
         this.recipeBurnTime = recipe.getBurnTime();
         this.maxRecipeBurnTime = recipe.getBurnTime();
         if (!getBlockState().getValue(BlockDistillery.ACTIVE)) {
             level.setBlock(worldPosition, getBlockState().setValue(BlockDistillery.ACTIVE, true), 3);
         }
         setChanged();
     }

    /**
     * Pays out the reserved recipe. Returns false when output space is blocked, in which case
     * the caller retries shortly instead of voiding the reserved inputs.
     */
     private boolean completeRecipe() {
         DistilleryRecipe recipe = currentRecipe;
         currentRecipe = null;
         currentRecipeId = null;
         if (recipe == null || level == null) return true;
         // Single tank: verify the input survives AND the output fits the
         // post-drain tank before moving anything, so retries never void fluid.
         // Refining therefore runs in exact input-amount batches (250 mB diesel).
         FluidStack fluidInput = recipe.getFluidInput();
         FluidStack tankNow = fluidTank.getFluid();
         int need = (fluidInput == null || fluidInput.isEmpty()) ? 0 : fluidInput.getAmount();
         boolean inputOk = need == 0 || (!tankNow.isEmpty() && tankNow.getFluid() == fluidInput.getFluid()
                 && tankNow.getAmount() >= need);
         int afterDrain = tankNow.getAmount() - (need == 0 ? 0 : need);
         FluidStack fluidOutput = recipe.getFluidOutput();
         boolean outputFits = fluidOutput == null || fluidOutput.isEmpty()
                 || (afterDrain == 0 && fluidOutput.getAmount() <= fluidTank.getCapacity())
                 || (afterDrain > 0 && tankNow.getFluid() == fluidOutput.getFluid()
                         && afterDrain + fluidOutput.getAmount() <= fluidTank.getCapacity());
         ItemStack output = recipe.getResultItem(level.registryAccess());
         boolean paysItem = paysItemResult && !output.isEmpty();
         ItemStack currentOutput = itemHandler.getStackInSlot(OUTPUT_SLOT);
         boolean itemBlocked = paysItem && (!currentOutput.isEmpty()
                 && !ItemStack.isSameItemSameComponents(currentOutput, output)
                 || currentOutput.getCount() + output.getCount() > Math.min(currentOutput.isEmpty() ? output.getMaxStackSize() : currentOutput.getMaxStackSize(), output.getMaxStackSize()));
         if (!inputOk || !outputFits || itemBlocked) {
             return retry(recipe);
         }
         if (need > 0) {
             FluidStack drained = fluidTank.drain(need, IFluidHandler.FluidAction.EXECUTE);
             if (drained.getAmount() != need) {
                 return retry(recipe);
             }
         }
         if (paysItem) {
             paysItemResult = false;
             if (currentOutput.isEmpty()) {
                 itemHandler.setStackInSlot(OUTPUT_SLOT, output.copy());
             } else {
                 currentOutput.grow(output.getCount());
             }
         }
         if (fluidOutput != null && !fluidOutput.isEmpty()) {
             int filled = fluidTank.fill(fluidOutput, IFluidHandler.FluidAction.EXECUTE);
             if (filled != fluidOutput.getAmount()) {
                 return retry(recipe);
             }
         }
         setChanged();
         return true;
     }

     private boolean retry(DistilleryRecipe recipe) {
         currentRecipe = recipe;
         currentRecipeId = currentRecipeIdFor(recipe);
         recipeBurnTime = 20;
         return false;
     }

    private @Nullable DistilleryRecipe findRecipe(ItemStack input, FluidStack tank) {
        for (RecipeHolder<DistilleryRecipe> holder : level.getRecipeManager().getAllRecipesFor(DistilleryRecipe.Type.INSTANCE)) {
            if (holder.value().matches(input, tank, level)) return holder.value();
        }
        return null;
    }

    /**
     * Move fluid out of the tank into the container slot.
     * <p>
     * Supports canisters plus any fluid container (buckets, tanks, ...) through the fluid
     * handler API, for whatever fluid the tank currently holds.
     * The result is placed in {@link #CONTAINER_OUTPUT_SLOT}, leaving the input slot empty.
     */
    private void tryFillContainer() {
        if (fluidTank.isEmpty()) return;
        ItemStack input = itemHandler.getStackInSlot(CONTAINER_INPUT_SLOT);
        if (input.isEmpty()) return;
        ItemStack outputSlot = itemHandler.getStackInSlot(CONTAINER_OUTPUT_SLOT);

        // Canister handling.
        if (input.getItem() instanceof traincraft.items.ItemCanister) {
            // Either move the existing canister forward (single-item slot) or copy it after filling.
            // Only fill if the output slot is empty so we don't lose work-in-progress canisters.
            if (!outputSlot.isEmpty()) return;
            ItemStack toFill = input.copy();
            int filled = traincraft.items.ItemCanister.fill(toFill, fluidTank.getFluid(),
                Math.min(fluidTank.getFluidAmount(), 1000));
            if (filled <= 0) return;
            fluidTank.drain(filled, IFluidHandler.FluidAction.EXECUTE);
            input.shrink(1);
            itemHandler.setStackInSlot(CONTAINER_INPUT_SLOT, input);
            itemHandler.setStackInSlot(CONTAINER_OUTPUT_SLOT, toFill);
            setChanged();
            return;
        }

         // Any fluid container: fill from the tank via the fluid handler API.
         var capability = net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(input);
         if (capability.isPresent() && outputSlot.isEmpty()) {
             var container = capability.get();
             int simulated = container.fill(fluidTank.getFluid(), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE);
             if (simulated > 0) {
                 int executed = container.fill(fluidTank.getFluid(), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                 if (executed <= 0) return;
                 ItemStack filledContainer = container.getContainer();
                 fluidTank.drain(executed, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                 input.shrink(1);
                 itemHandler.setStackInSlot(CONTAINER_INPUT_SLOT, input);
                 itemHandler.setStackInSlot(CONTAINER_OUTPUT_SLOT, filledContainer);
                 setChanged();
             }
         }
     }

     @Override
     protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
         super.saveAdditional(tag, registries);
         tag.put("inventory", itemHandler.serializeNBT(registries));
         tag.put("fluidTank", fluidTank.writeToNBT(registries, new CompoundTag()));
         tag.putInt("burnTime", burnTime);
         tag.putInt("maxBurnTime", maxBurnTime);
         tag.putInt("recipeBurnTime", recipeBurnTime);
         tag.putInt("maxRecipeBurnTime", maxRecipeBurnTime);
         if (currentRecipeId != null) tag.putString("currentRecipe", currentRecipeId);
         tag.putBoolean("paysItem", paysItemResult);
     }

     @Override
     protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
         super.loadAdditional(tag, registries);
         itemHandler.deserializeNBT(registries, tag.getCompound("inventory"));
         fluidTank.readFromNBT(registries, tag.getCompound("fluidTank"));
         burnTime = tag.getInt("burnTime");
         maxBurnTime = tag.getInt("maxBurnTime");
         recipeBurnTime = tag.getInt("recipeBurnTime");
         maxRecipeBurnTime = tag.getInt("maxRecipeBurnTime");
         currentRecipeId = tag.contains("currentRecipe") ? tag.getString("currentRecipe") : null;
         paysItemResult = tag.getBoolean("paysItem");
         currentRecipe = recipeForId(currentRecipeId);
         if (recipeBurnTime > 0 && currentRecipe == null) {
             recipeBurnTime = maxRecipeBurnTime = 0;
             paysItemResult = false;
             currentRecipeId = null;
         }
     }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.traincraft.distillery");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ContainerDistillery(containerId, playerInventory, this);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public FluidTank getFluidTank() {
        return fluidTank;
    }

    public int getBurnTime() { return burnTime; }
    public int getMaxBurnTime() { return maxBurnTime; }
    public int getRecipeBurnTime() { return recipeBurnTime; }
    public int getMaxRecipeBurnTime() { return maxRecipeBurnTime; }
}

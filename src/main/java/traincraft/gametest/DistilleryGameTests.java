/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import traincraft.blocks.TCBlocks;
import traincraft.blocks.distillery.TileDistillery;
import traincraft.items.ItemCanister;
import traincraft.items.TCItems;
import traincraft.liquids.TCLiquids;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import traincraft.recipe.AssemblyTableRecipe;
import traincraft.recipe.DistilleryRecipe;
import traincraft.recipe.TCRecipes;
import traincraft.recipe.TrainWorkbenchRecipe;

public class DistilleryGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    private static TileDistillery place(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        helper.setBlock(new BlockPos(2, 1, 2), TCBlocks.DISTILLERY.get());
        return helper.getBlockEntity(new BlockPos(2, 1, 2));
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 1000, required = true)
    public static void dieselFirst(GameTestHelper helper) {
        TileDistillery be = place(helper);
        if (be == null) {
            helper.fail("distillery block entity missing");
            return;
        }
        be.getItemHandler().insertItem(TileDistillery.INPUT_SLOT, new ItemStack(TCItems.OIL_SAND.get(), 2), false);
        be.getItemHandler().insertItem(TileDistillery.BURN_SLOT, new ItemStack(Items.COAL, 4), false);
        helper.succeedWhen(() -> {
            boolean enough = be.getFluidTank().getFluidAmount() >= 250;
            boolean right = be.getFluidTank().getFluid().getFluid() == TCLiquids.DIESEL.get();
            if (!enough || !right) {
                helper.fail("distillery has not produced diesel yet");
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 1000, required = true)
    public static void refinedSecond(GameTestHelper helper) {
        TileDistillery be = place(helper);
        if (be == null) {
            helper.fail("distillery block entity missing");
            return;
        }
        be.getFluidTank().fill(new FluidStack(TCLiquids.DIESEL.get(), 250),
            IFluidHandler.FluidAction.EXECUTE);
        be.getItemHandler().insertItem(TileDistillery.BURN_SLOT, new ItemStack(Items.COAL, 4), false);
        helper.succeedWhen(() -> {
            boolean enough = be.getFluidTank().getFluidAmount() >= 250;
            boolean right = be.getFluidTank().getFluid().getFluid() == TCLiquids.REFINED_FUEL.get();
            if (!enough || !right) {
                helper.fail("distillery has not refined diesel yet");
            }
        });
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void fillsContainer(GameTestHelper helper) {
        TileDistillery be = place(helper);
        if (be == null) {
            helper.fail("distillery block entity missing");
            return;
        }
        be.getFluidTank().fill(new FluidStack(TCLiquids.REFINED_FUEL.get(), 2000),
            IFluidHandler.FluidAction.EXECUTE);
        be.getItemHandler().insertItem(TileDistillery.CONTAINER_INPUT_SLOT,
            new ItemStack(TCItems.CANISTER.get()), false);
        helper.succeedWhen(() -> {
            ItemStack out = be.getItemHandler().getStackInSlot(TileDistillery.CONTAINER_OUTPUT_SLOT);
            if (out.isEmpty() || ItemCanister.getStored(out).getAmount() <= 0) {
                helper.fail("container not filled from tank yet");
            }
        });
    }

    // Regression: joining a world encodes every recipe for the client sync
    // packet; a null fluid stack in DistilleryRecipe's codec NPE'd there
    // (5.1.4 and earlier). Round-trip all three recipe types through their
    // stream codecs so that failure mode is covered server-side.
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void recipesRoundTrip(GameTestHelper helper) {
        var level = helper.getLevel();
        var manager = level.getRecipeManager();
        for (var holder : manager.getAllRecipesFor(TCRecipes.DISTILLERY_TYPE.get())) {
            DistilleryRecipe recipe = holder.value();
            var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
            try {
                DistilleryRecipe.Serializer.INSTANCE.streamCodec().encode(buf, recipe);
                buf.readerIndex(0);
                DistilleryRecipe decoded = DistilleryRecipe.Serializer.INSTANCE.streamCodec().decode(buf);
                if (!ItemStack.isSameItemSameComponents(decoded.getResultItem(level.registryAccess()), recipe.getResultItem(level.registryAccess()))
                        || decoded.getBurnTime() != recipe.getBurnTime()
                        || (recipe.getFluidInput() == null) != (decoded.getFluidInput() == null)
                        || (recipe.getFluidOutput() == null) != (decoded.getFluidOutput() == null)) {
                    helper.fail("distillery recipe " + holder.id() + " round-trip mismatch");
                    return;
                }
            } catch (RuntimeException e) {
                helper.fail("distillery recipe " + holder.id() + " codec failed: " + e);
                return;
            } finally {
                buf.release();
            }
        }
        for (var holder : manager.getAllRecipesFor(TCRecipes.ASSEMBLY_TABLE_TYPE.get())) {
            AssemblyTableRecipe recipe = holder.value();
            var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
            try {
                AssemblyTableRecipe.Serializer.INSTANCE.streamCodec().encode(buf, recipe);
                buf.readerIndex(0);
                if (AssemblyTableRecipe.Serializer.INSTANCE.streamCodec().decode(buf) == null) {
                    helper.fail("assembly recipe " + holder.id() + " decoded null");
                    return;
                }
            } catch (RuntimeException e) {
                helper.fail("assembly recipe " + holder.id() + " codec failed: " + e);
                return;
            } finally {
                buf.release();
            }
        }
        for (var holder : manager.getAllRecipesFor(TCRecipes.TRAIN_WORKBENCH_TYPE.get())) {
            TrainWorkbenchRecipe recipe = holder.value();
            var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
            try {
                TrainWorkbenchRecipe.Serializer.INSTANCE.streamCodec().encode(buf, recipe);
                buf.readerIndex(0);
                if (TrainWorkbenchRecipe.Serializer.INSTANCE.streamCodec().decode(buf) == null) {
                    helper.fail("workbench recipe " + holder.id() + " decoded null");
                    return;
                }
            } catch (RuntimeException e) {
                helper.fail("workbench recipe " + holder.id() + " codec failed: " + e);
                return;
            } finally {
                buf.release();
            }
        }
        helper.succeed();
    }
}

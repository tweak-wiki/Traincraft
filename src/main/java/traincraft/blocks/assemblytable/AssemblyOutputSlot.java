/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.blocks.assemblytable;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import net.neoforged.neoforge.items.IItemHandler;

public class AssemblyOutputSlot extends SlotItemHandler {

    private final Runnable onCrafted;

    public AssemblyOutputSlot(IItemHandler handler, int index, int x, int y, Runnable onCrafted) {
        super(handler, index, x, y);
        this.onCrafted = onCrafted;
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        traincraft.advancement.TCAdvancements.fire(player, stack);
        onCrafted.run();
        super.onTake(player, stack);
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }
}

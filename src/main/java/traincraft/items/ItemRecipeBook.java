/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import traincraft.data.TCDataComponents;
import traincraft.gui.ContainerRecipeBook;

import java.util.List;

/** Right-click opens the workbench recipe browser. Tooltip text is verbatim. */
public class ItemRecipeBook extends Item {

    public ItemRecipeBook() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(held);
        }
        player.openMenu(new SimpleMenuProvider(
            (containerId, playerInventory, p) -> new ContainerRecipeBook(containerId, playerInventory),
            Component.translatable("screen.traincraft.recipe_book")));
        return InteractionResultHolder.success(held);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.literal("§7Contains everything"));
        tooltip.add(Component.literal("§7you should know"));
        tooltip.add(Component.literal("§7about Traincraft."));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    /** Last-viewed page, persisted on the stack like upstream's NBT. */
    public static int getPage(ItemStack stack) {
        Integer page = stack.get(TCDataComponents.BOOK_PAGE.get());
        return page == null ? 0 : Math.max(0, page);
    }

    /** Must be applied to the server-side stack (e.g. via a C2S packet from the screen); mutating the client's local copy is never synced back. */
    public static void setPage(ItemStack stack, int page) {
        stack.set(TCDataComponents.BOOK_PAGE.get(), Math.max(0, page));
    }
}

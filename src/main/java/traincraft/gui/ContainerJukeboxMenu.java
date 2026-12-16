/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import traincraft.api.AbstractRollingStock;
import traincraft.network.TCMenus;

/** Jukebox menu: no slots (URL only), but the screen needs a bound menu. */
public class ContainerJukeboxMenu extends AbstractContainerMenu {

    protected final AbstractRollingStock<?> stock;

    public ContainerJukeboxMenu(MenuType<ContainerJukeboxMenu> type, int containerId,
                                Inventory playerInventory, AbstractRollingStock<?> stock) {
        super(type, containerId);
        this.stock = stock;
    }

    public ContainerJukeboxMenu(int containerId, Inventory playerInventory,
                                AbstractRollingStock<?> stock) {
        this(TCMenus.JUKEBOX_MENU.get(), containerId, playerInventory, stock);
    }

    public AbstractRollingStock<?> stock() {
        return this.stock;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.stock != null && this.stock.isAlive()
                && this.stock.canPlayerOpenGuiOrContainer(player);
    }
}

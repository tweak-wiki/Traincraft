/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

/** Fuel + cargo surface shared by the zeppelin and digger menus. */
public interface FlyerInventory {

    net.neoforged.neoforge.items.ItemStackHandler flyerInventory();

    int flyerFuel();
}

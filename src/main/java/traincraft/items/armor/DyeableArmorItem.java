/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items.armor;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * An armor item that can be dyed using dyes in the game.
 * Extends ArmorItem to provide standard armor functionality
 * while implementing IDyeableArmorItem for color customization.
 */
public class DyeableArmorItem extends ArmorItem implements IDyeableArmorItem {

    /**
     * Default constructor for creating a dyeable armor item.
     *
     * @param material the armor material
     * @param type    the armor type (helmet, chestplate, leggings, or boots)
     * @param properties item properties
     */
    public DyeableArmorItem(net.minecraft.core.Holder<ArmorMaterial> material, ArmorItem.Type type, Item.Properties properties) {
        super(material, type, properties);
    }

    @Override
    public int getColor(ItemStack stack) {
        Integer typed = stack.get(traincraft.data.TCDataComponents.DYE_COLOR.get());
        return typed != null ? typed : getDefaultColor();
    }

    @Override
    public boolean hasCustomColor(ItemStack stack) {
        return getColor(stack) != getDefaultColor();
    }

    @Override
    public void clearColor(ItemStack stack) {
        stack.remove(traincraft.data.TCDataComponents.DYE_COLOR.get());
        IDyeableArmorItem.stripLegacyColor(stack);
    }

    /**
     * Gets the default color for new armor (used when displaying in inventory).
     * Subclasses can override this to provide different default colors.
     *
     * @return the default RGB color value
     */
    protected int getDefaultColor() {
        return DEFAULT_COLOR;
    }

    /**
     * Creates a stack of an already-registered dyeable armor item with a specific default color.
     * The item must be a registered instance (e.g. from {@code TCArmor}); wrapping a brand-new
     * item would produce a stack that can never be serialized or matched by the registry.
     *
     * @param item         the registered dyeable armor item
     * @param defaultColor the default color to apply
     * @return a new ItemStack with the default color set
     */
    public static ItemStack createWithDefaultColor(DyeableArmorItem item, int defaultColor) {
        ItemStack stack = new ItemStack(item);
        item.setColor(stack, defaultColor);
        return stack;
    }
}
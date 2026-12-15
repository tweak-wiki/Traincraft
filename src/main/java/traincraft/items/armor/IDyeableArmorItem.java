/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items.armor;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.ItemStack;

/**
 * Interface for armor items that can be dyed.
 * Provides methods to get and set the armor's dye color.
 */
public interface IDyeableArmorItem {

    /**
     * The NBT key used to store the armor color.
     */
    String COLOR_TAG = "display";

    /**
     * The NBT key for the color value within the display tag.
     */
    String COLOR_KEY = "color";

    /**
     * Default color (white) when no dye has been applied.
     */
    int DEFAULT_COLOR = 0xFFFFFF;

    /**
     * Gets the RGB color of this armor item.
     *
     * @param stack the armor item stack
     * @return the RGB color value, or DEFAULT_COLOR if not set
     */
    default int getColor(ItemStack stack) {
        Integer typed = stack.get(traincraft.data.TCDataComponents.DYE_COLOR.get());
        if (typed != null) return typed;
        // Legacy fallback: pre-typed CUSTOM_DATA display tag.
        CustomData customData = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag nbt = customData.copyTag();
            if (nbt.contains(COLOR_TAG, 10)) {
                CompoundTag display = nbt.getCompound(COLOR_TAG);
                if (display.contains(COLOR_KEY, 3)) {
                    return display.getInt(COLOR_KEY);
                }
            }
        }
        return DEFAULT_COLOR;
    }

    /**
     * Sets the RGB color of this armor item.
     *
     * @param stack the armor item stack
     * @param color the RGB color value to set
     */
    default void setColor(ItemStack stack, int color) {
        stack.set(traincraft.data.TCDataComponents.DYE_COLOR.get(), color);
        // Strip the legacy keys so old and new never disagree.
        stack.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> {
            CompoundTag nbt = data.copyTag();
            nbt.remove(COLOR_TAG);
            return CustomData.of(nbt);
        });
    }

    /**
     * Checks if this armor item has a custom color applied.
     *
     * @param stack the armor item stack
     * @return true if a custom color is applied (not default white)
     */
    default boolean hasCustomColor(ItemStack stack) {
        return getColor(stack) != DEFAULT_COLOR;
    }

    /**
     * Removes the custom color from this armor item,
     * resetting it to the default color.
     *
     * @param stack the armor item stack
     */
    default void clearColor(ItemStack stack) {
        setColor(stack, DEFAULT_COLOR);
    }
}
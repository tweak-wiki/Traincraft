/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import traincraft.Traincraft;

/** Tank wagon with a fluid gauge tinted by the contained fluid. */
public class LiquidScreen extends AbstractContainerScreen<ContainerLiquidMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Traincraft.MOD_ID, "textures/gui/gui_liquid.png");

    public LiquidScreen(ContainerLiquidMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        int capacity = this.menu.fluidCapacity();
        int amount = this.menu.fluidAmount();
        if (capacity > 0 && amount > 0) {
            Fluid fluid = BuiltInRegistries.FLUID.byId(this.menu.fluidId());
            int color = fluid == null ? 0xFFFFFFFF
                    : 0xFF000000 | IClientFluidTypeExtensions.of(fluid).getTintColor();
            int height = (int) Math.clamp((long) amount * 50 / capacity, 1L, 50L);
            graphics.fill(this.leftPos + 58, this.topPos + 67 - height,
                    this.leftPos + 122, this.topPos + 67, color);
        }
        graphics.blit(TEXTURE, this.leftPos + 58, this.topPos + 17, 72, 167, 64, 50);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}

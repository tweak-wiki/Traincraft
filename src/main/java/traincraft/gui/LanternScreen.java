/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import traincraft.network.LanternColorPayload;

/** Hex color editor for signal lamps: text field + Done/Cancel, as upstream. */
public class LanternScreen extends Screen {

    private final BlockPos lantern;
    private final String initial;
    private EditBox field;
    private Button done;

    public LanternScreen(BlockPos lantern, String initial) {
        super(Component.translatable("screen.traincraft.lantern"));
        this.lantern = lantern;
        this.initial = initial;
    }

    @Override
    protected void init() {
        this.field = new EditBox(this.font, this.width / 2 - 100, 60, 200, 20,
                Component.translatable("screen.traincraft.lantern.color"));
        this.field.setMaxLength(32);
        this.field.setValue(this.initial);
        this.field.setFocused(true);
        this.addRenderableWidget(this.field);
        this.done = this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> {
            try {
                int color = Integer.parseInt(this.field.getValue().replaceFirst("^#", ""), 16);
                PacketDistributor.sendToServer(new LanternColorPayload(this.lantern, color));
            } catch (NumberFormatException e) {
                // Invalid hex: close without writing, as upstream's Cancel path.
            }
            onClose();
        }).bounds(this.width / 2 - 100, this.height / 4 + 108, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose())
                .bounds(this.width / 2 - 100, this.height / 4 + 132, 200, 20).build());
        updateDone();
    }

    @Override
    public void tick() {
        super.tick();
        updateDone();
    }

    private void updateDone() {
        this.done.active = !this.field.getValue().trim().isEmpty();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}

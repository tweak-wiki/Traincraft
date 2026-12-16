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
        this.field.setMaxLength(7);
        this.field.setValue(this.initial);
        this.field.setFocused(true);
        this.addRenderableWidget(this.field);
        this.done = this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> {
            Integer color = parseColor(LanternScreen.this.field.getValue());
            if (color == null) {
                return; // keep the screen open instead of silently discarding the edit
            }
            PacketDistributor.sendToServer(new LanternColorPayload(LanternScreen.this.lantern, color));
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
        this.done.active = parseColor(this.field.getValue()) != null;
    }

    private static Integer parseColor(String text) {
        String hex = text.trim().replaceFirst("^#", "");
        return hex.matches("[0-9a-fA-F]{6}") ? Integer.parseInt(hex, 16) : null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}

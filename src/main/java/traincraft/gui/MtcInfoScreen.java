/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import traincraft.api.AbstractRollingStock;
import traincraft.network.MtcInfoPayload;

/** Train MTC setup: id, level, destination (upstream GuiMTCInfo). */
public class MtcInfoScreen extends Screen {

    private final int entityId;
    private EditBox levelField;
    private EditBox idField;
    private EditBox destinationField;

    public MtcInfoScreen(int entityId) {
        super(Component.literal("Minecraft Train Control Setup"));
        this.entityId = entityId;
    }

    private AbstractRollingStock<?> stock() {
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getEntity(this.entityId)
                instanceof AbstractRollingStock<?> stock ? stock : null;
    }

    @Override
    protected void init() {
        AbstractRollingStock<?> stock = stock();
        String level = stock == null ? "0" : stock.getTrainLevel();
        String id = stock == null ? "" : stock.getTrainID();
        String destination = stock == null ? "" : stock.getDestination();
        int cx = this.width / 2;
        int cy = this.height / 2;
        this.idField = new EditBox(this.font, cx - 5, cy - 17, 80, 15,
                Component.translatable("screen.traincraft.mtc.id"));
        this.idField.setMaxLength(64);
        this.idField.setValue(id);
        this.addRenderableWidget(this.idField);
        this.levelField = new EditBox(this.font, cx - 5, cy - 1, 15, 10,
                Component.translatable("screen.traincraft.mtc.level"));
        this.levelField.setMaxLength(8);
        this.levelField.setValue(level);
        this.addRenderableWidget(this.levelField);
        this.destinationField = new EditBox(this.font, cx - 5, cy + 20, 80, 15,
                Component.translatable("screen.traincraft.mtc.destination"));
        this.destinationField.setMaxLength(64);
        this.destinationField.setValue(destination);
        this.addRenderableWidget(this.destinationField);
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            PacketDistributor.sendToServer(new MtcInfoPayload(this.entityId,
                    this.destinationField.getValue(),
                    this.levelField.getValue(), this.idField.getValue()));
            onClose();
        }).bounds(cx - 100, cy + 68, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        int cy = this.height / 2;
        graphics.drawCenteredString(this.font, "Minecraft Train Control Setup", cx, 40, 0xFFFFFFFF);
        graphics.drawString(this.font, "Train ID: ", cx - 70, cy - 17, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Train Level: ", cx - 70, cy + 3, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Destination: ", cx - 70, cy + 23, 0xFFFFFFFF, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

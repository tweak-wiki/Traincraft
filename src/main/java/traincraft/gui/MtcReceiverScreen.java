/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import traincraft.tile.TileInfoGrabberMTC;

/** MTC sensor readout (upstream lua getters as labels). */
public class MtcReceiverScreen extends MtcTileScreen {
    private boolean activated;
    /** Pending toggle value; survives init() on resize. Null until first read. */
    private Boolean pendingActivated;

    public MtcReceiverScreen(BlockPos tile) {
        super(Component.literal("MTC Receiver"), tile);
    }

    private TileInfoGrabberMTC tile() {
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getBlockEntity(this.tile)
                instanceof TileInfoGrabberMTC tile ? tile : null;
    }

    @Override
    protected void init() {
        if (this.pendingActivated == null) {
            TileInfoGrabberMTC tile = tile();
            this.pendingActivated = tile != null && tile.isActivated();
        }
        this.activated = this.pendingActivated;
        int cx = this.width / 2;
        toggle("Activated", cx - 100, 150, 96, this.activated,
                on -> this.pendingActivated = (this.activated = on));
        this.addRenderableWidget(Button.builder(Component.literal("Okay"), button -> {
            if (tile() == null) {
                onClose();
                return;
            }
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("activated", this.activated);
            send(tag);
        }).bounds(cx + 4, 150, 96, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        TileInfoGrabberMTC tile = tile();
        int cx = this.width / 2;
        graphics.drawCenteredString(this.font, "MTC Receiver", cx, 40, 0xFFFFFFFF);
        graphics.drawString(this.font, "Train over sensor: "
                + (tile != null && tile.isTrainOverSensor()), cx - 100, 70, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Level: " + (tile == null ? "-" : tile.getTrainLevel()),
                cx - 100, 86, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "ID: " + (tile == null ? "-" : tile.getTrainID()),
                cx - 100, 102, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Name: " + (tile == null ? "-" : tile.getTrainName()),
                cx - 100, 118, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Type: " + (tile == null ? "-" : tile.getTrainType()),
                cx - 100, 134, 0xFFFFFFFF, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}

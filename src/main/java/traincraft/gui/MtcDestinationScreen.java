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
import traincraft.tile.TileInfoGrabberDestination;

/** Destination sensor readout (upstream lua getters as labels). */
public class MtcDestinationScreen extends MtcTileScreen {

    private boolean activated;

    public MtcDestinationScreen(BlockPos tile) {
        super(Component.literal("Destination Receiver"), tile);
    }

    private TileInfoGrabberDestination tile() {
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getBlockEntity(this.tile)
                instanceof TileInfoGrabberDestination tile ? tile : null;
    }

    @Override
    protected void init() {
        TileInfoGrabberDestination tile = tile();
        this.activated = tile != null && tile.isActivated();
        int cx = this.width / 2;
        toggle("Activated", cx - 100, 118, 96, this.activated, on -> this.activated = on);
        this.addRenderableWidget(Button.builder(Component.literal("Okay"), button -> {
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("activated", this.activated);
            send(tag);
        }).bounds(cx + 4, 118, 96, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        TileInfoGrabberDestination tile = tile();
        int cx = this.width / 2;
        graphics.drawCenteredString(this.font, "Destination Receiver", cx, 40, 0xFFFFFFFF);
        graphics.drawString(this.font, "Train over sensor: "
                + (tile != null && tile.isTrainThere()), cx - 100, 70, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Destination: "
                + (tile == null ? "-" : tile.getTrainDestination()),
                cx - 100, 86, 0xFFFFFFFF, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}

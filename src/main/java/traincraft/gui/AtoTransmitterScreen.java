/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import traincraft.tile.TileATOTransmitterStopPoint;

/** ATO stop-point setup (upstream lua setters as fields). */
public class AtoTransmitterScreen extends MtcTileScreen {

    private EditBox stopX;
    private EditBox stopY;
    private EditBox stopZ;
    private boolean activated;

    public AtoTransmitterScreen(BlockPos tile) {
        super(Component.literal("ATO Stop Transmitter Setup"), tile);
    }

    private TileATOTransmitterStopPoint tile() {
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getBlockEntity(this.tile)
                instanceof TileATOTransmitterStopPoint tile ? tile : null;
    }

    @Override
    protected void init() {
        TileATOTransmitterStopPoint tile = tile();
        this.activated = tile != null && tile.isActivated();
        int cx = this.width / 2;
        this.stopX = field(Component.literal("X"), cx + 10, 89, 80,
                Double.toString(tile == null ? 0 : tile.getStopX()), 16);
        this.stopY = field(Component.literal("Y"), cx + 10, 113, 80,
                Double.toString(tile == null ? 0 : tile.getStopY()), 16);
        this.stopZ = field(Component.literal("Z"), cx + 10, 137, 80,
                Double.toString(tile == null ? 0 : tile.getStopZ()), 16);
        toggle("Activated", cx - 100, 162, 200, this.activated, on -> this.activated = on);
        this.addRenderableWidget(Button.builder(Component.literal("Okay"), button -> {
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("activated", this.activated);
            tag.putDouble("stopX", parseDouble(this.stopX.getValue(), 0));
            tag.putDouble("stopY", parseDouble(this.stopY.getValue(), 0));
            tag.putDouble("stopZ", parseDouble(this.stopZ.getValue(), 0));
            send(tag);
        }).bounds(cx - 100, 186, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        graphics.drawCenteredString(this.font, "ATO Stop Transmitter Setup", cx, 40, 0xFFFFFFFF);
        graphics.drawString(this.font, "Stop X: ", cx - 90, 90, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Stop Y: ", cx - 90, 114, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Stop Z: ", cx - 90, 138, 0xFFFFFFFF, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}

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
        // init() re-runs on resize (widgets cleared): capture in-progress edits first.
        boolean firstOpen = this.stopX == null;
        String draftX = firstOpen ? null : this.stopX.getValue();
        String draftY = firstOpen ? null : this.stopY.getValue();
        String draftZ = firstOpen ? null : this.stopZ.getValue();
        TileATOTransmitterStopPoint tile = tile();
        boolean seeded = tile != null && tile.isActivated();
        if (firstOpen) {
            this.activated = seeded;
        }
        int cx = this.width / 2;
        this.stopX = field(Component.literal("X"), cx + 10, 89, 80,
                draftX != null ? draftX : Double.toString(tile == null ? 0 : tile.getStopX()), 24);
        this.stopY = field(Component.literal("Y"), cx + 10, 113, 80,
                draftY != null ? draftY : Double.toString(tile == null ? 0 : tile.getStopY()), 24);
        this.stopZ = field(Component.literal("Z"), cx + 10, 137, 80,
                draftZ != null ? draftZ : Double.toString(tile == null ? 0 : tile.getStopZ()), 24);
        toggle("Activated", cx - 100, 162, 200, this.activated, on -> this.activated = on);
        this.addRenderableWidget(Button.builder(Component.literal("Okay"), button -> {
            double x = parseDouble(this.stopX.getValue(), Double.NaN);
            double y = parseDouble(this.stopY.getValue(), Double.NaN);
            double z = parseDouble(this.stopZ.getValue(), Double.NaN);
            if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                    || (this.activated && x == 0)) {
                return; // invalid input: keep the screen open instead of writing 0/NaN
            }
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("activated", this.activated);
            tag.putDouble("stopX", x);
            tag.putDouble("stopY", y);
            tag.putDouble("stopZ", z);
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

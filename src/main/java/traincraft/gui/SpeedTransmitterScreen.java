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
import traincraft.tile.TileInfoTransmitterSpeed;

/** Speed transmitter setup (upstream GuiSpeedTransmitter + GUI-side activate). */
public class SpeedTransmitterScreen extends MtcTileScreen {

    private EditBox speed;
    private EditBox nextSpeed;
    private EditBox nextX;
    private EditBox nextY;
    private EditBox nextZ;
    private boolean activated;
    private boolean enforce;

    public SpeedTransmitterScreen(BlockPos tile) {
        super(Component.literal("Speed Transmitter Setup"), tile);
    }

    private TileInfoTransmitterSpeed tile() {
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getBlockEntity(this.tile)
                instanceof TileInfoTransmitterSpeed tile ? tile : null;
    }

    @Override
    protected void init() {
        // init() re-runs on resize (widgets cleared): capture in-progress edits first.
        boolean firstOpen = this.speed == null;
        String draftSpeed = firstOpen ? null : this.speed.getValue();
        String draftNextSpeed = firstOpen ? null : this.nextSpeed.getValue();
        String draftX = firstOpen ? null : this.nextX.getValue();
        String draftY = firstOpen ? null : this.nextY.getValue();
        String draftZ = firstOpen ? null : this.nextZ.getValue();
        TileInfoTransmitterSpeed tile = tile();
        if (firstOpen) {
            this.activated = tile != null && tile.isActivated();
            this.enforce = tile != null && tile.enforcesSpeedLimits();
        }
        int cx = this.width / 2;
        this.speed = field(Component.literal("Speed Limit"), cx + 10, 69, 80,
                draftSpeed != null ? draftSpeed : Integer.toString(tile == null ? 0 : tile.getSetSpeed()), 3);
        this.nextSpeed = field(Component.literal("Next Speed"), cx + 10, 89, 80,
                draftNextSpeed != null ? draftNextSpeed : Integer.toString(tile == null ? 0 : tile.getNextSpeedLimit()), 3);
        this.nextX = field(Component.literal("X"), cx + 10, 109, 80,
                draftX != null ? draftX : Double.toString(tile == null ? 0 : tile.getChangeX()), 16);
        this.nextY = field(Component.literal("Y"), cx + 10, 129, 80,
                draftY != null ? draftY : Double.toString(tile == null ? 0 : tile.getChangeY()), 16);
        this.nextZ = field(Component.literal("Z"), cx + 10, 149, 80,
                draftZ != null ? draftZ : Double.toString(tile == null ? 0 : tile.getChangeZ()), 16);
        toggle("Activated", cx - 100, 172, 96, this.activated, on -> this.activated = on);
        toggle("Enforce", cx + 4, 172, 96, this.enforce, on -> this.enforce = on);
        this.addRenderableWidget(Button.builder(Component.literal("Okay"), button -> {
            Integer setSpeed = parseSpeed(this.speed.getValue());
            Integer nextLimit = parseSpeed(this.nextSpeed.getValue());
            double x = parseDouble(this.nextX.getValue(), Double.NaN);
            double y = parseDouble(this.nextY.getValue(), Double.NaN);
            double z = parseDouble(this.nextZ.getValue(), Double.NaN);
            if (setSpeed == null || nextLimit == null
                    || !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
                return; // invalid input: keep the screen open instead of writing 0/NaN
            }
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("activated", this.activated);
            tag.putInt("setSpeed", setSpeed);
            tag.putInt("nextSpeedLimit", nextLimit);
            tag.putDouble("changeX", x);
            tag.putDouble("changeY", y);
            tag.putDouble("changeZ", z);
            tag.putBoolean("enforceSpeedLimits", this.enforce);
            send(tag);
        }).bounds(cx - 100, 196, 200, 20).build());
    }

    /** Non-negative integer, or null when the text is not one. */
    private static Integer parseSpeed(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            return value >= 0 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        graphics.drawCenteredString(this.font, "Speed Transmitter Setup", cx, 40, 0xFFFFFFFF);
        graphics.drawString(this.font, "Speed Limit: ", cx - 90, 70, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Speed Next Limit: ", cx - 90, 90, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Speed Next Limit X: ", cx - 90, 110, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Speed Next Limit Y: ", cx - 90, 130, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Speed Next Limit Z: ", cx - 90, 150, 0xFFFFFFFF, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}

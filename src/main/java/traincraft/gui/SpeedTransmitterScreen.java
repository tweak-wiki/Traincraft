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
        TileInfoTransmitterSpeed tile = tile();
        this.activated = tile != null && tile.isActivated();
        this.enforce = tile != null && tile.enforcesSpeedLimits();
        int cx = this.width / 2;
        this.speed = field(Component.literal("Speed Limit"), cx - 30, 69, 60,
                Integer.toString(tile == null ? 0 : tile.getSetSpeed()), 3);
        this.nextSpeed = field(Component.literal("Next Speed"), cx - 7, 89, 60,
                Integer.toString(tile == null ? 0 : tile.getNextSpeedLimit()), 3);
        this.nextX = field(Component.literal("X"), cx + 10, 109, 80,
                Double.toString(tile == null ? 0 : tile.getChangeX()), 16);
        this.nextY = field(Component.literal("Y"), cx + 10, 129, 80,
                Double.toString(tile == null ? 0 : tile.getChangeY()), 16);
        this.nextZ = field(Component.literal("Z"), cx + 10, 149, 80,
                Double.toString(tile == null ? 0 : tile.getChangeZ()), 16);
        toggle("Activated", cx - 100, 172, 96, this.activated, on -> this.activated = on);
        toggle("Enforce", cx + 4, 172, 96, this.enforce, on -> this.enforce = on);
        this.addRenderableWidget(Button.builder(Component.literal("Okay"), button -> {
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("activated", this.activated);
            tag.putInt("setSpeed", parseInt(this.speed.getValue(), 0));
            tag.putInt("nextSpeedLimit", parseInt(this.nextSpeed.getValue(), 0));
            tag.putDouble("changeX", parseDouble(this.nextX.getValue(), 0));
            tag.putDouble("changeY", parseDouble(this.nextY.getValue(), 0));
            tag.putDouble("changeZ", parseDouble(this.nextZ.getValue(), 0));
            tag.putBoolean("enforceSpeedLimits", this.enforce);
            send(tag);
        }).bounds(cx - 100, 196, 200, 20).build());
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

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
import traincraft.tile.TileInfoTransmitterMTC;

/** MTC status transmitter setup (upstream lua setters as fields). */
public class MtcTransmitterScreen extends MtcTileScreen {

    private EditBox status;
    private EditBox serverUUID;
    private EditBox signalBlock;
    private boolean activated;
    private boolean enforce;
    private int type;

    public MtcTransmitterScreen(BlockPos tile) {
        super(Component.literal("MTC Transmitter Setup"), tile);
    }

    private TileInfoTransmitterMTC tile() {
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getBlockEntity(this.tile)
                instanceof TileInfoTransmitterMTC tile ? tile : null;
    }

    @Override
    protected void init() {
        TileInfoTransmitterMTC tile = tile();
        this.activated = tile != null && tile.isActivated();
        this.enforce = tile != null && tile.enforcesSpeedLimits();
        this.type = tile == null ? 1 : tile.getMtcType();
        int cx = this.width / 2;
        this.status = field(Component.literal("MTC Status"), cx - 30, 69, 60,
                Integer.toString(tile == null ? 0 : tile.getMtcInfo()), 3);
        this.serverUUID = field(Component.literal("Server UUID"), cx - 30, 93, 180,
                tile == null ? "" : tile.getServerUUID(), 64);
        this.signalBlock = field(Component.literal("Signal Block"), cx - 30, 117, 180,
                tile == null ? "" : tile.getSignalBlock(), 64);
        this.addRenderableWidget(Button.builder(Component.literal("MTC Type: " + this.type), b -> {
            this.type = this.type == 2 ? 1 : 2;
            b.setMessage(Component.literal("MTC Type: " + this.type));
        }).bounds(cx - 100, 142, 200, 20).build());
        toggle("Activated", cx - 100, 166, 96, this.activated, on -> this.activated = on);
        toggle("Enforce", cx + 4, 166, 96, this.enforce, on -> this.enforce = on);
        this.addRenderableWidget(Button.builder(Component.literal("Okay"), button -> {
            CompoundTag tag = new CompoundTag();
            tag.putInt("mtcInfo", parseInt(this.status.getValue(), 0));
            tag.putInt("mtcType", this.type);
            tag.putBoolean("activated", this.activated);
            tag.putString("serverUUID", this.serverUUID.getValue().trim());
            tag.putString("signalBlock", this.signalBlock.getValue().trim());
            tag.putBoolean("enforceSpeedLimits", this.enforce);
            send(tag);
        }).bounds(cx - 100, 190, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        graphics.drawCenteredString(this.font, "MTC Transmitter Setup", cx, 40, 0xFFFFFFFF);
        graphics.drawString(this.font, "MTC Status: ", cx - 100, 70, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Server UUID: ", cx - 100, 94, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "Signal Block: ", cx - 100, 118, 0xFFFFFFFF, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}

/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import traincraft.tile.TilePDMInstructionRadio;

/**
 * PDM dispatcher console. Trains that heartbeat here list for one-click
 * addressing; anything else dispatches by typed train id.
 */
public class PdmRadioScreen extends MtcTileScreen {

    private EditBox trainId;
    private EditBox destination;
    private EditBox message;
    private EditBox speed;
    private EditBox nextSpeed;
    private boolean activated;
    private final List<String> trains = new ArrayList<>();
    private int selected = 0;

    public PdmRadioScreen(BlockPos tile) {
        super(Component.literal("PDM Instruction Radio"), tile);
    }

    private TilePDMInstructionRadio tile() {
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getBlockEntity(this.tile)
                instanceof TilePDMInstructionRadio tile ? tile : null;
    }

    @Override
    protected void init() {
        TilePDMInstructionRadio tile = tile();
        this.activated = tile != null && tile.isActivated();
        this.trains.clear();
        if (tile != null) {
            this.trains.addAll(tile.heartbeats().keySet());
        }
        int cx = this.width / 2;
        String first = this.trains.isEmpty() ? "" : this.trains.get(0);
        this.trainId = field(Component.literal("Train ID"), cx - 100, 82, 200, first, 64);
        this.addRenderableWidget(Button.builder(Component.literal("Next train"), b -> {
            if (!this.trains.isEmpty()) {
                this.selected = (this.selected + 1) % this.trains.size();
                this.trainId.setValue(this.trains.get(this.selected));
            }
        }).bounds(cx - 100, 104, 200, 20).build());
        this.destination = field(Component.literal("Destination"), cx - 100, 126, 200, "", 64);
        this.message = field(Component.literal("Message"), cx - 100, 148, 200, "", 256);
        this.speed = field(Component.literal("Speed"), cx - 100, 170, 96, "", 3);
        this.nextSpeed = field(Component.literal("Next"), cx + 4, 170, 96, "", 3);
        toggle("Activated", cx - 100, 192, 200, this.activated, on -> {
            this.activated = on;
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("activated", on);
            sendNow(tag);
        });
        this.addRenderableWidget(Button.builder(Component.literal("Dispatch"), button -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("funct", "dispatch");
            tag.putString("trainId", this.trainId.getValue().trim());
            tag.putString("dispatch", "response");
            if (!this.destination.getValue().isEmpty()) {
                tag.putString("destination", this.destination.getValue());
            }
            int limit = parseInt(this.speed.getValue(), -1);
            if (limit >= 0) {
                tag.putInt("speedLimit", limit);
            }
            int next = parseInt(this.nextSpeed.getValue(), -1);
            if (next >= 0) {
                tag.putInt("nextSpeedLimit", next);
            }
            send(tag);
        }).bounds(cx - 100, 214, 64, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Message"), button -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("funct", "dispatch");
            tag.putString("trainId", this.trainId.getValue().trim());
            tag.putString("dispatch", "message");
            tag.putString("message", this.message.getValue());
            send(tag);
        }).bounds(cx - 32, 214, 64, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Start ATO"), button -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("funct", "dispatch");
            tag.putString("trainId", this.trainId.getValue().trim());
            tag.putString("dispatch", "startrun");
            send(tag);
        }).bounds(cx + 36, 214, 64, 20).build());
    }

    private void sendNow(CompoundTag tag) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new traincraft.network.MtcTilePayload(this.tile, tag));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        TilePDMInstructionRadio tile = tile();
        int cx = this.width / 2;
        graphics.drawCenteredString(this.font, "PDM Instruction Radio", cx, 20, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font,
                "UUID: " + (tile == null ? "-" : tile.getUniqueID()), cx, 34, 0xFFA0A0A0);
        graphics.drawCenteredString(this.font,
                "Linked trains: " + this.trains.size(), cx, 48, 0xFFA0A0A0);
        graphics.drawString(this.font, "Train ID: ", cx - 100, 72, 0xFFFFFFFF, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}

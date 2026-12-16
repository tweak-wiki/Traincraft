/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gui;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import traincraft.network.MtcTilePayload;

/** Shared MTC tile-screen plumbing: fields, toggles, validated submit. */
public abstract class MtcTileScreen extends Screen {

    protected final BlockPos tile;

    protected MtcTileScreen(Component title, BlockPos tile) {
        super(title);
        this.tile = java.util.Objects.requireNonNull(tile, "tile").immutable();
    }

    protected EditBox field(Component message, int x, int y, int width, String initial, int max) {
        EditBox box = new EditBox(this.font, x, y, width, 20, message);
        box.setMaxLength(max);
        box.setValue(initial);
        this.addRenderableWidget(box);
        return box;
    }

    /** Toggle button showing "label: ON/OFF". */
    protected Button toggle(String label, int x, int y, int width, boolean initial,
                            java.util.function.Consumer<Boolean> onToggle) {
        boolean[] state = {initial};
        Button button = Button.builder(Component.literal(label + ": " + onOff(initial)), b -> {
            state[0] = !state[0];
            b.setMessage(Component.literal(label + ": " + onOff(state[0])));
            onToggle.accept(state[0]);
        }).bounds(x, y, width, 20).build();
        this.addRenderableWidget(button);
        return button;
    }

    private static String onOff(boolean on) {
        return on ? "ON" : "OFF";
    }

    protected void send(CompoundTag tag) {
        PacketDistributor.sendToServer(new MtcTilePayload(this.tile, tag));
        onClose();
    }

    protected static int parseInt(String text, int fallback) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    protected static double parseDouble(String text, double fallback) {
        try {
            double value = Double.parseDouble(text.trim());
            return Double.isFinite(value) ? value : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void tick() {
        super.tick();
        // Close if the block is gone or the player left write range (setMtcTile
        // would silently reject the write on Okay).
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level == null || mc.player == null
                || !(mc.level.getBlockEntity(this.tile) instanceof traincraft.tile.MtcTile)
                || mc.player.distanceToSqr(this.tile.getCenter()) > 64.0) {
            onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.stock;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import traincraft.api.AbstractRollingStock;

/** Jukebox cart: synced stream URL; playback is client-side (see MP3Player). */
public abstract class JukeBoxBase<A extends JukeBoxBase<A>> extends AbstractRollingStock<A> {

    private static final EntityDataAccessor<String> DATA_STREAM_URL =
            SynchedEntityData.defineId(JukeBoxBase.class, EntityDataSerializers.STRING);

    protected JukeBoxBase(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STREAM_URL, "");
    }

    public String getStreamURL() {
        return this.entityData.get(DATA_STREAM_URL);
    }

    public void setStreamURL(String url) {
        if (url == null) url = "";
        this.entityData.set(DATA_STREAM_URL, url.length() <= 512 ? url : url.substring(0, 512));
    }

    @Override
    protected void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        setStreamURL(nbt.getString("StreamUrl"));
    }

    @Override
    protected void writeToNBT(CompoundTag nbt) {
        super.writeToNBT(nbt);
        nbt.putString("StreamUrl", getStreamURL());
    }

    @Override
    public void onClientRemoval() {
        traincraft.client.ClientJukebox.stop(this);
        super.onClientRemoval();
    }

    @Override
    protected void openVehicleMenu(net.minecraft.server.level.ServerPlayer player) {
        if (!passesRestriction(player)) {
            return;
        }
        openStockMenu(player, traincraft.network.TCMenus.JUKEBOX_MENU.get(),
                traincraft.gui.ContainerJukeboxMenu::new, getDisplayName());
    }

    @Override
    public net.minecraft.world.InteractionResult interact(
            net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {
        if (player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()
                && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                && canPlayerOpenGuiOrContainer(serverPlayer)) {
            openVehicleMenu(serverPlayer);
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
        return super.interact(player, hand);
    }
}

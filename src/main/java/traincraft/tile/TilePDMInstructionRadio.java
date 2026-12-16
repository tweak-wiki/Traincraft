/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.tile;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import traincraft.api.AbstractRollingStock;

/**
 * PDM wireless bridge. Trains heartbeat here when linked; the dispatcher
 * GUI sends addressed instructions back. Upstream scanned 100x100 chunks;
 * dispatch range stays 1600 blocks but heartbeat routing is O(1) via the
 * radio registry instead of a tile-entity sweep.
 */
public class TilePDMInstructionRadio extends MtcTile {

    private static final Map<ResourceKey<Level>, Map<String, BlockPos>> RADIOS =
            new ConcurrentHashMap<>();

    private boolean activated = false;
    private String uniqueID = "";
    /** Train id → last heartbeat JSON. Not persisted; trains re-send every second. */
    private final Map<String, String> heartbeats = new LinkedHashMap<>();
    private final Map<String, Long> heartbeatTicks = new LinkedHashMap<>();
    private boolean heartbeatDirty = false;

    public TilePDMInstructionRadio(BlockPos pos, BlockState state) {
        super(TCTiles.PDM_RADIO.get(), pos, state);
    }

    public boolean isActivated() {
        return this.activated;
    }

     public String getUniqueID() {
         return this.uniqueID;
     }

     /** Last heartbeats, oldest first. Read by the dispatcher GUI. */
     public Map<String, String> heartbeats() {
         return java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(this.heartbeats));
     }

     public static TilePDMInstructionRadio lookup(Level level, String uuid) {
         if (uuid == null || uuid.isEmpty()) {
             return null;
         }
         BlockPos pos = RADIOS.getOrDefault(level.dimension(), Map.of()).get(uuid);
         if (pos == null || !level.isLoaded(pos)) {
             return null;
         }
         if (level.getBlockEntity(pos) instanceof TilePDMInstructionRadio radio && uuid.equals(radio.uniqueID)) {
             return radio;
         }
         return null;
     }

     @Override
     public void onLoad() {
         super.onLoad();
         if (this.level != null && !this.level.isClientSide) {
             if (this.uniqueID.isEmpty()) {
                 this.uniqueID = UUID.randomUUID().toString();
                 setChanged();
             }
             RADIOS.computeIfAbsent(this.level.dimension(), k -> new ConcurrentHashMap<>())
                     .putIfAbsent(this.uniqueID, this.worldPosition);
         }
     }

    @Override
    public void setRemoved() {
        unregister();
        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        unregister();
    }

    private void unregister() {
        if (this.level == null || this.uniqueID.isEmpty()) {
            return;
        }
        Map<String, BlockPos> radios = RADIOS.get(this.level.dimension());
        if (radios != null) {
            radios.remove(this.uniqueID, this.worldPosition);
        }
    }

     /** Inbound train heartbeat (upstream {@code receiveMessage} for trains). */
     public void onTrainMessage(String trainId, String json) {
         if (this.level == null || this.level.isClientSide || !this.activated) {
             return;
         }
         if (trainId == null || trainId.isEmpty() || json == null || json.length() > 8192) {
             return;
         }
         if (!this.heartbeats.containsKey(trainId) && this.heartbeats.size() >= 256) {
             String oldest = this.heartbeats.keySet().iterator().next();
             this.heartbeats.remove(oldest);
             this.heartbeatTicks.remove(oldest);
         }
         this.heartbeats.remove(trainId);
         this.heartbeats.put(trainId, json);
         this.heartbeatTicks.put(trainId, this.level.getGameTime());
         this.heartbeatDirty = true;
     }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  TilePDMInstructionRadio tile) {
        long now = level.getGameTime();
        tile.heartbeatTicks.entrySet().removeIf(entry -> {
            if (now - entry.getValue() > 1200) {
                tile.heartbeats.remove(entry.getKey());
                tile.heartbeatDirty = true;
                return true;
            }
            return false;
        });
        if (tile.heartbeatDirty && now % 40 == 0) {
            tile.heartbeatDirty = false;
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    /** Dispatch candidates: MTC-capable stock within 1600 blocks. */
    public static List<AbstractRollingStock<?>> trainsNear(ServerLevel level, BlockPos pos) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        double range = 1600;
        List<AbstractRollingStock<?>> out = new ArrayList<>();
        for (AbstractRollingStock stock : level.getEntitiesOfClass(AbstractRollingStock.class,
                new AABB(x - range, y - range, z - range, x + range, y + range, z + range))) {
            if (stock.isMtcCapable()) {
                out.add(stock);
            }
        }
        return out;
    }
     @Override
     public boolean applyConfig(CompoundTag tag) {
         if ("dispatch".equals(tag.getString("funct"))) {
             return dispatch(tag);
         }
         if (!tag.contains("activated", 1)) {
             return false;
         }
         this.activated = tag.getBoolean("activated");
         sync();
         return true;
     }

     private boolean dispatch(CompoundTag tag) {
         if (!(this.level instanceof ServerLevel serverLevel) || !this.activated) {
             return false;
         }
         String trainId = tag.getString("trainId");
         if (trainId.isEmpty()) {
             return false;
         }
         String kind = tag.getString("dispatch");
         if (!"message".equals(kind) && !"startrun".equals(kind) && !"response".equals(kind)) {
             return false;
         }
         AbstractRollingStock<?> target = null;
         for (var train : trainsNear(serverLevel, this.worldPosition)) {
             if (trainId.equals(train.getTrainID())
                     || trainId.equals(train.getUUID().toString())) {
                 target = train;
                 break;
             }
         }
         if (target == null) {
             return false;
         }
         com.google.gson.JsonObject payload = new com.google.gson.JsonObject();
         if ("message".equals(kind)) {
             if (!tag.contains("message", 8)) {
                 return false;
             }
             payload.addProperty("funct", "message");
             payload.addProperty("message", cap(tag.getString("message"), 256));
         } else if ("startrun".equals(kind)) {
             payload.addProperty("funct", "startrun");
         } else {
             payload.addProperty("funct", "response");
             if (tag.contains("destination", 8)) {
                 payload.addProperty("destination", cap(tag.getString("destination"), 64));
             }
             if (tag.contains("speedLimit", 99)) {
                 payload.addProperty("speedLimit", Math.max(0, Math.min(999, tag.getInt("speedLimit"))));
             }
             if (tag.contains("nextSpeedLimit", 99)) {
                 payload.addProperty("nextSpeedLimit", Math.max(0, Math.min(999, tag.getInt("nextSpeedLimit"))));
             }
         }
         target.receivePdm(this.uniqueID, payload.toString());
         return true;
     }

    private static String cap(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        CompoundTag beats = new CompoundTag();
        for (var entry : this.heartbeats.entrySet()) {
            beats.putString(entry.getKey(), entry.getValue());
        }
        tag.put("heartbeats", beats);
        return tag;
    }

     @Override
     protected void save(CompoundTag tag) {
         super.save(tag);
         tag.putBoolean("activated", this.activated);
         tag.putString("uniqueID", this.uniqueID);
     }

     @Override
     protected void load(CompoundTag tag) {
         super.load(tag);
         this.activated = tag.getBoolean("activated");
         if (tag.contains("uniqueID", 8)) {
             this.uniqueID = tag.getString("uniqueID");
         } else if (this.uniqueID.isEmpty() && this.level != null && !this.level.isClientSide) {
             this.uniqueID = UUID.randomUUID().toString();
             setChanged();
         }
         if (tag.contains("heartbeats", 10)) {
             CompoundTag beats = tag.getCompound("heartbeats");
             this.heartbeats.clear();
             this.heartbeatTicks.clear();
             long now = this.level == null ? 0 : this.level.getGameTime();
             for (String key : beats.getAllKeys()) {
                 this.heartbeats.put(key, beats.getString(key));
                 this.heartbeatTicks.put(key, now);
             }
         }
     }
}

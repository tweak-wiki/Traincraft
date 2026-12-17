/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.network;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import traincraft.tile.TileLantern;

/** Custom packet registration + server-side applicators (also used by tests). */
public class TCPackets {

    public static void register(IEventBus bus) {
        bus.addListener(TCPackets::registerPayloads);
    }
    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(LanternColorPayload.TYPE, LanternColorPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> setLanternColor(context, payload.pos(), payload.color())));
        registrar.playToServer(KeyPressPayload.TYPE, KeyPressPayload.STREAM_CODEC,
                TCPackets::handleKeyPress);
        registrar.playToServer(JukeboxUrlPayload.TYPE, JukeboxUrlPayload.STREAM_CODEC,
                TCPackets::handleJukeboxUrl);
        registrar.playToServer(MtcInfoPayload.TYPE, MtcInfoPayload.STREAM_CODEC,
                TCPackets::handleMtcInfo);
        registrar.playToServer(RecipeBookPagePayload.TYPE, RecipeBookPagePayload.STREAM_CODEC,
                TCPackets::handleRecipeBookPage);
        registrar.playToServer(MtcTilePayload.TYPE, MtcTilePayload.STREAM_CODEC,
                TCPackets::handleMtcTile);
    }

    private static void handleRecipeBookPage(RecipeBookPagePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                setRecipeBookPage(player, payload.page());
            }
        });
    }

    /** Validate the open menu + held book, then write the page. Returns false when rejected. */
    public static boolean setRecipeBookPage(net.minecraft.server.level.ServerPlayer player, int page) {
        if (player == null) {
            return false;
        }
        if (!(player.containerMenu instanceof traincraft.gui.ContainerRecipeBook)) {
            return false;
        }
        net.minecraft.world.item.ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof traincraft.items.ItemRecipeBook)) {
            held = player.getOffhandItem();
            if (!(held.getItem() instanceof traincraft.items.ItemRecipeBook)) {
                return false;
            }
        }
        traincraft.items.ItemRecipeBook.setPage(held, page);
        return true;
    }

    private static void handleMtcTile(MtcTilePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                setMtcTile(player.serverLevel(), payload.pos(), payload.tag(), player);
            }
        });
    }

    /** Validate range + tile, then apply. Returns false when rejected. */
    public static boolean setMtcTile(net.minecraft.server.level.ServerLevel level,
                                     net.minecraft.core.BlockPos pos, net.minecraft.nbt.CompoundTag tag,
                                     net.minecraft.server.level.ServerPlayer player) {
        if (player == null || tag == null) {
            return false;
        }
        if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0) {
            return false;
        }
        if (level.getBlockEntity(pos) instanceof traincraft.tile.MtcTile tile) {
            return tile.applyConfig(tag);
        }
        return false;
    }

    private static void handleMtcInfo(MtcInfoPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                setMtcInfo(player.serverLevel(), payload.entityId(), payload.destination(),
                        payload.level(), payload.trainId(), player);
            }
        });
    }

    /** The writer must ride the train. Returns false when rejected. */
    public static boolean setMtcInfo(net.minecraft.server.level.ServerLevel level, int entityId,
                                     String destination, String trainLevel, String trainId,
                                     net.minecraft.server.level.ServerPlayer player) {
        if (player == null) {
            return false;
        }
        if (player.getVehicle() == null || player.getVehicle().getId() != entityId) {
            return false;
        }
        if (level.getEntity(entityId) instanceof traincraft.api.AbstractRollingStock<?> stock
                && stock.isMtcCapable()) {
            stock.setDestination(cap(destination, 64));
            stock.setTrainLevel(cap(trainLevel, 8));
            stock.setTrainID(cap(trainId, 64));
            return true;
        }
        return false;
    }

    private static String cap(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private static void handleJukeboxUrl(JukeboxUrlPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                setJukeboxUrl(player.serverLevel(), payload.entityId(), payload.url(), player);
            }
        });
    }

    /** Validate range + cart, then apply. Returns false when rejected. */
    public static boolean setJukeboxUrl(net.minecraft.server.level.ServerLevel level, int entityId,
                                        String url, net.minecraft.server.level.ServerPlayer player) {
        if (player == null || url == null || url.length() > 1000) {
            return false;
        }
        if (level.getEntity(entityId) instanceof traincraft.entity.stock.JukeBoxBase jukebox
                && player.distanceToSqr(jukebox) <= 64.0) {
            String trimmed = url.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
                return false;
            }
            jukebox.setStreamURL(trimmed);
            return true;
        }
        return false;
    }

    private static void handleKeyPress(KeyPressPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof net.minecraft.server.level.ServerPlayer player)) {
                return;
            }
            if (player.getVehicle() instanceof traincraft.api.AbstractRollingStock<?> stock) {
                pressKey(stock, payload.key(), player);
            } else if (player.getVehicle()
                    instanceof traincraft.entity.zeppelin.AbstractZeppelin zeppelin) {
                if (payload.key() == 7) {
                    zeppelin.openFlyerMenu(player);
                } else {
                    zeppelin.pressKey(payload.key());
                }
            } else if (player.getVehicle()
                    instanceof traincraft.entity.digger.EntityRotativeDigger digger) {
                if (payload.key() == 7) {
                    digger.openFlyerMenu(player);
                } else {
                    digger.pressKey(payload.key());
                }
            }
        });
    }

    /** Testable core: route a key code to the ridden stock. */
    public static void pressKey(traincraft.api.AbstractRollingStock<?> stock, int key,
                                net.minecraft.server.level.ServerPlayer player) {
        stock.pressKey(key, player);
    }

    /** Validate range + tile, then apply. Returns false when rejected. */
    public static boolean setLanternColor(IPayloadContext context, BlockPos pos, int color) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return false;
        }
        if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0) {
            return false;
        }
        return setLanternColor(player.serverLevel(), pos, color);
    }

    /** Testable core: apply a validated color write. */
    public static boolean setLanternColor(ServerLevel level, BlockPos pos, int color) {
        if (level.getBlockEntity(pos) instanceof TileLantern lantern) {
            lantern.setColor(color & 0xFFFFFF);
            return true;
        }
        return false;
    }
}

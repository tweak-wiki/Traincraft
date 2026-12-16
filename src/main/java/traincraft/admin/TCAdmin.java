/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.admin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import traincraft.api.AbstractRollingStock;
import traincraft.config.TCConfig;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * 1.7.10 admin book backend: per-wagon transport logs under
 * {@code config/traincraft/<owner>/<item>_<uuid>.txt}, written on mount and
 * inventory-open, deleted on kill; OP removal notices. Gated by
 * {@code ENABLE_TRANSPORT_LOGGING} / {@code ENABLE_WAGON_REMOVAL_NOTICES}.
 * Deviation: {@code <ID>} holds the item registry name (numeric ids are gone).
 */
public final class TCAdmin {

    private TCAdmin() {
    }

    private static final org.slf4j.Logger LOGGER =
            org.slf4j.LoggerFactory.getLogger(TCAdmin.class);

    public static Path wagonFile(AbstractRollingStock<?> stock) {
        String owner = "unknown_player";
        UUID id = stock.getOwner();
        if (id != null && stock.level() instanceof ServerLevel level) {
            owner = level.getServer().getProfileCache().get(id)
                    .map(p -> p.getName().toLowerCase(java.util.Locale.ROOT))
                    .map(name -> name.replaceAll("[^a-z0-9_]", "_"))
                    .orElse("unknown_player");
        }
        var typeKey = BuiltInRegistries.ENTITY_TYPE.getKey(stock.getType());
        String item = "traincraft~" + (typeKey != null ? typeKey.getPath() : "unknown");
        return FMLPaths.CONFIGDIR.get().resolve("traincraft").resolve(owner)
                .resolve(item + "_" + stock.getUUID().toString().toLowerCase(java.util.Locale.ROOT) + ".txt");
    }

    /** Write the wagon log; silent no-op when logging is disabled or IO fails. */
    public static void logWagon(AbstractRollingStock<?> stock) {
        if (stock.level().isClientSide || !TCConfig.ENABLE_TRANSPORT_LOGGING.get()) {
            return;
        }
        try {
            Path file = wagonFile(stock);
            Files.createDirectories(file.getParent());
            StringBuilder sb = new StringBuilder();
            sb.append("<xmlRoot>\n   <uuid>");
            sb.append(stock.getUUID());
            sb.append("</uuid>\n   <delegate>");
            sb.append(BuiltInRegistries.ENTITY_TYPE.getKey(stock.getType()));
            sb.append("</delegate>\n   <pos_x>");
            sb.append(stock.getX());
            sb.append("</pos_x>\n   <pos_y>");
            sb.append(stock.getY());
            sb.append("</pos_y>\n   <pos_z>");
            sb.append(stock.getZ());
            sb.append("</pos_z>\n    <inventory>\n");
            IItemHandler inventory = stock.getInventory(null);
            if (inventory != null) {
                for (int i = 0; i < inventory.getSlots(); i++) {
                    addItemXml(sb, inventory.getStackInSlot(i));
                }
            }
            IFluidHandler tank = stock.getFluidTank(null);
            if (tank != null) {
                for (int i = 0; i < tank.getTanks(); i++) {
                    addFluidXml(sb, tank.getFluidInTank(i));
                }
            }
            sb.append("   </inventory>\n</xmlRoot>\n");
            Files.write(file, sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Failed to write transport log", e);
        }
    }

    /** Delete the wagon log; silent no-op when logging is disabled. */
    public static void deleteWagon(AbstractRollingStock<?> stock) {
        if (stock.level().isClientSide || !TCConfig.ENABLE_TRANSPORT_LOGGING.get()) {
            return;
        }
        try {
            Files.deleteIfExists(wagonFile(stock));
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Failed to delete transport log", e);
        }
    }

    /**
     * Removal notice for creative OPs one-shotting stock, or null when the
     * gate, the killer, or the mode disqualifies. Message text is verbatim.
     */
    public static Component removalNotice(AbstractRollingStock<?> stock, Player killer) {
        if (!TCConfig.ENABLE_WAGON_REMOVAL_NOTICES.get()
                || !killer.getAbilities().instabuild || !killer.hasPermissions(2)) {
            return null;
        }
        return Component.literal("Operator removed train owned by " + ownerName(stock));
    }

    private static String ownerName(AbstractRollingStock<?> stock) {
        UUID id = stock.getOwner();
        if (id != null && stock.level() instanceof ServerLevel level) {
            return level.getServer().getProfileCache().get(id)
                    .map(com.mojang.authlib.GameProfile::getName).orElse("unknown");
        }
        return "unknown";
    }

    private static void addItemXml(StringBuilder sb, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        sb.append("        <ItemStack>\n            <ID>");
        sb.append(id);
        sb.append("</ID>\n            <delegate>");
        sb.append(id);
        sb.append("</delegate>\n            <StackSize>");
        sb.append(stack.getCount());
        sb.append("</StackSize>\n        </ItemStack>\n");
    }

    private static void addFluidXml(StringBuilder sb, FluidStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        sb.append("        <FluidStack>\n            <delegate>");
        sb.append(BuiltInRegistries.FLUID.getKey(stack.getFluid()));
        sb.append("</delegate>\n            <amount>");
        sb.append(stack.getAmount());
        sb.append("</amount>\n        </FluidStack>\n");
    }
}

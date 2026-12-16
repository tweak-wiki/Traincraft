/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Operators-only log summary. Upstream opened a packet-fed log browser with
 * crash recovery + lock/unlock; that GUI rides with the MTC packet slice,
 * since it needs the same client-server file browsing. Tooltip is verbatim.
 */
public class ItemAdminBook extends Item {

    public ItemAdminBook() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide || !player.hasPermissions(2)) {
            return InteractionResultHolder.success(held);
        }
        Path dir = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve("traincraft");
        int owners = 0;
        int wagons = 0;
        if (Files.isDirectory(dir)) {
            try (Stream<Path> list = Files.list(dir)) {
                for (Path owner : list.filter(Files::isDirectory).toList()) {
                    try (Stream<Path> files = Files.list(owner)) {
                        wagons += (int) files.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".txt")).count();
                        owners++;
                    } catch (IOException perOwner) {
                        traincraft.Traincraft.LOGGER.warn("Could not count Traincraft transport logs for owner {}", owner, perOwner);
                    }
                }
            } catch (IOException e) {
                traincraft.Traincraft.LOGGER.warn("Failed to count Traincraft transport logs in {}", dir, e);
            }
        }
        player.displayClientMessage(Component.literal(
                "Traincraft transport log: " + wagons + " wagons across " + owners + " owners."), false);
        return InteractionResultHolder.consume(held);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.literal("This book is for Operators ONLY, and allows the following:"));
        tooltip.add(Component.literal("- summarise stored train/rollingstock transport logs"));
    }
}

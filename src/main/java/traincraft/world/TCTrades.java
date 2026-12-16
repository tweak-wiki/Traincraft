/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.world;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.List;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import traincraft.Traincraft;
import traincraft.items.TCItems;

/** Station chief trades: rails and minecarts for emeralds, plus stock eggs up top. */
@EventBusSubscriber(modid = Traincraft.MOD_ID)
public class TCTrades {

    @SubscribeEvent
    public static void addTrades(VillagerTradesEvent event) {
        if (event.getType() != TCProfession.STATION_CHIEF.get()) {
            return;
        }
        Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = event.getTrades();
        trades.get(1).add(pair(Items.RAIL, 20));
        trades.get(1).add(pair(Items.POWERED_RAIL, 10));
        trades.get(2).add(pair(Items.DETECTOR_RAIL, 4));
        trades.get(2).add(pair(Items.ACTIVATOR_RAIL, 4));
        trades.get(3).add(pair(Items.MINECART, 2));
        trades.get(3).add(pair(Items.CHEST_MINECART, 4));
        trades.get(4).add(pair(Items.HOPPER_MINECART, 1));
        trades.get(4).add(pair(Items.FURNACE_MINECART, 2));
        trades.get(5).add(egg(TCItems.FREIGHT_CART_SPAWN_EGG.get()));
        trades.get(5).add(egg(TCItems.PASSENGER_2_SPAWN_EGG.get()));
    }

    /** Buy and sell listing for a rail/minecart item (upstream: random 1..amount). */
    private static VillagerTrades.ItemListing pair(net.minecraft.world.item.Item item, int amount) {
        return (trader, random) -> {
            int count = random.nextInt(amount) + 1;
            if (random.nextBoolean()) {
                return new MerchantOffer(new ItemCost(item, count), new ItemStack(Items.EMERALD),
                        16, 2, 0.05f);
            }
            return new MerchantOffer(new ItemCost(Items.EMERALD, count), new ItemStack(item),
                    16, 2, 0.05f);
        };
    }

    private static VillagerTrades.ItemListing egg(net.minecraft.world.item.Item egg) {
        return (trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 8),
                new ItemStack(egg), 3, 10, 0.2f);
    }
}

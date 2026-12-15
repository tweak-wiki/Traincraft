/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.registries.DeferredHolder;
import traincraft.api.AbstractRollingStock;
import traincraft.api.LocomotiveDiesel;
import traincraft.api.LocomotiveElectric;
import traincraft.api.LocomotiveSteam;
import traincraft.blocks.TCBlocks;
import traincraft.entity.TCEntities;
import traincraft.liquids.TCLiquids;
import traincraft.tile.TileBattery;

import java.util.ArrayList;
import java.util.List;

/**
 * Per-stock slice coverage without per-stock methods: every registered stock
 * must spawn, accept a rider, and (locos) move under throttle. Failures name
 * the stock id. New stock is covered automatically on registration.
 */
public class CatalogueGameTests {

    private static final String NS = "traincraft";
    private static final String PAD = "empty_pad";

    private record Stock(String id, EntityType<? extends Entity> type) {}

    private static List<Stock> allStock() {
        List<Stock> out = new ArrayList<>();
        for (DeferredHolder<EntityType<?>, ? extends EntityType<?>> holder : TCEntities.ENTITIES.getEntries()) {
            @SuppressWarnings("unchecked")
            EntityType<? extends Entity> type = (EntityType<? extends Entity>) holder.get();
            out.add(new Stock(holder.getId().getPath(), type));
        }
        out.sort((a, b) -> a.id().compareTo(b.id()));
        return out;
    }

    private static List<Stock> family(String prefix) {
        return allStock().stream().filter(s -> s.id().startsWith(prefix)).toList();
    }

    private static final java.util.Set<String> FLYERS = java.util.Set.of(
            "zeppelin_one_balloon", "zeppelin_two_balloons", "rotative_digger");

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 100, required = true)
    public static void spawnsAll(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        for (Stock stock : allStock()) {
            Entity ent = helper.spawn(stock.type(), new BlockPos(8, 2, 8));
            if (!(ent instanceof AbstractRollingStock) && !FLYERS.contains(stock.id())) {
                helper.fail(stock.id() + " did not spawn rolling stock");
                return;
            }
            ent.remove(Entity.RemovalReason.DISCARDED);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void mountsAll(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        for (Stock stock : allStock()) {
            if (stock.id().equals("bogie") || FLYERS.contains(stock.id())) continue;
            Entity ent = helper.spawn(stock.type(), new BlockPos(8, 2, 8));
            Pig pig = helper.spawn(EntityType.PIG, new BlockPos(8, 2, 9));
            if (!pig.startRiding(ent)) {
                helper.fail(stock.id() + " refused rider");
                return;
            }
            pig.remove(Entity.RemovalReason.DISCARDED);
            ent.remove(Entity.RemovalReason.DISCARDED);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void linksAll(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        List<Stock> linkable = allStock().stream()
                .filter(s -> !s.id().equals("bogie") && !FLYERS.contains(s.id())).toList();
        for (int i = 0; i + 1 < linkable.size(); i += 2) {
            Stock sa = linkable.get(i);
            Stock sb = linkable.get(i + 1);
            AbstractRollingStock<?> a = (AbstractRollingStock<?>) helper.spawn(sa.type(), new BlockPos(7, 2, 8));
            AbstractRollingStock<?> b = (AbstractRollingStock<?>) helper.spawn(sb.type(), new BlockPos(9, 2, 8));
            if (!a.canLinkToAnotherRollingStock(b, null)) {
                helper.fail(sa.id() + " refused link to " + sb.id());
                return;
            }
            a.linkToAnotherRollingStock(b, null);
            if (a.getNext() != b || b.getPrevious() != a) {
                helper.fail(sa.id() + " link to " + sb.id() + " not reciprocal");
                return;
            }
            a.remove(Entity.RemovalReason.DISCARDED);
            b.remove(Entity.RemovalReason.DISCARDED);
        }
        helper.succeed();
    }

    private static void throttleBatch(GameTestHelper helper, List<Stock> batch) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        List<AbstractRollingStock<?>> locos = new ArrayList<>();
        int i = 0;
        for (Stock stock : batch) {
            int x = 2 + i * 2;
            TCGameTests.layRails(helper, x, 1, 1, 14, Blocks.RAIL);
            AbstractRollingStock<?> loco = (AbstractRollingStock<?>) helper.spawn(stock.type(), new BlockPos(x, 2, 2));
            if (loco instanceof LocomotiveSteam<?> steam) {
                TCGameTests.fuelSteam(steam);
            } else if (loco instanceof LocomotiveDiesel<?> diesel) {
                diesel.getFluidTank(null).fill(new FluidStack(TCLiquids.DIESEL.get(), 4000), IFluidHandler.FluidAction.EXECUTE);
            } else if (loco instanceof LocomotiveElectric<?> electric) {
                var storage = electric.getEnergyStorage();
                while (storage.getEnergyStored() < storage.getMaxEnergyStored()) {
                    storage.receiveEnergy(storage.getMaxEnergyStored(), false);
                }
            } else {
                helper.fail(stock.id() + " is not a locomotive");
                return;
            }
            TCGameTests.seatDriver(loco, TCGameTests.fakePlayer(helper, "tc-driver-" + i), 0f);
            locos.add(loco);
            i++;
        }
        helper.succeedWhen(() -> {
            for (int j = 0; j < locos.size(); j++) {
                if (locos.get(j).getTravelDistance() < 2.5) {
                    helper.fail(batch.get(j).id() + " did not move under throttle");
                }
            }
        });
    }

    private static void throttleFamily(GameTestHelper helper, String prefix, int batch, int size) {
        List<Stock> locos = family(prefix);
        int from = batch * size;
        if (from >= locos.size()) {
            helper.succeed();
            return;
        }
        throttleBatch(helper, locos.subList(from, Math.min(from + size, locos.size())));
    }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void steamThrottle0(GameTestHelper helper) { throttleFamily(helper, "locomotive_steam_", 0, 7); }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void steamThrottle1(GameTestHelper helper) { throttleFamily(helper, "locomotive_steam_", 1, 7); }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void steamThrottle2(GameTestHelper helper) { throttleFamily(helper, "locomotive_steam_", 2, 7); }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void steamThrottle3(GameTestHelper helper) { throttleFamily(helper, "locomotive_steam_", 3, 7); }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void steamThrottle4(GameTestHelper helper) { throttleFamily(helper, "locomotive_steam_", 4, 7); }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void steamThrottle5(GameTestHelper helper) { throttleFamily(helper, "locomotive_steam_", 5, 7); }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void dieselThrottle0(GameTestHelper helper) { throttleFamily(helper, "locomotive_diesel_", 0, 7); }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void dieselThrottle1(GameTestHelper helper) { throttleFamily(helper, "locomotive_diesel_", 1, 7); }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void dieselThrottle2(GameTestHelper helper) { throttleFamily(helper, "locomotive_diesel_", 2, 7); }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void electricThrottle0(GameTestHelper helper) { throttleFamily(helper, "locomotive_electric_", 0, 7); }
    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 300, required = true)
    public static void electricThrottle1(GameTestHelper helper) { throttleFamily(helper, "locomotive_electric_", 1, 7); }

    @GameTest(templateNamespace = NS, template = PAD, timeoutTicks = 200, required = true)
    public static void chargeFromBattery(GameTestHelper helper) {
        TCGameTests.layFloor(helper, 0, 0, 15, 0, 15);
        TCGameTests.layRails(helper, 2, 1, 1, 14, Blocks.RAIL);
        List<Stock> electrics = family("locomotive_electric_");
        if (electrics.isEmpty()) {
            helper.succeed(); // electric batch not merged yet
            return;
        }
        // Upstream trickle positions: FE blocks two below / two-to-four above.
        helper.setBlock(new BlockPos(2, 4, 2), TCBlocks.BATTERY.get());
        if (!(helper.getBlockEntity(new BlockPos(2, 4, 2)) instanceof TileBattery battery)) {
            helper.fail("battery block entity missing");
            return;
        }
        battery.getEnergyStorage().receiveEnergy(100000, false);
        LocomotiveElectric<?> loco = (LocomotiveElectric<?>) helper.spawn(electrics.get(0).type(), new BlockPos(2, 2, 2));
        helper.runAtTickTime(100, () -> {
            if (loco.getEnergyStorage().getEnergyStored() <= 0) {
                helper.fail(electrics.get(0).id() + " did not charge from overhead battery");
            } else {
                helper.succeed();
            }
        });
    }
}

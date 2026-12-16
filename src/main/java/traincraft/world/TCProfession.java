/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.world;

import com.google.common.collect.ImmutableSet;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import traincraft.Traincraft;
import traincraft.blocks.TCBlocks;

/** Station chief profession (upstream custom villager 86), working the train workbench. */
public class TCProfession {

    public static final DeferredRegister<PoiType> POIS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.POINT_OF_INTEREST_TYPE,
                    Traincraft.MOD_ID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.VILLAGER_PROFESSION,
                    Traincraft.MOD_ID);

    public static final DeferredHolder<PoiType, PoiType> STATION_MASTER_POI = POIS.register(
            "station_master", () -> new PoiType(stationStates(), 1, 1));

    public static final DeferredHolder<VillagerProfession, VillagerProfession> STATION_CHIEF =
            PROFESSIONS.register("station_chief", () -> new VillagerProfession("station_chief",
                    holder -> holder.is(STATION_MASTER_POI.getKey()),
                    holder -> holder.is(STATION_MASTER_POI.getKey()),
                    ImmutableSet.of(), ImmutableSet.of(),
                    SoundEvents.VILLAGER_WORK_LIBRARIAN));

    private static java.util.Set<BlockState> stationStates() {
        return ImmutableSet.copyOf(
                TCBlocks.TRAIN_WORKBENCH.get().getStateDefinition().getPossibleStates());
    }
}

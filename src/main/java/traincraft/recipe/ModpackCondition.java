/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.recipe;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import traincraft.Traincraft;

/** Recipe condition for the modpack (harder) recipe set. */
public record ModpackCondition() implements ICondition {

    public static final MapCodec<ModpackCondition> CODEC =
            com.mojang.serialization.codecs.RecordCodecBuilder
                    .mapCodec(i -> i.point(new ModpackCondition()));

    @Override
    public boolean test(ICondition.IContext context) {
        return traincraft.config.TCConfig.MAKE_MODPACKS_GREAT_AGAIN.get();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, Traincraft.MOD_ID);

    public static final java.util.function.Supplier<MapCodec<ModpackCondition>> MODPACK =
            CONDITIONS.register("modpack", () -> CODEC);
}

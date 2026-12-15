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

/** Recipe condition codecs. */
public class TCConditions {

    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, Traincraft.MOD_ID);

    public static final java.util.function.Supplier<MapCodec<ModpackCondition>> MODPACK =
            CONDITIONS.register("modpack", () -> ModpackCondition.CODEC);

    public static final java.util.function.Supplier<MapCodec<ZeppelinCondition>> ZEPPELIN =
            CONDITIONS.register("zeppelin_enabled", () -> ZeppelinCondition.CODEC);
}

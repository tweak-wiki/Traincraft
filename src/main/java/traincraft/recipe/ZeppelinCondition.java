/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.recipe;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;

/** True while zeppelins are enabled (upstream gated their recipes the same way). */
public record ZeppelinCondition() implements ICondition {

    public static final MapCodec<ZeppelinCondition> CODEC =
            com.mojang.serialization.codecs.RecordCodecBuilder
                    .mapCodec(i -> i.point(new ZeppelinCondition()));

    @Override
    public boolean test(ICondition.IContext context) {
        return traincraft.config.TCConfig.ENABLE_ZEPPELIN.get();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}

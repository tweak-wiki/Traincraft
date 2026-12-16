/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Per-dimension wind strength (1.12.2 WorldWind): persisted, random-walked
 * every 128 ticks with the 1.7.10 mean-reverting algorithm. Windmills read it.
 */
public class TCWorldWind extends SavedData {

    private static final String NAME = "traincraft_wind";

    private int windStrength = 10;

    public TCWorldWind() {
    }

    public int getWindStrength() {
        return this.windStrength;
    }

    public void setWindStrength(int windStrength) {
        if (this.windStrength != windStrength) {
            this.windStrength = windStrength;
            setDirty();
        }
    }

    public void tick(net.minecraft.util.RandomSource random) {
        setWindStrength(WindMath.nextWind(this.windStrength, random::nextInt));
    }

    public static TCWorldWind get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TCWorldWind::new, TCWorldWind::load, DataFixTypes.LEVEL),
                NAME);
    }

    private static TCWorldWind load(CompoundTag tag,
                                    net.minecraft.core.HolderLookup.Provider registries) {
        TCWorldWind wind = new TCWorldWind();
        wind.windStrength = tag.getInt("wind_strength");
        return wind;
    }

    @Override
    public CompoundTag save(CompoundTag tag,
                            net.minecraft.core.HolderLookup.Provider registries) {
        tag.putInt("wind_strength", this.windStrength);
        return tag;
    }
}

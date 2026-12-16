/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.world;

/** Pure wind random-walk step (1.7.10 mean-reverting algorithm); no MC deps. */
public final class WindMath {

    private WindMath() {
    }

    public static int nextWind(int windStrength, java.util.function.IntUnaryOperator nextInt) {
        int upChance = 10;
        int downChance = 10;
        if (windStrength > 20) {
            upChance -= windStrength - 20;
        } else if (windStrength < 10) {
            downChance -= 10 - windStrength;
        }
        if (nextInt.applyAsInt(100) <= upChance) {
            windStrength += 1;
        }
        if (nextInt.applyAsInt(100) <= downChance) {
            windStrength -= 1;
        }
        return windStrength;
    }
}

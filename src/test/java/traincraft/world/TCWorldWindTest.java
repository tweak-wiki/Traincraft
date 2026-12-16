package traincraft.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TCWorldWindTest {

    @Test
    void randomWalkStaysBounded() {
        java.util.Random random = new java.util.Random(42);
        int wind = 10;
        for (int i = 0; i < 100_000; i++) {
            wind = WindMath.nextWind(wind, random::nextInt);
            assertTrue(wind >= -50 && wind <= 100, "wind escaped bounds: " + wind);
        }
    }

    @Test
    void meanReverts() {
        java.util.Random random = new java.util.Random(7);
        int wind = 80;
        for (int i = 0; i < 500; i++) {
            wind = WindMath.nextWind(wind, random::nextInt);
        }
        assertTrue(wind < 80, "high wind did not revert: " + wind);
        wind = -40;
        for (int i = 0; i < 500; i++) {
            wind = WindMath.nextWind(wind, random::nextInt);
        }
        assertTrue(wind > -40, "low wind did not revert: " + wind);
    }
}

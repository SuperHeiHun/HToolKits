package com.heihun.toolkits.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GammaValuesTest {
    @Test
    void acceptsValuesWithinConfiguredBounds() {
        assertTrue(GammaValues.isValid(-500.0D));
        assertTrue(GammaValues.isValid(-0.01D));
        assertTrue(GammaValues.isValid(0.0D));
        assertTrue(GammaValues.isValid(0.5D));
        assertTrue(GammaValues.isValid(10.0D));
        assertTrue(GammaValues.isValid(500.0D));
    }

    @Test
    void rejectsValuesOutsideBoundsAndNonFiniteValues() {
        assertFalse(GammaValues.isValid(-500.01D));
        assertFalse(GammaValues.isValid(500.01D));
        assertFalse(GammaValues.isValid(Double.NaN));
        assertFalse(GammaValues.isValid(Double.POSITIVE_INFINITY));
        assertFalse(GammaValues.isValid(Double.NEGATIVE_INFINITY));
    }

    @Test
    void preservesNormalGammaWithoutVanillaClamping() {
        assertEquals(0.0D, GammaValues.forRendering(0.0D));
        assertEquals(0.5D, GammaValues.forRendering(0.5D));
        assertEquals(10.0D, GammaValues.forRendering(10.0D));
        assertEquals(-500.0D, GammaValues.forRendering(-500.0D));
        assertEquals(500.0D, GammaValues.forRendering(500.0D));
    }

    @Test
    void configuredBoundsRemainFiniteAfterConversionToFloat() {
        double gamma = GammaValues.forRendering(GammaValues.MAX_GAMMA);
        assertEquals(GammaValues.MAX_GAMMA, gamma);
        assertTrue(Float.isFinite((float) gamma));
        float channel = 0.03F;
        float notGamma = 1.0F - (float) Math.pow(1.0F - channel, 4.0D);
        assertTrue(Float.isFinite(channel + (notGamma - channel) * (float) gamma));
    }

    @Test
    void corruptedValuesFallBackToDefault() {
        assertEquals(GammaValues.DEFAULT_GAMMA, GammaValues.forRendering(Double.NaN));
        assertEquals(GammaValues.DEFAULT_GAMMA, GammaValues.forRendering(Double.POSITIVE_INFINITY));
        assertEquals(GammaValues.DEFAULT_GAMMA, GammaValues.forRendering(-500.01D));
    }
}

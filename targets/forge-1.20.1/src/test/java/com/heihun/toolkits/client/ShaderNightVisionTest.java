package com.heihun.toolkits.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShaderNightVisionTest {
    @Test
    void enabledNightVisionAppliesAtFullStrengthToTheLocalCamera() {
        Object player = new Object();
        assertTrue(ShaderNightVision.shouldOverride(true, true, player, player));
        assertEquals(1.0F, ShaderNightVision.FULL_STRENGTH);
        assertTrue(Float.isFinite(ShaderNightVision.FULL_STRENGTH));
    }

    @Test
    void disabledNightVisionAlwaysDefersToTheNativeUniform() {
        Object player = new Object();
        for (Object camera : new Object[]{null, player, new Object()}) {
            assertFalse(ShaderNightVision.shouldOverride(false, true, player, camera));
        }
    }

    @Test
    void noWorldOrPlayerNeverInventsNightVisionInMenusOrDuringDisconnect() {
        Object player = new Object();
        assertFalse(ShaderNightVision.shouldOverride(true, false, player, player));
        assertFalse(ShaderNightVision.shouldOverride(true, true, null, null));
        assertFalse(ShaderNightVision.shouldOverride(true, true, null, player));
        assertFalse(ShaderNightVision.shouldOverride(true, false, null, null));
    }

    @Test
    void spectatedAndFreeCameraEntitiesKeepTheirOwnNativeEffects() {
        Object player = new Object();
        assertFalse(ShaderNightVision.shouldOverride(true, true, player, new Object()));
        assertFalse(ShaderNightVision.shouldOverride(true, true, player, null));
    }

    @Test
    void cameraMatchingUsesEntityIdentityNotValueEquality() {
        String player = new String("player");
        String differentEntity = new String("player");
        assertEquals(player, differentEntity);
        assertNotSame(player, differentEntity);
        assertFalse(ShaderNightVision.shouldOverride(true, true, player, differentEntity));
        assertTrue(ShaderNightVision.shouldOverride(true, true, player, player));
    }

    @Test
    void togglingAndRespawningDoNotLeaveCachedShaderState() {
        Object first = new Object();
        Object respawned = new Object();
        assertTrue(ShaderNightVision.shouldOverride(true, true, first, first));
        assertFalse(ShaderNightVision.shouldOverride(false, true, first, first));
        assertFalse(ShaderNightVision.shouldOverride(true, false, null, null));
        assertFalse(ShaderNightVision.shouldOverride(true, true, respawned, first));
        assertTrue(ShaderNightVision.shouldOverride(true, true, respawned, respawned));
    }
}

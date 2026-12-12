package com.heihun.toolkits.client;

/** Shader-only override policy. Never invent effects for another camera entity or an unloaded world. */
public final class ShaderNightVision {
    public static final float FULL_STRENGTH = 1.0F;

    private ShaderNightVision() {}

    public static boolean shouldOverride(boolean enabled, boolean worldLoaded, Object localPlayer, Object cameraEntity) {
        return enabled && worldLoaded && localPlayer != null && cameraEntity == localPlayer;
    }
}

package com.heihun.toolkits.client;

import net.minecraft.network.chat.Component;

public final class ClientMessages {
    private ClientMessages() {}

    public static Component gammaStatus() {
        return Component.translatable("message.gamma.status", enabled(ClientState.isGammaEnabled()),
                Double.toString(ClientState.getGammaValue()), enabled(ClientState.isEnhancedGammaEnabled()),
                enabled(ClientState.isGammaLockEnabled()));
    }

    public static Component nightVisionStatus() {
        return Component.translatable("message.gamma.nightvision.status", enabled(ClientState.isNightVisionEnabled()));
    }

    private static Component enabled(boolean enabled) {
        return Component.translatable(enabled ? "message.gamma.enabled" : "message.gamma.disabled");
    }
}

package com.heihun.toolkits.client;

import com.heihun.toolkits.compat.xaero.XaeroMapClicks;
import com.heihun.toolkits.integration.IntegrationRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** Modern client-only callbacks. Does not require Xaero to be installed. */
public final class XaeroMapClient {
    private XaeroMapClient() {}

    public static void init() {
        XaeroMapClicks.configure(() -> "AVAILABLE".equals(IntegrationRuntime.status("htk:xaero")), ClientState::isMapSafeMode,
                () -> Minecraft.getInstance().gameMode == null || Minecraft.getInstance().gameMode.canHurtPlayer(),
                XaeroMapClient::unavailable);
    }

    private static void unavailable() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.level != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 1.0F));
        }
    }
}

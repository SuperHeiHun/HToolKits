package com.heihun.toolkits.client;

import com.heihun.toolkits.compat.xaero.XaeroMapClicks;
import com.heihun.toolkits.integration.IntegrationRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import com.heihun.toolkits.config.core.MapSound;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.List;

/** Modern client-only callbacks. Does not require Xaero to be installed. */
public final class XaeroMapClient {
    private XaeroMapClient() {}

    public static void init() {
        XaeroMapClicks.configure(() -> "AVAILABLE".equals(IntegrationRuntime.status("htk:xaero")), ClientState::isMapSafeMode,
                () -> Minecraft.getInstance().gameMode == null || Minecraft.getInstance().gameMode.canHurtPlayer(),
                XaeroMapClient::unavailable);
    }

    public static List<String> soundIds() {
        List<String> ids = new ArrayList<>(List.of(MapSound.DEFAULT, MapSound.OFF));
        BuiltInRegistries.SOUND_EVENT.keySet().stream().map(ResourceLocation::toString).sorted().forEach(ids::add);
        return ids;
    }

    public static boolean hasSound(String id) {
        if (MapSound.special(id)) return true;
        ResourceLocation key = ResourceLocation.tryParse(id);
        return key != null && BuiltInRegistries.SOUND_EVENT.containsKey(key);
    }

    private static void unavailable() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.level != null) {
            String id = ClientState.getMapSound();
            if (MapSound.OFF.equals(id)) return;
            var sound = MapSound.DEFAULT.equals(id) ? null : BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.tryParse(id));
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(
                    sound == null ? SoundEvents.NOTE_BLOCK_DIDGERIDOO.value() : sound, 1.0F));
        }
    }
}

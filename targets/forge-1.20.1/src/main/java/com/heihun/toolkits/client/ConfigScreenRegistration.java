package com.heihun.toolkits.client;

import com.heihun.toolkits.GammaMod;
import com.heihun.toolkits.client.config.OptionalConfigScreens;
import com.heihun.toolkits.integration.IntegrationRuntime;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModList;

public final class ConfigScreenRegistration {
    private ConfigScreenRegistration() {}

    public static void register() {
        if (!"AVAILABLE".equals(IntegrationRuntime.status("htk:yacl"))) return;
        if (!ModList.get().isLoaded(OptionalConfigScreens.YACL_MOD_ID)) return;
        ModList.get().getModContainerById(GammaMod.MOD_ID).ifPresent(container ->
                container.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                        () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> OptionalConfigScreens.create(parent))));
    }
}

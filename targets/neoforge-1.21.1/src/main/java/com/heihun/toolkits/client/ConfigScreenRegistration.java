package com.heihun.toolkits.client;

import com.heihun.toolkits.GammaMod;
import com.heihun.toolkits.client.config.OptionalConfigScreens;
import com.heihun.toolkits.integration.IntegrationRuntime;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class ConfigScreenRegistration {
    private ConfigScreenRegistration() {}

    public static void register() {
        if (!"AVAILABLE".equals(IntegrationRuntime.status("htk:yacl"))) return;
        if (!ModList.get().isLoaded(OptionalConfigScreens.YACL_MOD_ID)) return;
        ModList.get().getModContainerById(GammaMod.MOD_ID).ifPresent(container ->
                container.registerExtensionPoint(IConfigScreenFactory.class,
                        (IConfigScreenFactory) (modContainer, parent) -> OptionalConfigScreens.create(parent)));
    }
}

package com.heihun.toolkits;

import com.heihun.toolkits.config.ClientConfig;
import com.heihun.toolkits.tabtps.NeoTelemetry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(GammaMod.MOD_ID)
public final class GammaMod {
    public static final String MOD_ID = "htoolkits";

    public GammaMod(IEventBus modBus, ModContainer container) {
        modBus.addListener(NeoTelemetry::register);
        modBus.addListener(com.heihun.toolkits.extension.ExtensionBootstrap::onCommonSetup);
        com.heihun.toolkits.extension.ExtensionBootstrap.registerShutdownHook();
        CommonModuleBootstrap.initialize();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            // Preserve existing settings across the mod ID rename.
            container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC, "gamma-client.toml");
        }
    }
}

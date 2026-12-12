package com.heihun.toolkits.extension;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.logging.Logger;

/** NeoForge common-setup bridge; extensions themselves are discovered by NeoForge as normal Mods. */
public final class ExtensionBootstrap {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Extensions.NeoForge");
    private ExtensionBootstrap() { }

    public static void onCommonSetup(FMLCommonSetupEvent event) {
        ExtensionRuntime.initialize("1.0.2", FMLEnvironment.dist == Dist.CLIENT ? ExtensionSide.CLIENT : ExtensionSide.SERVER, LOGGER);
    }
}

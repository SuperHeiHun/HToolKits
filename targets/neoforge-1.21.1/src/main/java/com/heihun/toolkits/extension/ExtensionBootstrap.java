package com.heihun.toolkits.extension;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.GameShuttingDownEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.logging.Logger;

/** NeoForge common-setup bridge; extensions themselves are discovered by NeoForge as normal Mods. */
public final class ExtensionBootstrap {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Extensions.NeoForge");
    private ExtensionBootstrap() { }

    public static void registerShutdownHook() {
        NeoForge.EVENT_BUS.addListener(ExtensionBootstrap::onGameShuttingDown);
    }

    public static void onCommonSetup(FMLCommonSetupEvent event) {
        ExtensionRuntime.initialize("1.0.2", FMLEnvironment.dist == Dist.CLIENT ? ExtensionSide.CLIENT : ExtensionSide.SERVER, LOGGER);
    }

    public static void onGameShuttingDown(GameShuttingDownEvent event) {
        ExtensionRuntime.shutdown();
    }
}

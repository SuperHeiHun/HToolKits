package com.heihun.toolkits.extension;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.GameShuttingDownEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.util.logging.Logger;

/** Forge common-setup bridge; extensions themselves are discovered by Forge as normal Mods. */
public final class ExtensionBootstrap {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Extensions.Forge");
    private ExtensionBootstrap() { }

    public static void registerShutdownHook() {
        MinecraftForge.EVENT_BUS.addListener(ExtensionBootstrap::onGameShuttingDown);
    }

    public static void onCommonSetup(FMLCommonSetupEvent event) {
        ExtensionRuntime.initialize("2.0.0", FMLEnvironment.dist == Dist.CLIENT ? ExtensionSide.CLIENT : ExtensionSide.SERVER, LOGGER);
    }

    public static void onGameShuttingDown(GameShuttingDownEvent event) {
        ExtensionRuntime.shutdown();
    }
}

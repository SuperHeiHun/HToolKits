package com.heihun.toolkits.extension;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.util.logging.Logger;

/** Forge common-setup bridge; extensions themselves are discovered by Forge as normal Mods. */
public final class ExtensionBootstrap {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Extensions.Forge");
    private ExtensionBootstrap() { }

    public static void onCommonSetup(FMLCommonSetupEvent event) {
        ExtensionRuntime.initialize("1.0.2", FMLEnvironment.dist == Dist.CLIENT ? ExtensionSide.CLIENT : ExtensionSide.SERVER, LOGGER);
    }
}

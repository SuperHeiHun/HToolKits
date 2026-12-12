package com.heihun.toolkits;

import com.heihun.toolkits.config.ClientConfig;
import com.heihun.toolkits.tabtps.ForgeTelemetry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(GammaMod.MOD_ID)
public final class GammaMod {
    public static final String MOD_ID = "htoolkits";

    public GammaMod() {
        ForgeTelemetry.register();
        com.heihun.toolkits.antiboom.AntiBoomServer.init();
        // The server can safely discover the mod without loading any client classes.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            // Preserve existing settings across the mod ID rename.
            ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC, "gamma-client.toml");
        }
    }
}

package com.heihun.toolkits.legacy;

import com.heihun.toolkits.legacy.tabtps.LegacyTelemetry;
import com.heihun.toolkits.legacy.tabtps.LegacyTpsServerCommand;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Map;

@Mod(modid = GammaLegacyMod.MOD_ID, name = "HToolKits", version = "2.0.0", acceptableRemoteVersions = "*",
        dependencies = "after:xaeroworldmap")
public final class GammaLegacyMod {
    public static final String MOD_ID = "htoolkits";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LegacyTelemetry.register(event.getModConfigurationDirectory().toPath());
        LegacyCommonModuleBootstrap.initialize(event.getModConfigurationDirectory());
        if (event.getSide() == Side.CLIENT) {
            // Preserve existing settings across the mod ID rename.
            BuiltinModuleBootstrap.initialize(event.getModConfigurationDirectory().toPath().resolve("gamma.cfg"));
            LegacyClientEvents.register();
        }
    }

    @NetworkCheckHandler
    public boolean optionalPeer(Map<String, String> mods, Side side) { return true; }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new LegacyWhereCommand());
        LegacyTelemetry.reload();
        event.registerServerCommand(new com.heihun.toolkits.legacy.antiboom.AntiBoomCommand(
                com.heihun.toolkits.legacy.antiboom.AntiBoomHook.directory()));
        for (String name : new String[]{"tabtps", "htktps", "tickinfo", "mspt", "memory", "mem", "ram", "ping", "pingall"}) {
            event.registerServerCommand(new LegacyTpsServerCommand(name));
        }
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) { LegacyTelemetry.stopped(); }
}

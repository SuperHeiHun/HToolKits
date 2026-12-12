package com.heihun.toolkits.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.heihun.toolkits.GammaMod;
import com.heihun.toolkits.config.ClientConfig;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = GammaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    public static final KeyMapping TOGGLE_GAMMA = new KeyMapping("key.gamma.toggle_gamma",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.gamma");
    public static final KeyMapping TOGGLE_NIGHT_VISION = new KeyMapping("key.gamma.toggle_nightvision",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "key.categories.gamma");
    public static final KeyMapping TOGGLE_FREELOOK = new KeyMapping("key.htoolkits.freelook.toggle",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.gamma");
    public static final KeyMapping FREELOOK_CONFIG = new KeyMapping("key.htoolkits.freelook.config",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F8, "key.categories.gamma");

    private ClientModEvents() {}

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> BuiltinModuleBootstrap.initialize(XaeroMapClient::init));
        IntegrationBootstrap.initialize();
        ConfigScreenRegistration.register();
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_GAMMA);
        event.register(TOGGLE_NIGHT_VISION);
        event.register(TOGGLE_FREELOOK);
        event.register(FREELOOK_CONFIG);
    }

    @SubscribeEvent
    public static void configChanged(ModConfigEvent event) {
        if (event.getConfig().getSpec() == ClientConfig.SPEC
                && !(event instanceof ModConfigEvent.Unloading)) {
            BuiltinModuleBootstrap.reload();
        }
    }
}

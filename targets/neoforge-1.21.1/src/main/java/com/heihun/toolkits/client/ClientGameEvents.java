package com.heihun.toolkits.client;

import com.heihun.toolkits.GammaMod;
import com.heihun.toolkits.compat.xaero.XaeroMapClicks;
import com.heihun.toolkits.client.tabtps.TabTpsClient;
import com.heihun.toolkits.client.tabtps.TabTpsCommands;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import com.heihun.toolkits.module.NoFogModule;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = GammaMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientGameEvents {
    private static final ToggleKeyLatch GAMMA_KEY = new ToggleKeyLatch();
    private static final ToggleKeyLatch NIGHT_VISION_KEY = new ToggleKeyLatch();
    private static final EnhancedGammaController ENHANCED_GAMMA = new EnhancedGammaController();

    private ClientGameEvents() {}

    @SubscribeEvent
    public static void hud(net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) {
        CornerHud.render(event.getGuiGraphics());
    }

    @SubscribeEvent
    public static void removeFog(ViewportEvent.RenderFog event) {
        if (!ClientState.isNoFogRuntimeEnabled()) return;
        event.setNearPlaneDistance(NoFogModule.START);
        event.setFarPlaneDistance(NoFogModule.END);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void registerCommands(RegisterClientCommandsEvent event) {
        ClientCommands.register(event.getDispatcher());
        HtkCommands.register(event.getDispatcher());
        TabTpsCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        XaeroMapClicks.screenChanged(minecraft.screen);
        boolean gammaDown = ClientModEvents.TOGGLE_GAMMA.isDown();
        boolean nightVisionDown = ClientModEvents.TOGGLE_NIGHT_VISION.isDown();
        boolean gammaClicked = false;
        boolean nightVisionClicked = false;
        // Drain queued clicks even in menus. Never carry a menu/chat click into gameplay.
        while (ClientModEvents.TOGGLE_GAMMA.consumeClick()) {
            gammaClicked = true;
        }
        while (ClientModEvents.TOGGLE_NIGHT_VISION.consumeClick()) {
            nightVisionClicked = true;
        }
        boolean allowed = canToggle(minecraft);
        if (GAMMA_KEY.update(gammaDown, gammaClicked, allowed)) {
            ClientState.toggleGamma();
            minecraft.player.displayClientMessage(ClientMessages.gammaStatus(), true);
        }
        if (NIGHT_VISION_KEY.update(nightVisionDown, nightVisionClicked, allowed)) {
            ClientState.toggleNightVision();
            minecraft.player.displayClientMessage(ClientMessages.nightVisionStatus(), true);
        }
        ENHANCED_GAMMA.tick(minecraft.options.gamma());
        com.heihun.toolkits.client.freelook.FreeLookClient.tick(ClientModEvents.TOGGLE_FREELOOK, ClientModEvents.FREELOOK_CONFIG);
        TabTpsClient.tick();
    }

    private static boolean canToggle(Minecraft minecraft) {
        return minecraft.player != null && minecraft.level != null && minecraft.screen == null
                && minecraft.isWindowActive();
    }
}

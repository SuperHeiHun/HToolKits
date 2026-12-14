package com.heihun.toolkits.client;

import com.heihun.toolkits.config.core.ReconnectTimer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;

final class AutoReconnect {
    private static final ReconnectTimer<ServerData> TIMER = new ReconnectTimer<>();

    private AutoReconnect() {}

    static ServerData tick(Minecraft mc, boolean realms) {
        var settings = ClientState.getReconnect();
        if (mc.level != null && mc.player != null) {
            var server = mc.getCurrentServer();
            TIMER.joined(settings.enabled && !realms && !mc.hasSingleplayerServer() && server != null
                    && !server.isLan() ? server : null);
            return null;
        }
        return TIMER.tick(settings, mc.screen instanceof DisconnectedScreen, mc.screen instanceof ConnectScreen, Util.getMillis());
    }

    static void render(Screen screen, GuiGraphics graphics) {
        if (!(screen instanceof DisconnectedScreen)) return;
        long seconds = TIMER.secondsLeft(Util.getMillis());
        if (seconds == 0) return;
        var text = Component.translatable("message.htoolkits.reconnect", seconds, TIMER.nextAttempt());
        graphics.drawCenteredString(Minecraft.getInstance().font, text, screen.width / 2, 8, 0xFFFFAA);
    }
}

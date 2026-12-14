package com.heihun.toolkits.client;

import com.heihun.toolkits.config.core.HudPosition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

final class CornerHud {
    private CornerHud() {}

    static void render(GuiGraphics graphics) {
        HudPosition fps = ClientState.getFpsPosition(), coords = ClientState.getCoordsPosition();
        if (fps == HudPosition.OFF && coords == HudPosition.OFF) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        if (fps != HudPosition.OFF) draw(graphics, mc, fps, mc.getFps() + " FPS", false);
        if (coords != HudPosition.OFF && !mc.showOnlyReducedInfo()) {
            draw(graphics, mc, coords, HudPosition.coordinates(mc.player.getX(), mc.player.getY(), mc.player.getZ()), coords == fps);
        }
    }

    private static void draw(GuiGraphics graphics, Minecraft mc, HudPosition pos, String text, boolean second) {
        graphics.drawString(mc.font, text, pos.x(graphics.guiWidth(), mc.font.width(text)),
                pos.y(graphics.guiHeight(), mc.font.lineHeight, second), 0xFFFFFF, true);
    }
}

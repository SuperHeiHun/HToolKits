package com.heihun.toolkits.client;

import com.heihun.toolkits.config.core.HudPosition;
import com.heihun.toolkits.config.core.BladeCounts;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

final class CornerHud {
    private CornerHud() {}

    static void render(GuiGraphics graphics) {
        HudPosition fps = ClientState.getFpsPosition(), coords = ClientState.getCoordsPosition();
        HudPosition kills = ClientState.getKillsPosition(), souls = ClientState.getSoulsPosition();
        boolean blade = kills != HudPosition.OFF || souls != HudPosition.OFF;
        if (!blade && fps == HudPosition.OFF && coords == HudPosition.OFF) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        var rows = new HudPosition.Rows();
        if (fps != HudPosition.OFF) draw(graphics, mc, fps, mc.getFps() + " FPS", rows.next(fps));
        if (coords != HudPosition.OFF && !mc.showOnlyReducedInfo()) {
            draw(graphics, mc, coords, HudPosition.coordinates(mc.player.getX(), mc.player.getY(), mc.player.getZ()), rows.next(coords));
        }
        if (!blade) return;
        var stack = mc.player.getMainHandItem();
        if (stack.isEmpty() || !BladeCounts.isBlade(stack.getItem())) stack = mc.player.getOffhandItem();
        if (stack.isEmpty() || !BladeCounts.isBlade(stack.getItem())) return;
        var counts = BladeReader.read(stack);
        if (counts == null) return;
        if (kills != HudPosition.OFF) draw(graphics, mc, kills, I18n.get("hud.htoolkits.kills", counts.kills), rows.next(kills));
        if (souls != HudPosition.OFF) draw(graphics, mc, souls, I18n.get("hud.htoolkits.souls", counts.souls), rows.next(souls));
    }

    private static void draw(GuiGraphics graphics, Minecraft mc, HudPosition pos, String text, int row) {
        graphics.drawString(mc.font, text, pos.x(graphics.guiWidth(), mc.font.width(text)),
                pos.y(graphics.guiHeight(), mc.font.lineHeight, row), 0xFFFFFF, true);
    }
}

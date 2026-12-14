package com.heihun.toolkits.client.config;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** YACL 分类入口。每次进入子页都读取新的配置草稿。 */
final class ConfigHomeScreen extends Screen {
    enum Page {
        VISUALS("visuals"), TPS(null), CAMERA(null), PROTECTION(null), STATUS("home.status"),
        MAP("home.map"), PARTICLES("home.particles"), MISC("home.misc");

        private final String key;
        Page(String key) { this.key = key; }
        Component label() {
            return switch (this) {
                case TPS -> Component.literal("TabTPS");
                case CAMERA -> Component.literal("FreeLook");
                case PROTECTION -> Component.literal("AntiBoom");
                default -> Component.translatable("config.htoolkits." + key);
            };
        }
    }

    private final Screen parent;

    ConfigHomeScreen(Screen parent) {
        super(Component.translatable("config.htoolkits.home"));
        this.parent = parent;
    }

    @Override public void onClose() { minecraft.setScreen(parent); }

    @Override protected void init() {
        int margin = Math.min(10, width / 32), gap = Math.min(6, width / 64);
        int top = Math.min(29, height / 8), bottom = height - margin - 20;
        int w = width - margin * 2, h = bottom - gap - top;
        int half = (w - gap) / 2, right = margin + half + gap;
        int quarter = (w - half - gap * 2) / 2, last = right + quarter + gap;
        int row = (h - gap * 2) / 3, middle = top + row + gap, low = middle + row + gap;
        tile(Page.VISUALS, margin, top, half, row * 2 + gap);
        tile(Page.TPS, right, top, width - margin - right, row);
        tile(Page.CAMERA, right, middle, quarter, row);
        tile(Page.STATUS, last, middle, width - margin - last, bottom - gap - middle);
        tile(Page.PROTECTION, margin, low, last - gap - margin, bottom - gap - low);
        int small = Math.max(57, w / 8);
        tile(Page.MAP, margin, bottom, small, 20);
        tile(Page.PARTICLES, margin + small + gap, bottom, small, 20);
        tile(Page.MISC, margin + 2 * (small + gap), bottom, small, 20);
        tile(null, margin + 3 * (small + gap), bottom, w - 3 * (small + gap), 20);
    }

    private void tile(Page page, int x, int y, int w, int h) {
        addRenderableWidget(new Tile(page, x, y, w, h, button -> {
            if (page == null) onClose();
            else minecraft.setScreen(OptionalConfigScreens.editor(this, page));
        }));
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // 手动绘制按钮，避免新版 Screen 默认背景模糊遮住游戏画面。
        if (minecraft.level == null) g.fillGradient(0, 0, width, height, 0xFF293B47, 0xFF10171D);
        else g.fill(0, 0, width, height, 0x35000000);
        g.drawCenteredString(font, title, width / 2, (Math.min(29, height / 8) - font.lineHeight) / 2, 0xFFFFFF);
        for (var child : children()) if (child instanceof Tile tile) tile.render(g, mouseX, mouseY, delta);
    }

    private final class Tile extends Button {
        private final Page page;

        Tile(Page page, int x, int y, int w, int h, OnPress press) {
            super(x, y, w, h, page == null ? Component.translatable("gui.done") : page.label(), press, DEFAULT_NARRATION);
            this.page = page;
        }

        @Override public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hot = isHoveredOrFocused();
            g.fill(x, y, x + w, y + h, hot ? 0xCE000000 : 0x77000000);
            g.renderOutline(x, y, w, h, isFocused() ? 0xCCFFFFFF : 0x44BBBBBB);
            int tint = page == Page.MAP ? 0xFFB323 : page == Page.PARTICLES ? 0x34EEFF : page == Page.MISC ? 0xCFACFF : 0xFFFFFF;
            int cx = x + w / 2, cy = y + h / 2;
            int labelWidth = font.width(getMessage());
            if (page != null && page != Page.MAP && page != Page.PARTICLES && page != Page.MISC) {
                boolean horizontal = w > h * 2 && w >= labelWidth + 44;
                int size = Math.min(30, horizontal ? h - 8 : h - 21);
                if (size >= 12) {
                    int ix = horizontal ? cx - (size + 7 + labelWidth) / 2 : cx - size / 2;
                    int iy = horizontal ? cy - size / 2 : cy - (size + 15) / 2;
                    icon(g, page, ix, iy, size);
                    if (horizontal) cx = ix + size + 7 + labelWidth / 2;
                    else cy = iy + size + 6 + font.lineHeight / 2;
                }
            }
            float scale = Math.min(1F, (w - 6F) / Math.max(1, labelWidth));
            g.pose().pushPose();
            g.pose().translate(cx, cy, 0);
            g.pose().scale(scale, scale, 1);
            g.drawCenteredString(font, getMessage(), 0, -font.lineHeight / 2, tint);
            g.pose().popPose();
        }
    }

    // 使用 15×15 单色像素图标，按界面比例缩放，无额外纹理依赖。
    private static final int[] EYE = {0,0,0x07C0,0x1FF0,0x381C,0x6336,0x4771,0x4771,0x6336,0x381C,0x1FF0,0x07C0,0,0,0};
    private static final int[] PULSE = {0,0x3FFE,0x6003,0x6003,0x6203,0x6303,0x6583,0x6CDF,0x7843,0x6003,0x6003,0x3FFE,0,0x07C0,0x1FF0};
    private static final int[] CAMERA = {0,0x03E0,0x0630,0x3E3E,0x6003,0x63E3,0x6633,0x6413,0x6413,0x6633,0x63E3,0x6003,0x3FFE,0,0};
    private static final int[] SHIELD = {0x0080,0x03E0,0x0E38,0x380E,0x3006,0x3006,0x3026,0x3246,0x3186,0x180C,0x180C,0x0C18,0x0630,0x03E0,0x0080};
    private static final int[] SLIDERS = {0,0x0E00,0x1100,0x71FF,0x0E00,0,0x0070,0x0088,0x7F8F,0x0070,0,0x0700,0x0880,0x78FF,0x0700};

    private static void icon(GuiGraphics g, Page page, int x, int y, int size) {
        int[] rows = switch (page) {
            case VISUALS -> EYE;
            case TPS -> PULSE;
            case CAMERA -> CAMERA;
            case PROTECTION -> SHIELD;
            case STATUS -> SLIDERS;
            default -> throw new IllegalArgumentException(page.name());
        };
        for (int r = 0; r < rows.length; r++) {
            for (int col = 0; col < 15; col++) {
                if ((rows[r] & (0x4000 >> col)) == 0) continue;
                int start = col;
                while (col < 14 && (rows[r] & (0x2000 >> col)) != 0) col++;
                g.fill(x + start * size / 15, y + r * size / 15,
                        x + (col + 1) * size / 15, y + (r + 1) * size / 15, 0xFFFFFFFF);
            }
        }
    }
}

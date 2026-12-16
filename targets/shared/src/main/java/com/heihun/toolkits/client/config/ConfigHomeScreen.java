package com.heihun.toolkits.client.config;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 星空导航首页；具体设置仍由 YACL 管理，打开分类时读取新的草稿。 */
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
        Component description() { return text("home.card." + name().toLowerCase(Locale.ROOT)); }
    }

    private static final Page[][] GROUPS = {
            {Page.VISUALS, Page.TPS},
            {Page.CAMERA, Page.PROTECTION},
            {Page.PARTICLES, Page.MAP},
            {Page.STATUS, Page.MISC}
    };
    private static final String[] GROUP_NAMES = {"display", "features", "tools", "system"};
    private static final int[] ACCENTS = {0xAC79FF, 0x4ED5F4, 0xF8799C, 0x78D6A1};
    private final Screen parent;
    private final List<Tile> tiles = new ArrayList<>();
    private final List<Heading> headings = new ArrayList<>();
    private EditBox search;
    private String query = "";
    private int contentX, contentWidth, found;

    ConfigHomeScreen(Screen parent) {
        super(text("home"));
        this.parent = parent;
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("config.htoolkits." + key, args);
    }

    @Override public void onClose() { minecraft.setScreen(parent); }

    @Override protected void init() {
        contentWidth = Math.min(650, width - 24);
        contentX = (width - contentWidth) / 2;
        int searchWidth = Math.min(280, contentWidth);
        search = new EditBox(font, (width - searchWidth) / 2 + 12, 48, searchWidth - 24, 16, text("home.search"));
        search.setBordered(false);
        search.setMaxLength(80);
        search.setTextColor(0xDCE3F1);
        search.setHint(text("home.search"));
        search.setValue(query);
        search.setResponder(value -> { query = value; rebuildCards(); });
        addRenderableWidget(search);
        rebuildCards();
    }

    private void rebuildCards() {
        for (Tile tile : tiles) removeWidget(tile);
        tiles.clear();
        headings.clear();
        found = 0;
        int gap = 8;
        int cardWidth = (contentWidth - gap * 2) / 3;
        int available = height - 100;
        int sectionHeight = Math.min(132, Math.max(52, available / GROUPS.length));
        int cardHeight = Math.max(20, sectionHeight - 18);
        int y = 76;
        String needle = query.trim().toLowerCase(Locale.ROOT);
        for (int group = 0; group < GROUPS.length; group++) {
            var matches = new ArrayList<Page>();
            for (Page page : GROUPS[group]) {
                String keywords = page.label().getString() + " " + page.description().getString() + " " + page.name();
                if (keywords.toLowerCase(Locale.ROOT).contains(needle)) matches.add(page);
            }
            if (matches.isEmpty()) continue;
            headings.add(new Heading(GROUP_NAMES[group], y, matches.size(), ACCENTS[group]));
            for (int col = 0; col < matches.size(); col++) {
                Page page = matches.get(col);
                Tile tile = new Tile(page, contentX + col * (cardWidth + gap), y + 13, cardWidth, cardHeight,
                        color(page), button -> minecraft.setScreen(OptionalConfigScreens.editor(this, page)));
                tiles.add(tile);
                addRenderableWidget(tile);
                found++;
            }
            y += sectionHeight;
        }
        Tile done = new Tile(null, width / 2 - 45, height - 25, 90, 19, 0x78D3F7, button -> onClose());
        tiles.add(done);
        addRenderableWidget(done);
    }

    private static int color(Page page) {
        return switch (page) {
            case VISUALS -> 0xB080FF;
            case TPS -> 0xF5C76F;
            case CAMERA -> 0x55DEB0;
            case PROTECTION -> 0xFA7D9C;
            case PARTICLES -> 0x56D6F2;
            case MAP -> 0xA4DD70;
            case STATUS -> 0x779BFF;
            case MISC -> 0xC28EFF;
        };
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // 不调用 Screen 背景，避免新版自动模糊盖住自绘导航。
        g.fill(0, 0, width, height, 0xFF080B11);
        glow(g, -width / 12, height / 4, width / 2, 0x31416A);
        glow(g, width, height / 2, width / 2, 0x40234E);
        glow(g, width / 2, height, width / 3, 0x123A40);
        for (int x = 0; x < width; x += 24) g.fill(x, 0, x + 1, height, 0x093E5268);
        for (int y = 0; y < height; y += 24) g.fill(0, y, width, y + 1, 0x093E5268);
        for (int i = 0; i < 35; i++) {
            int x = Math.floorMod(i * 193 + 29, Math.max(1, width));
            int y = Math.floorMod(i * 83 + 17, Math.max(1, height));
            g.fill(x - 2, y - 2, x + 3, y + 3, 0x0C99BDFF);
            g.fill(x, y, x + 1, y + 1, 0x9CAACDEF);
        }
        g.pose().pushPose();
        g.pose().translate(width / 2F, 10, 0);
        g.pose().scale(1.5F, 1.5F, 1);
        g.drawCenteredString(font, title, 0, 0, 0x82D8FA);
        g.pose().popPose();
        g.drawCenteredString(font, text("home.count", found), width / 2, 30, 0x8792A7);
        rounded(g, search.getX() - 12, 41, search.getWidth() + 24, 25, 6, 0xFF252B38);
        rounded(g, search.getX() - 11, 42, search.getWidth() + 22, 23, 5, 0xFF10141D);
        for (Heading heading : headings) {
            int y = heading.y();
            g.fill(contentX + 1, y + 2, contentX + 4, y + 5, 0xFF000000 | heading.color());
            Component label = text("home.group." + heading.key());
            g.drawString(font, label, contentX + 10, y, 0xDDE3EF, false);
            int badgeX = contentX + 18 + font.width(label);
            g.drawString(font, Integer.toString(heading.count()), badgeX, y, 0x818BA1, false);
            g.fill(badgeX + 14, y + 4, contentX + contentWidth, y + 5, 0x202E3749);
        }
        if (found == 0) g.drawCenteredString(font, text("home.empty"), width / 2, 95, 0xA0AABD);
        search.render(g, mouseX, mouseY, delta);
        for (Tile tile : tiles) tile.render(g, mouseX, mouseY, delta);
    }

    private record Heading(String key, int y, int count, int color) {}

    private final class Tile extends Button {
        private final Page page;
        private final int accent;

        Tile(Page page, int x, int y, int w, int h, int accent, OnPress press) {
            super(x, y, w, h, page == null ? Component.translatable("gui.done") : page.label(), press, DEFAULT_NARRATION);
            this.page = page;
            this.accent = accent;
        }

        @Override public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hot = isHoveredOrFocused();
            rounded(g, x, y, w, h, 6, hot ? 0xFF000000 | accent : 0xFF252B35);
            rounded(g, x + 1, y + 1, w - 2, h - 2, 5, hot ? 0xFF1C2635 : 0xFF11151D);
            if (page == null) {
                g.drawCenteredString(font, getMessage(), x + w / 2, y + (h - font.lineHeight) / 2, 0xDDE5F4);
                return;
            }
            int inset = Math.min(12, w / 10);
            g.fillGradient(x + inset, y + h / 2 - 8, x + inset + 2, y + h / 2 + 8,
                    0xFF000000 | accent, 0xFF000000 | ((accent & 0xFEFEFE) >> 1));
            int tx = x + inset + 9;
            int room = w - inset - 23;
            boolean subtitle = h >= 36;
            int ty = y + (h - (subtitle ? 23 : font.lineHeight)) / 2;
            g.drawString(font, font.plainSubstrByWidth(getMessage().getString(), room), tx, ty, 0xE6EAF3, false);
            if (subtitle) g.drawString(font, font.plainSubstrByWidth(page.description().getString(), room), tx, ty + 14, 0x8A95AC, false);
            if (hot) g.drawString(font, ">", x + w - 11, y + (h - font.lineHeight) / 2, accent, false);
        }
    }

    private static void rounded(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
        radius = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        g.fill(x, y + radius, x + w, y + h - radius, color);
        for (int row = 0; row < radius; row++) {
            int dy = radius - row - 1;
            int inset = radius - (int) Math.sqrt(radius * radius - dy * dy);
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            g.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }

    private static void glow(GuiGraphics g, int cx, int cy, int radius, int color) {
        for (int i = 12; i > 0; i--) {
            int r = Math.max(1, radius * i / 12);
            rounded(g, cx - r, cy - r, r * 2, r * 2, r, 0x04000000 | color);
        }
    }
}

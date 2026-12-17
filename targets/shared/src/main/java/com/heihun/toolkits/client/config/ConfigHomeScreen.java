package com.heihun.toolkits.client.config;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 深色导航首页；具体设置仍由 YACL 管理，打开分类时读取新的草稿。 */
final class ConfigHomeScreen extends Screen {
    enum Page {
        VISUALS("visuals"), TPS(null), CAMERA(null), PROTECTION(null), STATUS("home.status"),
        MAP("home.map"), PARTICLES("home.particles"), UTILITY("home.utility"), HUD("home.hud"), CHAT("home.chat");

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
        String searchPinyin() {
            return switch (this) {
                case VISUALS -> "shijue sj liangdu ld yeshi ys gamma wumi wm fangkuailunkuo fklk dongtairgb dtrgb";
                case TPS -> "fuwuqixingneng fwqxn wanjialiebiao wjlb";
                case CAMERA -> "ziyoushijiao zysj ziyoujingtou zyjt shexiangji sxj jingtou jt pengzhuang pz";
                case PROTECTION -> "fanghu fh fangbengkui fbk baohu bh guize gz";
                case STATUS -> "mokuai mk jicheng jc kuozhan kz zhuangtai zt";
                case MAP -> "ditu dt chuansong cs tishiyin tsy";
                case PARTICLES -> "lizi lz yaoshui ys zhuangtai zt xiaoguo xg pingbi pb piliang pl";
                case UTILITY -> "shiyong sy chonglian cl zidongchonglian zdcl wenbenpingbi wbpb gui wupinlan wpl diliyumen portal";
                case HUD -> "hud fps zuobiao zb zuobiao bdj badaojian shadishu sds yaohunshu yhs";
                case CHAT -> "liaotian lt qianzhui qz chat lanliaotian";
            };
        }
    }

    private static final Page[][] GROUPS = {
            {Page.VISUALS, Page.CAMERA, Page.PARTICLES},
            {Page.UTILITY, Page.MAP},
            {Page.HUD},
            {Page.CHAT},
            {Page.TPS},
            {Page.PROTECTION},
            {Page.STATUS}
    };
    private static final String[] GROUP_NAMES = {"client_visual", "client_utility", "client_hud", "client_chat", "client_server", "server", "misc"};
    private static final String[] GROUP_PINYIN = {"kehuduan shijue", "kehuduan shiyong", "kehuduan hud", "kehuduan liaotian",
            "fuwuqiduan kehuduan", "fuwuqiduan", "zaxiang mokuai jicheng"};
    private static final int[] ACCENTS = {0xAC79FF, 0x4ED5F4, 0xF8799C, 0x78D6A1, 0xF5C76F, 0xFA7D9C, 0x779BFF};
    private final Screen parent;
    private final List<Tile> tiles = new ArrayList<>();
    private final List<Heading> headings = new ArrayList<>();
    private EditBox search;
    private String query = "";
    private int contentX, contentWidth, found, features;
    private int contentTop, contentBottom, contentHeight, cardHeight, rowHeight, maxScroll;
    private float scroll, targetScroll;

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
        search.setResponder(value -> { query = value; scroll = targetScroll = 0; rebuildCards(); });
        addRenderableWidget(search);
        rebuildCards();
    }

    private void rebuildCards() {
        for (Tile tile : tiles) removeWidget(tile);
        tiles.clear();
        headings.clear();
        found = 0;
        features = 0;
        int gap = 8;
        int cardWidth = (contentWidth - gap * 2) / 3;
        contentTop = 76;
        contentBottom = height - 35;
        int available = height - 100;
        rowHeight = Math.min(132, Math.max(65, available / GROUPS.length));
        cardHeight = Math.max(22, rowHeight - 20);
        int y = 76;
        String needle = normalize(query);
        for (int group = 0; group < GROUPS.length; group++) {
            var matches = new ArrayList<Page>();
            for (Page page : GROUPS[group]) {
                String keywords = normalize(page.label().getString() + " " + page.description().getString() + " "
                        + page.name() + " " + page.searchPinyin());
                if (com.heihun.toolkits.config.core.PinyinSearch.matches(keywords, needle)) matches.add(page);
            }
            if (matches.isEmpty()) continue;
            headings.add(new Heading(GROUP_NAMES[group], GROUP_PINYIN[group], y, matches.size(), ACCENTS[group]));
            for (int col = 0; col < matches.size(); col++) {
                Page page = matches.get(col);
                Tile tile = new Tile(page, contentX + col * (cardWidth + gap), y + 13, cardWidth, cardHeight,
                        color(page), button -> minecraft.setScreen(OptionalConfigScreens.editor(this, page)));
                tiles.add(tile);
                addRenderableWidget(tile);
                found++;
                features += pageFeatureCount(page);
            }
            y += rowHeight;
        }
        contentHeight = y - contentTop;
        maxScroll = Math.max(0, contentHeight - (contentBottom - contentTop));
        targetScroll = Math.min(targetScroll, maxScroll);
        scroll = Math.min(scroll, targetScroll);
        Tile done = new Tile(null, width / 2 - 45, height - 25, 90, 19, 0x78D3F7, button -> onClose());
        tiles.add(done);
        addRenderableWidget(done);
        layoutTiles();
    }

    /** Number of public features represented by one configuration entry. */
    private int featureCount() {
        return features;
    }

    private static int pageFeatureCount(Page page) {
        return switch (page) {
                case VISUALS -> 4;   // brightness/night vision, fog, outline, shader compatibility
                case CAMERA -> 1;    // FreeLook
                case PARTICLES -> 2; // effect particles and rain/snow
                case UTILITY -> 6;   // reconnect, filters, location query, item copy, portal GUI, statistics search
                case MAP -> 1;
                case HUD -> 2;       // FPS/coordinates and SlashBlade HUD
                case CHAT -> 1;
                case TPS -> 3;       // Tab, BossBar and ActionBar
                case PROTECTION -> 2;
                case STATUS -> 4;    // modules/integrations, F8 entry, commands and legacy font fix
        };
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
    }

    private void layoutTiles() {
        int index = 0;
        for (Heading heading : headings) {
            for (int col = 0; col < heading.count(); col++) {
                tiles.get(index++).setY(Math.round(heading.y() + 13 - scroll));
            }
        }
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return scrollBy(mouseX, mouseY, delta);
    }

    /** NeoForge 1.21 supplies horizontal and vertical scroll deltas separately. */
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        return scrollBy(mouseX, mouseY, vertical);
    }

    private boolean scrollBy(double mouseX, double mouseY, double delta) {
        if (maxScroll <= 0 || mouseX < contentX || mouseX > contentX + contentWidth
                || mouseY < contentTop || mouseY > contentBottom) return false;
        targetScroll = Math.max(0, Math.min(maxScroll, targetScroll - (float) delta * 24));
        return true;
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
            case UTILITY -> 0x4ED5F4;
            case HUD -> 0xF8799C;
            case CHAT -> 0x78D6A1;
        };
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        double elapsed = lastFrame == 0 ? 0 : Math.min(0.1, (now - lastFrame) / 1_000_000_000.0);
        lastFrame = now;
        scroll += (targetScroll - scroll) * (float) (1 - Math.exp(-12 * elapsed));
        if (Math.abs(targetScroll - scroll) < 0.1F) scroll = targetScroll;
        layoutTiles();
        // 不调用 Screen 背景，避免新版自动模糊盖住自绘导航。
        g.fill(0, 0, width, height, 0xFF080B11);
        g.fillGradient(0, 0, width, height, 0xFF151A24, 0xFF090C12);
        g.fill(0, 0, width, 1, 0xFF303746);
        g.fill(contentX - 8, contentTop - 3, contentX + contentWidth + 8, contentBottom, 0x16000000);
        g.pose().pushPose();
        g.pose().translate(width / 2F, 10, 0);
        g.pose().scale(1.5F, 1.5F, 1);
        g.drawCenteredString(font, title, 0, 0, 0x82D8FA);
        g.pose().popPose();
        g.drawCenteredString(font, text("home.count", found, featureCount()), width / 2, 30, 0x8792A7);
        rounded(g, search.getX() - 12, 41, search.getWidth() + 24, 25, 6, 0xFF252B38);
        rounded(g, search.getX() - 11, 42, search.getWidth() + 22, 23, 5, 0xFF10141D);
        g.enableScissor(contentX - 5, contentTop, contentX + contentWidth + 5, contentBottom);
        for (Heading heading : headings) {
            int y = Math.round(heading.y() - scroll);
            if (y + rowHeight < contentTop || y > contentBottom) continue;
            g.fill(contentX + 1, y + 2, contentX + 4, y + 5, 0xFF000000 | heading.color());
            Component label = text("home.group." + heading.key());
            String searchable = normalize(label.getString() + heading.pinyin());
            boolean match = normalize(query).isEmpty() || searchable.contains(normalize(query));
            g.drawString(font, label, contentX + 10, y, match ? 0xDDE3EF : 0xAAB4C5, false);
            int badgeX = contentX + 18 + font.width(label);
            g.drawString(font, Integer.toString(heading.count()), badgeX, y, 0x818BA1, false);
            g.fill(badgeX + 14, y + 4, contentX + contentWidth, y + 5, 0x202E3749);
        }
        if (found == 0) g.drawCenteredString(font, text("home.empty"), width / 2, 95, 0xA0AABD);
        for (Tile tile : tiles) if (tile.page != null) tile.render(g, mouseX, mouseY, delta);
        g.disableScissor();
        search.render(g, mouseX, mouseY, delta);
        for (Tile tile : tiles) if (tile.page == null) tile.render(g, mouseX, mouseY, delta);
        if (maxScroll > 0) {
            int trackX = contentX + contentWidth + 7;
            int trackH = contentBottom - contentTop;
            int thumbH = Math.max(18, trackH * trackH / Math.max(trackH, contentHeight));
            int thumbY = contentTop + (trackH - thumbH) * Math.round(scroll) / maxScroll;
            rounded(g, trackX, contentTop, 3, trackH, 2, 0x663A4354);
            rounded(g, trackX, thumbY, 3, thumbH, 2, 0xCC8B9DBA);
        }
    }

    private record Heading(String key, String pinyin, int y, int count, int color) {}
    private long lastFrame;

    private final class Tile extends Button {
        private final Page page;
        private final int accent;

        Tile(Page page, int x, int y, int w, int h, int accent, OnPress press) {
            super(x, y, w, h, page == null ? Component.translatable("gui.done") : page.label(), press, DEFAULT_NARRATION);
            this.page = page;
            this.accent = accent;
        }

        @Override public boolean mouseClicked(double x, double y, int button) {
            return (page == null || (y >= contentTop && y < contentBottom)) && super.mouseClicked(x, y, button);
        }

        @Override public boolean isMouseOver(double x, double y) {
            return (page == null || (y >= contentTop && y < contentBottom)) && super.isMouseOver(x, y);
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

}

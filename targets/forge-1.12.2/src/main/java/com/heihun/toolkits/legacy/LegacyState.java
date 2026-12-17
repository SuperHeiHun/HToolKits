package com.heihun.toolkits.legacy;

import com.heihun.toolkits.module.BuiltinModuleRuntime;
import com.heihun.toolkits.module.BlockOutlineModule;
import com.heihun.toolkits.config.core.OutlineColor;
import com.heihun.toolkits.config.core.MapSound;
import com.heihun.toolkits.config.core.HudPosition;
import com.heihun.toolkits.config.core.ReconnectSettings;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.EnumParticleTypes;
import com.heihun.toolkits.config.core.TextFilters;
import com.heihun.toolkits.config.core.TextFilters.Channel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.nio.file.Path;

public final class LegacyState {
    private static final double MIN_GAMMA = -500.0D;
    private static final double MAX_GAMMA = 500.0D;
    private static final String CATEGORY = "visuals";
    private static Configuration config;
    private static boolean gammaEnabled;
    private static double gammaValue = 16.0D;
    private static boolean nightVisionEnabled;
    private static boolean noFogEnabled;
    private static boolean hideWeather;
    private static boolean chatPrefixEnabled;
    private static boolean portalInventoryEnabled;
    private static ReconnectSettings reconnect = ReconnectSettings.DEFAULT;
    private static HudPosition fps = HudPosition.OFF, coords = HudPosition.OFF;
    private static HudPosition kills = HudPosition.OFF, souls = HudPosition.OFF;
    private static boolean mapSafeMode = true;
    private static String mapSound = MapSound.DEFAULT;
    private static volatile TextFilters filters = new TextFilters(java.util.Collections.emptyMap());
    private static boolean outlineEnabled;
    private static boolean outlineRgb;
    private static int outlineColor = OutlineColor.DEFAULT;

    private LegacyState() {}

    public static void load(Path suggestedFile) {
        File file = suggestedFile.toFile();
        config = new Configuration(file);
        config.load();
        reconnect = new ReconnectSettings(config.getBoolean("enabled", "reconnect", false, "自动重连"),
                config.getInt("attempts", "reconnect", 3, -1, ReconnectSettings.MAX_ATTEMPTS, "重连次数，-1 无限"),
                config.getInt("delay", "reconnect", 5, 1, ReconnectSettings.MAX_DELAY, "重连等待秒数"));
        hideWeather = config.getBoolean("hideWeather", CATEGORY, false, "隐藏雨雪和落雨粒子");
        chatPrefixEnabled = config.getBoolean("prefixEnabled", "chat", true, "在聊天消息前添加 HToolKits 前缀");
        portalInventoryEnabled = config.getBoolean("allowInventoryInPortal", "gui", false, "允许地狱门加载期间打开物品栏");
        fps = HudPosition.load(config.getString("fps", "hud", "OFF", "FPS 显示位置"));
        coords = HudPosition.load(config.getString("coords", "hud", "OFF", "坐标显示位置"));
        kills = HudPosition.load(config.getString("kills", "hud", "OFF", "拔刀剑杀敌数位置"));
        souls = HudPosition.load(config.getString("souls", "hud", "OFF", "拔刀剑耀魂数位置"));
        java.util.EnumMap<Channel, String> rules = new java.util.EnumMap<>(Channel.class);
        for (Channel channel : Channel.values())
            rules.put(channel, config.getString(channel.key(), "filters", "", "屏蔽包含指定文字的消息，多个关键词用 | 分隔"));
        filters = new TextFilters(rules);
        noFogEnabled = config.getBoolean("noFogEnabled", CATEGORY, false, "移除客户端渲染迷雾");
        String sound = config.getString("sound", "map", MapSound.DEFAULT, "传送不可用提示音：音效 ID、default 或 off");
        mapSound = MapSound.valid(sound) ? sound : MapSound.DEFAULT;
        outlineRgb = config.getBoolean("blockOutlineRgb", CATEGORY, false, "方块轮廓动态 RGB");
        String color = config.getString("blockOutlineColor", CATEGORY, OutlineColor.format(OutlineColor.DEFAULT),
                "方块选中轮廓：RRGGBB 或 RRGGBBAA");
        outlineColor = OutlineColor.valid(color) ? OutlineColor.parse(color) : OutlineColor.DEFAULT;
        outlineEnabled = config.getBoolean("blockOutlineEnabled", CATEGORY, false, "自定义方块选中轮廓颜色")
                && OutlineColor.valid(color);
        gammaEnabled = config.getBoolean("gammaEnabled", CATEGORY, false,
                "Whether to override gamma in the client lightmap.");
        gammaValue = config.get(CATEGORY, "gammaValue", 16.0D,
                "Custom gamma. A finite value from -500 to 500 is accepted.", MIN_GAMMA, MAX_GAMMA).getDouble();
        nightVisionEnabled = config.getBoolean("nightVisionEnabled", CATEGORY, false,
                "Render permanent night vision without adding a potion effect.");
        mapSafeMode = config.getBoolean("safemode", "map", true,
                "Apply Xaero's known-height and map-world connection safeguards even in creative mode. Does not scan blocks or bypass native permissions.");
        if (!Double.isFinite(gammaValue) || gammaValue < MIN_GAMMA || gammaValue > MAX_GAMMA) {
            gammaValue = 16.0D;
        }
        config.save();
    }

    public static boolean isGammaEnabled() {
        return gammaEnabled;
    }

    public static boolean isGammaRuntimeEnabled() {
        return gammaEnabled && BuiltinModuleRuntime.isEnabled("htk:gamma");
    }

    public static double getGammaValue() {
        return gammaValue;
    }

    public static ReconnectSettings getReconnect() { return reconnect; }

    public static void setReconnect(String key, int value) {
        ReconnectSettings next = reconnect.with(key, value);
        config.get("reconnect", "enabled", false).set(next.enabled);
        config.get("reconnect", "attempts", 3).set(next.attempts);
        config.get("reconnect", "delay", 5).set(next.delay);
        config.save();
        reconnect = next;
    }

    public static HudPosition getFpsPosition() { return fps; }
    public static HudPosition getCoordsPosition() { return coords; }
    public static HudPosition getKillsPosition() { return kills; }
    public static HudPosition getSoulsPosition() { return souls; }
    public static boolean isWeatherHidden() { return hideWeather; }
    public static boolean isChatPrefixEnabled() { return chatPrefixEnabled; }
    public static boolean isPortalInventoryEnabled() { return portalInventoryEnabled; }

    public static void setChatPrefixEnabled(boolean enabled) {
        config.get("chat", "prefixEnabled", false).set(enabled);
        config.save();
        chatPrefixEnabled = enabled;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.ingameGUI != null) mc.ingameGUI.getChatGUI().refreshChat();
    }

    public static void setPortalInventoryEnabled(boolean enabled) {
        config.get("gui", "allowInventoryInPortal", false).set(enabled);
        config.save();
        portalInventoryEnabled = enabled;
    }

    /** 1.12.2 only supports the named chat palette; AQUA is its closest built-in color to #00BFFF. */
    public static net.minecraft.util.text.ITextComponent prefixChat(net.minecraft.util.text.ITextComponent message) {
        if (!chatPrefixEnabled || message == null) return message;
        if (message.getUnformattedText().startsWith("[HToolKits]")) return message;
        boolean ownLine = message.getUnformattedText().indexOf('\n') >= 0 || message.getUnformattedText().indexOf('\r') >= 0;
        net.minecraft.util.text.TextComponentString prefix = new net.minecraft.util.text.TextComponentString("[HToolKits]");
        prefix.setStyle(new net.minecraft.util.text.Style().setColor(net.minecraft.util.text.TextFormatting.AQUA));
        return new net.minecraft.util.text.TextComponentString("").appendSibling(prefix)
                .appendText(ownLine ? "\n" : " ").appendSibling(message);
    }

    /** Called from the 1.12.2 portal transition bytecode before vanilla closes the screen. */
    public static void closePortalScreen(Object player) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!(player instanceof net.minecraft.client.entity.EntityPlayerSP)
                || !isPortalInventoryEnabled() || !(mc.currentScreen instanceof net.minecraft.client.gui.inventory.GuiContainer)) {
            ((net.minecraft.client.entity.EntityPlayerSP) player).closeScreen();
        }
    }

    /** Called from the 1.12.2 portal transition bytecode before vanilla clears the screen. */
    public static void displayPortalScreen(Object minecraft, Object screen) {
        Minecraft mc = (Minecraft) minecraft;
        if (isPortalInventoryEnabled() && screen == null
                && mc.currentScreen instanceof net.minecraft.client.gui.inventory.GuiContainer) return;
        mc.displayGuiScreen((net.minecraft.client.gui.GuiScreen) screen);
    }

    public static void setHideWeather(boolean hide) {
        config.get(CATEGORY, "hideWeather", false).set(hide);
        config.save();
        hideWeather = hide;
    }

    public static void setHud(String key, HudPosition position) {
        config.get("hud", key, "OFF").set(position.name());
        config.save();
        if ("fps".equals(key)) fps = position;
        else if ("coords".equals(key)) coords = position;
        else if ("kills".equals(key)) kills = position;
        else if ("souls".equals(key)) souls = position;
    }

    public static void rainParticle(WorldClient world, EnumParticleTypes type, double x, double y, double z,
                                    double vx, double vy, double vz, int[] data) {
        if (!hideWeather) world.spawnParticle(type, x, y, z, vx, vy, vz, data);
    }

    public static boolean isNoFogRuntimeEnabled() {
        return noFogEnabled && BuiltinModuleRuntime.isEnabled(com.heihun.toolkits.module.NoFogModule.ID);
    }

    public static void setNoFogEnabled(boolean enabled) {
        noFogEnabled = enabled;
        save();
    }

    public static boolean isNightVisionEnabled() {
        return nightVisionEnabled;
    }

    public static boolean isNightVisionRuntimeEnabled() {
        return nightVisionEnabled && BuiltinModuleRuntime.isEnabled("htk:night_vision");
    }

    public static void setFilter(Channel channel, String text) {
        java.util.EnumMap<Channel, String> draft = filters.draft();
        draft.put(channel, text);
        config.get("filters", channel.key(), "").set(text);
        config.save();
        filters = new TextFilters(draft);
    }

    public static String filterTitle(String text) { return filters.blocks(Channel.TITLE, text) ? "" : text; }
    public static String filterSubtitle(String text) { return filters.blocks(Channel.SUBTITLE, text) ? "" : text; }
    public static boolean blockOverlay(String text) { return filters.blocks(Channel.ACTIONBAR, text); }
    public static boolean blockChat(net.minecraft.util.text.ITextComponent text) {
        return text != null && filters.blocks(Channel.CHAT, text.getUnformattedText());
    }

    public static boolean isMapSafeMode() { return mapSafeMode; }
    public static String getMapSound() { return mapSound; }
    public static void setMapSound(String id) {
        config.get("map", "sound", MapSound.DEFAULT).set(id);
        config.save();
        mapSound = id;
    }

    public static void drawBlockOutline(AxisAlignedBB box, float red, float green, float blue, float alpha) {
        if (useOutlineColor()) {
            int color = outlineRgb ? OutlineColor.rainbow(outlineColor, System.nanoTime() / 1000000L) : outlineColor;
            RenderGlobal.drawSelectionBoundingBox(box, OutlineColor.red(color), OutlineColor.green(color),
                    OutlineColor.blue(color), OutlineColor.alpha(color));
        } else {
            RenderGlobal.drawSelectionBoundingBox(box, red, green, blue, alpha);
        }
    }

    public static int getOutlineColor() { return outlineColor; }
    public static boolean useOutlineColor() {
        return outlineEnabled && BuiltinModuleRuntime.isEnabled(BlockOutlineModule.ID);
    }

    public static void setOutlineEnabled(boolean enabled) { setOutline(enabled, outlineColor, outlineRgb); }
    public static void setOutlineRgb(boolean rgb) { setOutline(rgb || outlineEnabled, outlineColor, rgb); }

    public static void setOutline(boolean enabled, int color, boolean rgb) {
        outlineRgb = rgb;
        config.get(CATEGORY, "blockOutlineRgb", false).set(rgb);
        outlineEnabled = enabled;
        outlineColor = color;
        config.get(CATEGORY, "blockOutlineEnabled", false).set(enabled);
        config.get(CATEGORY, "blockOutlineColor", OutlineColor.format(OutlineColor.DEFAULT)).set(OutlineColor.format(color));
        config.save();
    }

    public static void setMapSafeMode(boolean enabled) {
        mapSafeMode = enabled;
        save();
    }

    public static void setGamma(double value) {
        requireValidGamma(value);
        gammaValue = value;
        gammaEnabled = true;
        save();
    }

    public static void setGammaEnabled(boolean enabled) {
        gammaEnabled = enabled;
        save();
    }

    public static void toggleGamma() {
        setGammaEnabled(!gammaEnabled);
    }

    public static void setNightVisionEnabled(boolean enabled) {
        nightVisionEnabled = enabled;
        save();
    }

    public static void toggleNightVision() {
        setNightVisionEnabled(!nightVisionEnabled);
    }

    public static float renderGamma(float vanillaGamma) {
        double result = vanillaGamma;
        if (isGammaRuntimeEnabled()) {
            result = gammaValue;
        }
            return Double.isFinite(result) ? (float) Math.min(result, Float.MAX_VALUE) : 16.0F;
    }

    /** Receives the GameSettings object left on the stack when the field read is replaced. */
    public static float renderGamma(Object settings) {
        return settings instanceof GameSettings
                ? renderGamma(((GameSettings) settings).gammaSetting) : 0.0F;
    }

    public static boolean shouldFakeNightVision(Object entity, Object potion) {
        if (!(entity instanceof net.minecraft.entity.EntityLivingBase)
                || !(potion instanceof net.minecraft.potion.Potion)) {
            return false;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        net.minecraft.entity.EntityLivingBase living = (net.minecraft.entity.EntityLivingBase) entity;
        if (isNightVisionRuntimeEnabled() && minecraft.player == living
                && potion == net.minecraft.init.MobEffects.NIGHT_VISION) {
            return true;
        }
        return living.isPotionActive((net.minecraft.potion.Potion) potion);
    }

    /** The original call is an instance call, so the transformed renderer receiver is passed first. */
    public static float nightVisionBrightness(Object renderer, Object entity, float partialTicks) {
        if (!(entity instanceof net.minecraft.entity.EntityLivingBase)) {
            return 0.0F;
        }
        net.minecraft.entity.EntityLivingBase living = (net.minecraft.entity.EntityLivingBase) entity;
        if (isNightVisionRuntimeEnabled() && living == Minecraft.getMinecraft().player) {
            return 1.0F;
        }
        net.minecraft.potion.PotionEffect effect = living.getActivePotionEffect(net.minecraft.init.MobEffects.NIGHT_VISION);
        if (effect == null) {
            return 0.0F;
        }
        int duration = effect.getDuration();
        if (duration > 200) {
            return 1.0F;
        }
        return 0.7F + net.minecraft.util.math.MathHelper.sin(
                (duration - partialTicks) * (float) Math.PI * 0.2F) * 0.3F;
    }

    private static void requireValidGamma(double value) {
        if (!Double.isFinite(value) || value < MIN_GAMMA || value > MAX_GAMMA) {
            throw new IllegalArgumentException("Gamma must be finite and between -500 and 500.");
        }
    }

    private static void save() {
        if (config == null) {
            return;
        }
        config.get(CATEGORY, "gammaEnabled", false).set(gammaEnabled);
        config.get(CATEGORY, "gammaValue", gammaValue).set(gammaValue);
        config.get(CATEGORY, "nightVisionEnabled", false).set(nightVisionEnabled);
        config.get(CATEGORY, "noFogEnabled", false).set(noFogEnabled);
        config.get("map", "safemode", true).set(mapSafeMode);
        config.save();
    }
}

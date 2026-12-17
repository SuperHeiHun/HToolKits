package com.heihun.toolkits.config;

import com.heihun.toolkits.particles.EffectParticleSettings;
import com.heihun.toolkits.config.core.OutlineColor;
import com.heihun.toolkits.config.core.HudPosition;
import com.heihun.toolkits.config.core.ReconnectSettings;
import com.heihun.toolkits.config.core.MapSound;
import com.heihun.toolkits.config.core.TextFilters.Channel;
import java.util.Locale;

/** Loader-independent parser for the public /htk configuration command. */
public final class HtkSettingsCommand {
    private HtkSettingsCommand() {}

    public interface Backend {
        default void setHud(String key, HudPosition position) { throw new IllegalArgumentException("HUD 不可用"); }
        default void setFilter(Channel channel, String text) { throw new IllegalArgumentException("文本屏蔽不可用"); }
        default boolean setMapSound(String id) { return false; }
        void setBoolean(String category, String key, boolean value);
        void setNumber(String category, String key, double value);
        default void setOutlineColor(int argb) { throw new IllegalArgumentException("方块轮廓不可用"); }
        default boolean isEffectRegistered(String id) { return false; }
        default void setEffectHidden(String id, boolean hidden) { throw new IllegalArgumentException("Effect particles unavailable"); }
    }

    public static final class Result {
        public final boolean success;
        public final String message;
        private Result(boolean success, String message) { this.success = success; this.message = message; }
        public static Result success(String message) { return new Result(true, message); }
        public static Result failure(String message) { return new Result(false, message); }
    }

    public static boolean usesBooleanValue(String category, String key) {
        if (category == null || key == null) return false;
        String normalizedCategory = category.toLowerCase(Locale.ROOT);
        String normalizedKey = key.toLowerCase(Locale.ROOT);
        if ("particles".equals(normalizedCategory)) return "enabled".equals(normalizedKey) || "all".equals(normalizedKey) || normalizedKey.contains(":");
        if ("tabtps".equals(normalizedCategory)) {
            return "tab".equals(normalizedKey) || "bossbar".equals(normalizedKey)
                    || "actionbar".equals(normalizedKey) || "source".equals(normalizedKey);
        }
        if ("gamma".equals(normalizedCategory)) {
            return "enabled".equals(normalizedKey) || "enhanced".equals(normalizedKey) || "lock".equals(normalizedKey);
        }
        return ("nightvision".equals(normalizedCategory) && "enabled".equals(normalizedKey))
                || ("weather".equals(normalizedCategory) && "hide".equals(normalizedKey))
                || ("reconnect".equals(normalizedCategory) && "enabled".equals(normalizedKey))
                || ("nofog".equals(normalizedCategory) && "enabled".equals(normalizedKey))
                || ("outline".equals(normalizedCategory) && ("enabled".equals(normalizedKey) || "rgb".equals(normalizedKey)))
                || ("map".equals(normalizedCategory) && "safemode".equals(normalizedKey))
                || ("chat".equals(normalizedCategory) && "prefix".equals(normalizedKey))
                || ("gui".equals(normalizedCategory) && "portal".equals(normalizedKey))
                || ("freelook".equals(normalizedCategory) && ("enabled".equals(normalizedKey) || "collision".equals(normalizedKey)));
    }

    public static Result apply(String category, String key, String value, Backend backend) {
        if (category == null || key == null || value == null || backend == null) return failure();
        String normalizedCategory = category.toLowerCase(Locale.ROOT);
        String normalizedKey = key.toLowerCase(Locale.ROOT);
        if ("hud".equals(normalizedCategory) && ("fps".equals(normalizedKey) || "coords".equals(normalizedKey)
                || "kills".equals(normalizedKey) || "souls".equals(normalizedKey))) {
            HudPosition position;
            try { position = HudPosition.parse(value); }
            catch (IllegalArgumentException invalid) { return Result.failure("可选位置：off、top_left、top_right、bottom_left、bottom_right"); }
            try {
                backend.setHud(normalizedKey, position);
                return Result.success("HTK hud." + normalizedKey + " = " + position.name().toLowerCase(Locale.ROOT));
            } catch (RuntimeException error) { return Result.failure(error.getMessage()); }
        }
        if (usesBooleanValue(normalizedCategory, normalizedKey)) {
            if (!"on".equalsIgnoreCase(value) && !"off".equalsIgnoreCase(value)) return failure();
            try {
                boolean enabled = "on".equalsIgnoreCase(value);
                if ("particles".equals(normalizedCategory) && normalizedKey.contains(":")) {
                    String id = EffectParticleSettings.normalizeId(normalizedKey);
                    if (!backend.isEffectRegistered(id)) return Result.failure("Unknown effect registry ID: " + id);
                    backend.setEffectHidden(id, enabled);
                    return Result.success("HTK particles " + id + " = " + (enabled ? "HIDDEN" : "VISIBLE"));
                }
                backend.setBoolean(normalizedCategory, normalizedKey, enabled);
                return Result.success("HTK " + normalizedCategory + "." + normalizedKey + " = " + (enabled ? "ON" : "OFF"));
            } catch (RuntimeException error) {
                return Result.failure(error.getMessage());
            }
        }
        if ("filter".equals(normalizedCategory)) {
            try {
                Channel channel = Channel.valueOf(normalizedKey.toUpperCase(Locale.ROOT));
                String rules = value.trim();
                if (rules.isEmpty()) return failure();
                backend.setFilter(channel, "clear".equalsIgnoreCase(rules) ? "" : rules);
                return Result.success("HTK filter." + channel.key() + " 已更新");
            } catch (RuntimeException error) { return Result.failure("无法设置文本屏蔽：" + error.getMessage()); }
        }
        if ("map".equals(normalizedCategory) && "sound".equals(normalizedKey)) {
            if (!MapSound.valid(value) || !backend.setMapSound(value))
                return Result.failure("请使用已注册的音效 ID（例如 minecraft:ui.button.click）、default 或 off");
            return Result.success("HTK map.sound = " + value);
        }
        if ("outline".equals(normalizedCategory) && "color".equals(normalizedKey)) {
            try {
                int color = OutlineColor.parse(value);
                backend.setOutlineColor(color);
                return Result.success("HTK outline.color = #" + OutlineColor.format(color) + " (ON)");
            } catch (RuntimeException error) {
                return Result.failure(error.getMessage());
            }
        }
        if ("reconnect".equals(normalizedCategory) && ("attempts".equals(normalizedKey) || "delay".equals(normalizedKey))) {
            try {
                int amount = Integer.parseInt(value);
                ReconnectSettings.DEFAULT.with(normalizedKey, amount);
                backend.setNumber(normalizedCategory, normalizedKey, amount);
                return Result.success("HTK reconnect." + normalizedKey + " = " + amount);
            } catch (NumberFormatException invalid) { return Result.failure("请输入整数"); }
            catch (RuntimeException error) { return Result.failure(error.getMessage()); }
        }
        if (isNumber(normalizedCategory, normalizedKey)) {
            final double number;
            try {
                number = Double.parseDouble(value);
            } catch (NumberFormatException error) {
                return failure();
            }
            if (!Double.isFinite(number)) return failure();
            try {
                backend.setNumber(normalizedCategory, normalizedKey, number);
                return Result.success("HTK " + normalizedCategory + "." + normalizedKey + " = " + value);
            } catch (RuntimeException error) {
                return Result.failure(error.getMessage());
            }
        }
        return failure();
    }

    public static String usage() {
        return "/htk <gamma|nightvision|nofog|map|freelook|tabtps|particles|outline|chat|gui> <配置项|效果ID> <数值|on/off>; /htk particles list; /htk outline color <RRGGBB|RRGGBBAA>; /htk outline rgb <on|off>; /htk filter <actionbar|title|subtitle|chat> <关键词|clear>; /htk weather hide <on|off>; /htk hud <fps|coords|kills|souls> <位置|off>; /htk reconnect <enabled|attempts|delay> <on/off|次数|秒>";
    }

    private static boolean isNumber(String category, String key) {
        return ("gamma".equals(category) && "value".equals(key))
                || ("freelook".equals(category) && ("distance".equals(key) || "sensitivity".equals(key)));
    }

    private static Result failure() { return Result.failure("Invalid setting. Use " + usage()); }
}

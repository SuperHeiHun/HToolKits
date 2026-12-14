package com.heihun.toolkits.config.core;

/** 各版本保留各自的默认提示音，配置中只保存音效事件 ID。 */
public final class MapSound {
    public static final String DEFAULT = "default";
    public static final String OFF = "off";

    private MapSound() {}

    public static boolean special(String id) { return DEFAULT.equals(id) || OFF.equals(id); }

    public static boolean valid(Object value) {
        if (!(value instanceof String)) return false;
        String id = (String) value;
        return special(id) || id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
    }
}

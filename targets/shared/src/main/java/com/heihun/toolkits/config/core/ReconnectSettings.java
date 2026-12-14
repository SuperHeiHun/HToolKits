package com.heihun.toolkits.config.core;

public final class ReconnectSettings {
    public static final ReconnectSettings DEFAULT = new ReconnectSettings(false, 3, 5);
    public static final int MAX_ATTEMPTS = 10000, MAX_DELAY = 86400;
    public final boolean enabled;
    public final int attempts, delay;

    public ReconnectSettings(boolean enabled, int attempts, int delay) {
        if (attempts < -1 || attempts > MAX_ATTEMPTS || delay < 1 || delay > MAX_DELAY)
            throw new IllegalArgumentException("重连次数须为 -1～10000，等待时间须为 1～86400 秒");
        this.enabled = enabled;
        this.attempts = attempts;
        this.delay = delay;
    }

    public ReconnectSettings with(String key, int value) {
        switch (key) {
            case "enabled": return new ReconnectSettings(value != 0, attempts, delay);
            case "attempts": return new ReconnectSettings(enabled, value, delay);
            case "delay": return new ReconnectSettings(enabled, attempts, value);
            default: throw new IllegalArgumentException("未知重连选项");
        }
    }
}

package com.heihun.toolkits.config.core;

/** 仅在原版断线页计时。连接期间保留次数，进入世界后才重置。 */
public final class ReconnectTimer<T> {
    private T target;
    private long attempts, deadline;
    private boolean waiting;

    public void joined(T server) {
        target = server;
        attempts = 0;
        waiting = false;
    }

    public T tick(ReconnectSettings settings, boolean disconnected, boolean connecting, long now) {
        if (!settings.enabled || (!disconnected && !connecting)) joined(null);
        if (target == null) return null;
        if (connecting) {
            if (waiting || attempts == 0) joined(null); // 手动连接其他服务器
            return null;
        }
        if (settings.attempts != -1 && attempts >= settings.attempts) {
            joined(null);
            return null;
        }
        if (!waiting) {
            waiting = true;
            deadline = now + settings.delay * 1000L;
        }
        if (now < deadline) return null;
        waiting = false;
        attempts++;
        return target;
    }

    public long nextAttempt() { return attempts + 1; }
    public long secondsLeft(long now) { return waiting ? Math.max(1, (deadline - now + 999) / 1000) : 0; }
}

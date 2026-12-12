package com.heihun.toolkits.tabtps;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Native-Minecraft text adapter for TabTPS's display modules and performance thresholds. */
public final class TpsFormatter {
    private TpsFormatter() {}

    public static String performance(double value, boolean mspt) {
        if (value < 0) return "unknown";
        if (mspt) return value <= 25 ? "good" : value <= 40 ? "medium" : "low";
        return value >= 18.5 ? "good" : value > 15 ? "medium" : "low";
    }

    public static String number(double value) {
        return value < 0 ? "N/A" : String.format(Locale.ROOT, "%.2f", value);
    }

    public static String source(ClientMetrics.Source source, boolean zh) {
        switch (source) {
            case SERVER: return "[S]";
            case ESTIMATED: return "[C]";
            default: return zh ? "[等待数据]" : "[Waiting for data]";
        }
    }

    public static String summary(ClientMetrics.View view, TpsSettings settings, TpsSettings.Display display, int ping, boolean zh) {
        MetricsSample sample = view.sample;
        List<String> modules = new ArrayList<>();
        if (settings.sourceEnabled()) modules.add("\u00a78" + source(view.source, zh) + "\u00a7r");
        for (String module : settings.modules(display)) {
            switch (module) {
                case "tps": modules.add("\u00a77TPS: " + colored(sample.tps(0), false, settings)); break;
                case "mspt": modules.add("\u00a77MSPT: " + colored(sample.tickTimes(0).average, true, settings)); break;
                case "ping": modules.add("\u00a77Ping: \u00a7f" + (ping < 0 ? "N/A" : ping + " ms")); break;
                case "memory": modules.add("\u00a77Heap: \u00a7f" + memory(sample)); break;
                case "cpu": modules.add("\u00a77CPU: \u00a7f" + number(sample.cpuPercent) + (sample.cpuPercent < 0 ? "" : "%")); break;
                case "players": modules.add("\u00a77Players: \u00a7f" + sample.players + (sample.maxPlayers > 0 ? "/" + sample.maxPlayers : "")); break;
                default: break;
            }
        }
        return String.join("\u00a77" + settings.separator(), modules) + "\u00a7r";
    }

    private static String colored(double value, boolean mspt, TpsSettings settings) {
        return "\u00a7" + (value < 0 ? '7' : settings.color(performance(value, mspt))) + number(value);
    }

    public static String memory(MetricsSample sample) {
        return sample.heapUsed < 0 ? "N/A" : (sample.heapUsed / 1048576L) + "/"
                + (sample.heapMax < 0 ? "?" : sample.heapMax / 1048576L) + " MiB";
    }

    public static List<String> tickInfo(ClientMetrics.View view, boolean zh) {
        return tickInfo(view, zh, true);
    }

    public static List<String> tickInfo(ClientMetrics.View view, boolean zh, boolean showSource) {
        List<String> lines = new ArrayList<>();
        MetricsSample sample = view.sample;
        lines.add("\u00a76[HToolKits TabTPS]" + (showSource ? " \u00a7f" + source(view.source, zh) : ""));
        lines.add("\u00a77TPS (5s/1m/5m/15m): \u00a7f" + number(sample.tps(0)) + " / " + number(sample.tps(1))
                + " / " + number(sample.tps(2)) + " / " + number(sample.tps(3)));
        lines.add(zh ? "\u00a77MSPT：平均 / 最小 / 最大（按 20 TPS 的 tick 数量划分窗口）" : "\u00a77MSPT: average / min / max (tick-count windows at 20 TPS)");
        String[] names = {"5s", "10s", "60s"};
        for (int i = 0; i < names.length; i++) {
            MetricsSample.TickStats stats = sample.tickTimes(i);
            lines.add("\u00a77  " + names[i] + ": \u00a7f" + number(stats.average) + " / " + number(stats.min) + " / " + number(stats.max));
        }
        if (view.source != ClientMetrics.Source.SERVER) {
            lines.add(zh ? "\u00a7e仅客户端无法获取真实 MSPT、服务端内存或 CPU；TPS 估算含网络抖动。"
                    : "\u00a7eClient-only: MSPT/server heap/CPU unavailable. Estimated TPS includes network jitter.");
        }
        return lines;
    }
}

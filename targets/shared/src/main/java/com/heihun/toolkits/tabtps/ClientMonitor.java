package com.heihun.toolkits.tabtps;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** Commands/settings shared with the Java 8 port; the UI adapters alone depend on Minecraft. */
public final class ClientMonitor {
    public final ClientMetrics metrics = new ClientMetrics();
    public final TpsSettings settings;

    public ClientMonitor(Path config) { settings = new TpsSettings(config); }

    public void execute(String command, String[] args, String self, List<Ping> pings, boolean zh, Consumer<String> reply) {
        if ((!"tabtps".equalsIgnoreCase(command) && !"ping".equalsIgnoreCase(command) && args.length != 0)
                || ("ping".equalsIgnoreCase(command) && args.length > 1)) {
            help(zh, reply);
            return;
        }
        switch (command.toLowerCase(Locale.ROOT)) {
            case "tabtps":
                if (args.length == 2 && ("tab".equalsIgnoreCase(args[0]) || "bossbar".equalsIgnoreCase(args[0])
                        || "actionbar".equalsIgnoreCase(args[0]))
                        && ("on".equalsIgnoreCase(args[1]) || "off".equalsIgnoreCase(args[1]))) {
                    try {
                        TpsSettings.Display display = TpsSettings.Display.valueOf(args[0].toUpperCase(Locale.ROOT));
                        boolean enabled = "on".equalsIgnoreCase(args[1]);
                        settings.setEnabled(display, enabled);
                        reply.accept("TabTPS " + display.name().toLowerCase(Locale.ROOT) + ": " + (enabled ? "ON" : "OFF"));
                    } catch (IllegalArgumentException error) { help(zh, reply); }
                } else { help(zh, reply); }
                break;
            case "tickinfo": case "mspt":
                for (String line : TpsFormatter.tickInfo(metrics.view(System.nanoTime(), pings.size()), zh, settings.sourceEnabled())) reply.accept(line);
                break;
            case "memory": case "mem": case "ram":
                ClientMetrics.View view = metrics.view(System.nanoTime(), pings.size());
                reply.accept((settings.sourceEnabled() ? TpsFormatter.source(view.source, zh) + " | " : "")
                        + "Heap used/max: " + TpsFormatter.memory(view.sample)
                        + " | Committed: " + (view.sample.heapCommitted < 0 ? "N/A" : view.sample.heapCommitted / 1048576L + " MiB"));
                if (view.sample.heapUsed < 0) reply.accept(zh ? "服务端未提供内存数据；不会用客户端内存冒充。" : "Server heap data unavailable; client heap is never substituted.");
                break;
            case "ping":
                String name = args.length == 0 ? self : args[0];
                for (Ping ping : pings) {
                    if (ping.name.equalsIgnoreCase(name)) {
                        reply.accept(ping.name + ": " + (ping.millis < 0 ? "N/A" : ping.millis + " ms"));
                        return;
                    }
                }
                reply.accept(zh ? "玩家不在客户端已知的玩家列表中。" : "Player not present in the client's player list.");
                break;
            case "pingall":
                int count = 0;
                int min = Integer.MAX_VALUE;
                int max = 0;
                long total = 0;
                for (Ping ping : pings) {
                    if (ping.millis < 0) continue;
                    count++;
                    min = Math.min(min, ping.millis);
                    max = Math.max(max, ping.millis);
                    total += ping.millis;
                }
                reply.accept(count == 0 ? "Ping: N/A" : "Ping (" + count + ") avg/min/max: " + (total / count) + " / " + min + " / " + max + " ms");
                break;
            default: help(zh, reply);
        }
    }

    private static void help(boolean zh, Consumer<String> reply) {
        reply.accept("/tabtps <tab|bossbar|actionbar> <on|off> | /htk tabtps source <on|off>");
    }

    public static final class Ping {
        public final String name;
        public final int millis;
        public Ping(String name, int millis) { this.name = name; this.millis = millis; }
    }
}

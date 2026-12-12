package com.heihun.toolkits.client.tabtps;

import com.heihun.toolkits.tabtps.ClientMetrics;
import com.heihun.toolkits.tabtps.ClientMonitor;
import com.heihun.toolkits.tabtps.TelemetryInbox;
import com.heihun.toolkits.tabtps.TpsFormatter;
import com.heihun.toolkits.tabtps.TpsSettings;
import com.heihun.toolkits.module.BuiltinModuleRuntime;
import com.heihun.toolkits.text.MinecraftText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.world.BossEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/** Loader-independent frontend for Minecraft 1.20.1 and 1.21.1. */
public final class TabTpsClient {
    private static ClientMonitor monitor;
    private static Object connection;
    private static Component footer;
    private static long lastUpdate;
    private static boolean updated;
    private static boolean bossVisible;
    private static final BossEvent BOSS = new BossEvent(UUID.randomUUID(), Component.empty(),
            BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_20) {};

    private TabTpsClient() {}

    private static ClientMonitor monitor() {
        if (monitor == null) {
            Minecraft minecraft = Minecraft.getInstance();
            monitor = new ClientMonitor(minecraft.gameDirectory.toPath().resolve("config/htoolkits-tabtps-client.properties"));
            TelemetryInbox.install((source, sample) -> minecraft.execute(() -> {
                if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps")) return;
                ClientPacketListener listener = minecraft.getConnection();
                if (listener != null && minecraft.level != null && listener.getConnection() == source) {
                    ensureConnection();
                    monitor.metrics.receive(source, sample, System.nanoTime());
                }
            }));
        }
        return monitor;
    }

    public static TpsSettings settings() { return monitor().settings; }

    public static void settingsChanged() {
        updated = false;
        if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps")) removeBoss();
        if (monitor != null && !monitor.settings.enabled(TpsSettings.Display.BOSSBAR)) removeBoss();
    }

    private static void ensureConnection() {
        Minecraft minecraft = Minecraft.getInstance();
        Object current = minecraft.getConnection() == null ? null : minecraft.getConnection().getConnection();
        if (connection != current) {
            removeBoss();
            connection = current;
            monitor().metrics.reset(current);
            footer = null;
            updated = false;
        }
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientMonitor client = monitor();
        if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps")) {
            footer = null;
            removeBoss();
            return;
        }
        ensureConnection();
        if (connection == null || minecraft.level == null || minecraft.player == null) {
            footer = null;
            removeBoss();
            return;
        }
        if (!client.settings.enabled(TpsSettings.Display.BOSSBAR)) removeBoss();
        long now = System.nanoTime();
        if (updated && now - lastUpdate < 1_000_000_000L) return;
        updated = true;
        lastUpdate = now;
        List<ClientMonitor.Ping> pings = pings();
        int ping = minecraft.getConnection().getPlayerInfo(minecraft.player.getUUID()) == null ? -1
                : minecraft.getConnection().getPlayerInfo(minecraft.player.getUUID()).getLatency();
        ClientMetrics.View view = client.metrics.view(now, pings.size());
        boolean zh = chinese();
        footer = MinecraftText.colored(TpsFormatter.summary(view, client.settings, TpsSettings.Display.TAB, ping, zh));
        if (client.settings.enabled(TpsSettings.Display.ACTIONBAR)) {
            minecraft.gui.setOverlayMessage(MinecraftText.colored(TpsFormatter.summary(view, client.settings,
                    TpsSettings.Display.ACTIONBAR, ping, zh)), false);
        }
        if (client.settings.enabled(TpsSettings.Display.BOSSBAR)) {
            BOSS.setName(MinecraftText.colored(TpsFormatter.summary(view, client.settings, TpsSettings.Display.BOSSBAR, ping, zh)));
            BOSS.setProgress(client.settings.bossProgress(view.sample));
            String performance = TpsFormatter.performance(view.sample.tps(0), false);
            BOSS.setColor("good".equals(performance) ? BossEvent.BossBarColor.GREEN
                    : "medium".equals(performance) ? BossEvent.BossBarColor.YELLOW
                    : "low".equals(performance) ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.WHITE);
            // Replacing our own ID is safe even if a world change or another mod cleared the map.
            minecraft.gui.getBossOverlay().update(ClientboundBossEventPacket.createAddPacket(BOSS));
            bossVisible = true;
        }
    }

    private static void removeBoss() {
        if (bossVisible) {
            Minecraft.getInstance().gui.getBossOverlay().update(ClientboundBossEventPacket.createRemovePacket(BOSS.getId()));
            bossVisible = false;
        }
    }

    public static void timePacket(long worldTime) {
        if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps")) return;
        monitor();
        ensureConnection();
        monitor.metrics.timePacket(worldTime, System.nanoTime());
    }

    public static Component appendFooter(Component original) {
        if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps") || monitor == null || footer == null || !monitor.settings.enabled(TpsSettings.Display.TAB)) return original;
        return original == null ? footer : original.copy().append(Component.literal("\n")).append(footer);
    }

    public static void command(String name, String[] args, Consumer<Component> reply) {
        if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps")) return;
        Minecraft minecraft = Minecraft.getInstance();
        monitor();
        ensureConnection();
        monitor.execute(name, args, minecraft.player == null ? "" : minecraft.player.getGameProfile().getName(),
                pings(), chinese(), line -> reply.accept(MinecraftText.colored(line)));
        updated = false;
    }

    private static List<ClientMonitor.Ping> pings() {
        List<ClientMonitor.Ping> values = new ArrayList<>();
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        if (listener != null) {
            for (PlayerInfo info : listener.getOnlinePlayers()) values.add(new ClientMonitor.Ping(info.getProfile().getName(), info.getLatency()));
        }
        return values;
    }

    private static boolean chinese() { return Minecraft.getInstance().getLanguageManager().getSelected().startsWith("zh"); }
}

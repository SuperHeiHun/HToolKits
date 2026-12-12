package com.heihun.toolkits.legacy.tabtps;

import com.heihun.toolkits.tabtps.ClientMetrics;
import com.heihun.toolkits.tabtps.ClientMonitor;
import com.heihun.toolkits.tabtps.TelemetryInbox;
import com.heihun.toolkits.tabtps.TpsFormatter;
import com.heihun.toolkits.tabtps.TpsSettings;
import com.heihun.toolkits.module.BuiltinModuleRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.network.play.server.SPacketTimeUpdate;
import net.minecraft.network.play.server.SPacketUpdateBossInfo;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class LegacyTabTpsClient {
    private static ClientMonitor monitor;
    private static NetHandlerPlayClient connection;
    private static ITextComponent footer;
    private static long lastUpdate;
    private static boolean updated;
    private static boolean bossVisible;
    private static final BossInfoServer BOSS = new BossInfoServer(new TextComponentString(""), BossInfo.Color.GREEN, BossInfo.Overlay.NOTCHED_20);

    private LegacyTabTpsClient() {}

    public static TpsSettings settings() {
        init();
        return monitor.settings;
    }

    public static void init() {
        if (monitor != null) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        monitor = new ClientMonitor(minecraft.mcDataDir.toPath().resolve("config/htoolkits-tabtps-client.properties"));
        TelemetryInbox.install((source, sample) -> minecraft.addScheduledTask(() -> {
            if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps")) return;
            if (minecraft.getConnection() == source && minecraft.world != null) {
                ensureConnection();
                monitor.metrics.receive(source, sample, System.nanoTime());
            }
        }));
    }

    private static void ensureConnection() {
        NetHandlerPlayClient current = Minecraft.getMinecraft().getConnection();
        if (connection != current) {
            removeBoss();
            connection = current;
            monitor.metrics.reset(current);
            footer = null;
            updated = false;
        }
    }

    public static void tick() {
        init();
        if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps")) {
            footer = null;
            removeBoss();
            return;
        }
        ensureConnection();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (connection == null || minecraft.world == null || minecraft.player == null) {
            footer = null;
            removeBoss();
            return;
        }
        if (!monitor.settings.enabled(TpsSettings.Display.BOSSBAR)) removeBoss();
        long now = System.nanoTime();
        if (updated && now - lastUpdate < 1_000_000_000L) return;
        updated = true;
        lastUpdate = now;
        int ping = connection.getPlayerInfo(minecraft.player.getUniqueID()) == null ? -1
                : connection.getPlayerInfo(minecraft.player.getUniqueID()).getResponseTime();
        ClientMetrics.View view = monitor.metrics.view(now, connection.getPlayerInfoMap().size());
        boolean zh = chinese();
        footer = new TextComponentString(TpsFormatter.summary(view, monitor.settings, TpsSettings.Display.TAB, ping, zh));
        if (monitor.settings.enabled(TpsSettings.Display.ACTIONBAR)) {
            minecraft.ingameGUI.setOverlayMessage(TpsFormatter.summary(view, monitor.settings, TpsSettings.Display.ACTIONBAR, ping, zh), false);
        }
        if (monitor.settings.enabled(TpsSettings.Display.BOSSBAR)) {
            BOSS.setName(new TextComponentString(TpsFormatter.summary(view, monitor.settings, TpsSettings.Display.BOSSBAR, ping, zh)));
            BOSS.setPercent(monitor.settings.bossProgress(view.sample));
            String performance = TpsFormatter.performance(view.sample.tps(0), false);
            BOSS.setColor("good".equals(performance) ? BossInfo.Color.GREEN : "medium".equals(performance)
                    ? BossInfo.Color.YELLOW : "low".equals(performance) ? BossInfo.Color.RED : BossInfo.Color.WHITE);
            bossPacket(SPacketUpdateBossInfo.Operation.ADD);
            bossVisible = true;
        }
    }

    private static void bossPacket(SPacketUpdateBossInfo.Operation operation) {
        Minecraft.getMinecraft().ingameGUI.getBossOverlay().read(new SPacketUpdateBossInfo(operation, BOSS));
    }

    private static void removeBoss() {
        if (bossVisible) {
            bossPacket(SPacketUpdateBossInfo.Operation.REMOVE);
            bossVisible = false;
        }
    }

    /** Called by the 1.12.2 core transformer after the time packet is handled on the client thread. */
    public static void onTimePacket(Object packet) {
        if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps")) return;
        init();
        ensureConnection();
        monitor.metrics.timePacket(((SPacketTimeUpdate) packet).getTotalWorldTime(), System.nanoTime());
    }

    /** Decorates only the read, leaving the server-owned footer unchanged. */
    public static Object appendFooter(Object original) {
        if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps") || monitor == null || footer == null || !monitor.settings.enabled(TpsSettings.Display.TAB)) return original;
        return original == null ? footer : ((ITextComponent) original).createCopy().appendText("\n").appendSibling(footer);
    }

    public static void command(String command, String[] args, Consumer<String> reply) {
        if (!BuiltinModuleRuntime.isEnabled("htk:tab_tps")) return;
        init();
        ensureConnection();
        List<ClientMonitor.Ping> pings = new ArrayList<>();
        if (connection != null) {
            for (NetworkPlayerInfo info : connection.getPlayerInfoMap()) pings.add(new ClientMonitor.Ping(info.getGameProfile().getName(), info.getResponseTime()));
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        monitor.execute(command, args, minecraft.player == null ? "" : minecraft.player.getName(), pings, chinese(), reply);
        updated = false;
    }

    private static boolean chinese() {
        return Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode().startsWith("zh");
    }
}

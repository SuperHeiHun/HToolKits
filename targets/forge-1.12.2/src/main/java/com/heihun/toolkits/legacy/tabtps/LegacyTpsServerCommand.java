package com.heihun.toolkits.legacy.tabtps;

import com.heihun.toolkits.tabtps.ClientMetrics;
import com.heihun.toolkits.tabtps.MetricsSample;
import com.heihun.toolkits.tabtps.TpsFormatter;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public final class LegacyTpsServerCommand extends CommandBase {
    private final String name;
    public LegacyTpsServerCommand(String name) { this.name = name; }
    @Override public String getName() { return name; }
    @Override public String getUsage(ICommandSender sender) { return "/" + name; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return !LegacyTelemetry.SETTINGS.operatorOnly || sender.canUseCommand(2, "htktps");
    }
    @Override public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (("tabtps".equals(name) || "htktps".equals(name)) && args.length == 1 && "reload".equalsIgnoreCase(args[0])) {
            if (!sender.canUseCommand(2, "htktps")) { reply(sender, "OP level 2 required."); return; }
            LegacyTelemetry.reload();
            reply(sender, "HToolKits TabTPS server policy reloaded.");
            return;
        }
        MetricsSample sample = LegacyTelemetry.metrics(server).snapshot(server.getCurrentPlayerCount(), server.getMaxPlayers());
        if (!sender.canUseCommand(2, "htktps")) sample = sample.withoutPrivateMetrics(LegacyTelemetry.SETTINGS.shareMemory, LegacyTelemetry.SETTINGS.shareCpu);
        if ("memory".equals(name) || "mem".equals(name) || "ram".equals(name)) {
            reply(sender, "Server heap used/max: " + TpsFormatter.memory(sample) + " | Committed: "
                    + (sample.heapCommitted < 0 ? "N/A" : sample.heapCommitted / 1048576L + " MiB"));
        } else if ("ping".equals(name)) {
            EntityPlayerMP player = server.getPlayerList().getPlayerByUsername(args.length == 0 ? sender.getName() : args[0]);
            reply(sender, player == null ? "Player not found." : player.getName() + ": " + player.ping + " ms");
        } else if ("pingall".equals(name)) {
            int count = 0, min = Integer.MAX_VALUE, max = 0;
            long total = 0;
            for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
                if (player.ping < 0) continue;
                count++; total += player.ping; min = Math.min(min, player.ping); max = Math.max(max, player.ping);
            }
            reply(sender, count == 0 ? "Ping: N/A" : "Ping avg/min/max: " + total / count + " / " + min + " / " + max + " ms");
        } else {
            for (String line : TpsFormatter.tickInfo(new ClientMetrics.View(sample, ClientMetrics.Source.SERVER), false)) reply(sender, line);
        }
    }
    private static void reply(ICommandSender sender, String line) { sender.sendMessage(com.heihun.toolkits.legacy.LegacyState.prefixChat(new TextComponentString(line))); }
}

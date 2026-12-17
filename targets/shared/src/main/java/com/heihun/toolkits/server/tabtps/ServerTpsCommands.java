package com.heihun.toolkits.server.tabtps;

import com.heihun.toolkits.tabtps.ClientMetrics;
import com.heihun.toolkits.tabtps.MetricsSample;
import com.heihun.toolkits.tabtps.ServerMetrics;
import com.heihun.toolkits.tabtps.ServerTpsSettings;
import com.heihun.toolkits.tabtps.TpsFormatter;
import com.heihun.toolkits.text.MinecraftText;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/** Read-only queries also work for a vanilla client when only the server installs HToolKits. */
public final class ServerTpsCommands {
    private ServerTpsCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher,
                                Function<MinecraftServer, ServerMetrics> metrics,
                                Supplier<ServerTpsSettings> settings, Runnable reload, ToIntFunction<ServerPlayer> latency) {
        for (String name : new String[]{"tickinfo", "mspt", "memory", "mem", "ram", "pingall"}) {
            dispatcher.register(Commands.literal(name).requires(source -> allowed(source, settings.get()))
                    .executes(context -> query(name, context.getSource(), metrics, settings.get(), latency)));
        }
        dispatcher.register(Commands.literal("ping").requires(source -> allowed(source, settings.get()))
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayer();
                    return reply(context.getSource(), player == null ? "Use /ping <player> from the console."
                            : player.getGameProfile().getName() + ": " + latency.applyAsInt(player) + " ms");
                })
                .then(Commands.argument("player", StringArgumentType.word()).executes(context -> {
                    ServerPlayer player = context.getSource().getServer().getPlayerList()
                            .getPlayerByName(StringArgumentType.getString(context, "player"));
                    return reply(context.getSource(), player == null ? "Player not found." : player.getGameProfile().getName() + ": " + latency.applyAsInt(player) + " ms");
                })));
        for (String name : new String[]{"tabtps", "htktps"}) {
            dispatcher.register(Commands.literal(name).requires(source -> allowed(source, settings.get()))
                    .executes(context -> query("tickinfo", context.getSource(), metrics, settings.get(), latency))
                    .then(Commands.literal("status").executes(context -> query("tickinfo", context.getSource(), metrics, settings.get(), latency)))
                    .then(Commands.literal("reload").requires(source -> source.hasPermission(2)).executes(context -> {
                        reload.run();
                        return reply(context.getSource(), "HToolKits TabTPS server policy reloaded.");
                    })));
        }
    }

    private static boolean allowed(CommandSourceStack source, ServerTpsSettings settings) {
        return !settings.operatorOnly || source.hasPermission(2);
    }

    private static int query(String command, CommandSourceStack source,
                             Function<MinecraftServer, ServerMetrics> metrics, ServerTpsSettings settings, ToIntFunction<ServerPlayer> latency) {
        MinecraftServer server = source.getServer();
        MetricsSample sample = metrics.apply(server).snapshot(server.getPlayerCount(), server.getMaxPlayers());
        if (!source.hasPermission(2)) sample = sample.withoutPrivateMetrics(settings.shareMemory, settings.shareCpu);
        if ("memory".equals(command) || "mem".equals(command) || "ram".equals(command)) {
            return reply(source, "Server heap used/max: " + TpsFormatter.memory(sample) + " | Committed: "
                    + (sample.heapCommitted < 0 ? "N/A" : sample.heapCommitted / 1048576L + " MiB"));
        }
        if ("pingall".equals(command)) {
            int count = 0;
            long sum = 0;
            int min = Integer.MAX_VALUE;
            int max = 0;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                int ping = latency.applyAsInt(player);
                if (ping < 0) continue;
                count++;
                sum += ping;
                min = Math.min(min, ping);
                max = Math.max(max, ping);
            }
            return reply(source, count == 0 ? "Ping: N/A" : "Ping avg/min/max: " + sum / count + " / " + min + " / " + max + " ms");
        }
        for (String line : TpsFormatter.tickInfo(new ClientMetrics.View(sample, ClientMetrics.Source.SERVER), false)) reply(source, line);
        return 1;
    }

    private static int reply(CommandSourceStack source, String line) {
        source.sendSuccess(() -> com.heihun.toolkits.text.ChatPrefix.decorate(MinecraftText.colored(line), true), false);
        return 1;
    }
}

package com.heihun.toolkits.legacy.tabtps;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.IClientCommand;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public final class LegacyTpsClientCommand extends CommandBase implements IClientCommand {
    private final String name;
    public LegacyTpsClientCommand(String name) { this.name = name; }
    @Override public String getName() { return name; }
    @Override public String getUsage(ICommandSender sender) { return "/tabtps <tab|bossbar|actionbar> <on|off>"; }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) { return true; }
    @Override public boolean allowUsageWithoutPrefix(ICommandSender sender, String message) { return false; }
    @Override public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length != 2 || !("tab".equalsIgnoreCase(args[0]) || "bossbar".equalsIgnoreCase(args[0]) || "actionbar".equalsIgnoreCase(args[0]))
                || !("on".equalsIgnoreCase(args[1]) || "off".equalsIgnoreCase(args[1]))) {
            sender.sendMessage(com.heihun.toolkits.legacy.LegacyState.prefixChat(new TextComponentString("/tabtps <tab|bossbar|actionbar> <on|off>")));
            return;
        }
        LegacyTabTpsClient.command(name, args, line -> sender.sendMessage(com.heihun.toolkits.legacy.LegacyState.prefixChat(new TextComponentString(line))));
    }
    @Override public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos target) {
        if (!"tabtps".equals(name)) return Collections.emptyList();
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "tab", "bossbar", "actionbar");
        if (args.length == 2) return getListOfStringsMatchingLastWord(args, "on", "off");
        return Collections.emptyList();
    }
}

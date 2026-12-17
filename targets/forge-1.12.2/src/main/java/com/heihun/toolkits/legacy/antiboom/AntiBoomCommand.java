package com.heihun.toolkits.legacy.antiboom;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.io.File;
import java.util.Collections;
import java.util.List;

/** Server-side /antiboom command, mirroring the original plugin (reload, OP only). */
public final class AntiBoomCommand extends CommandBase {
    private final File configDirectory;

    public AntiBoomCommand(File configDirectory) { this.configDirectory = configDirectory; }

    @Override public String getName() { return "antiboom"; }

    @Override public String getUsage(ICommandSender sender) { return "用法: /antiboom reload"; }

    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender.canUseCommand(2, "antiboom");
    }

    @Override public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length == 1 && "reload".equalsIgnoreCase(args[0])) {
            long milliseconds = AntiBoomHook.reload(configDirectory);
            sender.sendMessage(com.heihun.toolkits.legacy.LegacyState.prefixChat(new TextComponentString("AntiBoom 配置已重新加载 (" + milliseconds + "ms)。")));
            return;
        }
        sender.sendMessage(com.heihun.toolkits.legacy.LegacyState.prefixChat(new TextComponentString("用法: /antiboom reload")));
    }

    @Override public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                                     @Nullable BlockPos target) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "reload") : Collections.emptyList();
    }
}

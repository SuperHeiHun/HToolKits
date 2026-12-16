package com.heihun.toolkits.legacy;

import net.minecraft.client.Minecraft;

final class LegacyWhereClient {
    static final class WhereCommand extends LegacyWhereCommand implements net.minecraftforge.client.IClientCommand {
        @Override public boolean allowUsageWithoutPrefix(net.minecraft.command.ICommandSender sender, String message) { return false; }
        @Override public void execute(net.minecraft.server.MinecraftServer server, net.minecraft.command.ICommandSender sender, String[] args) {
            query();
        }
    }

    static final class CopyCommand extends net.minecraft.command.CommandBase implements net.minecraftforge.client.IClientCommand {
        @Override public String getName() { return "htkcopy"; }
        @Override public String getUsage(net.minecraft.command.ICommandSender sender) { return "/htkcopy <namespace:id>"; }
        @Override public int getRequiredPermissionLevel() { return 0; }
        @Override public boolean allowUsageWithoutPrefix(net.minecraft.command.ICommandSender sender, String message) { return false; }
        @Override public void execute(net.minecraft.server.MinecraftServer server, net.minecraft.command.ICommandSender sender, String[] args) {
            if (args.length == 1 && args[0].matches("[a-z0-9_.-]+:[a-z0-9/._-]+"))
                net.minecraft.client.gui.GuiScreen.setClipboardString(args[0]);
        }
    }
    static void query() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;
        LegacyWhereCommand.show(mc.player);
    }
}

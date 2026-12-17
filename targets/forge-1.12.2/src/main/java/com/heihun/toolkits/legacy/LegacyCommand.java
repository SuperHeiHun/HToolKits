package com.heihun.toolkits.legacy;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.client.IClientCommand;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public final class LegacyCommand extends CommandBase implements IClientCommand {
    private final String name;

    public LegacyCommand(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "gamma".equals(name) ? "message.gamma.usage" : "message.gamma.nightvision.status";
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if ("gamma".equals(name)) {
            executeGamma(sender, args);
        } else {
            executeNightVision(sender, args);
        }
    }

    private static void executeGamma(ICommandSender sender, String[] args) {
        if (args.length == 0) {
            send(sender, "message.gamma.status", enabled(LegacyState.isGammaEnabled()), LegacyState.getGammaValue());
            send(sender, "message.gamma.usage");
            return;
        }
        if (args.length != 1) {
            send(sender, "message.gamma.usage");
            return;
        }
        if ("status".equalsIgnoreCase(args[0])) {
            send(sender, "message.gamma.status", enabled(LegacyState.isGammaEnabled()), LegacyState.getGammaValue());
            return;
        }
        if ("on".equalsIgnoreCase(args[0])) {
            LegacyState.setGammaEnabled(true);
        } else if ("off".equalsIgnoreCase(args[0])) {
            LegacyState.setGammaEnabled(false);
        } else if ("toggle".equalsIgnoreCase(args[0])) {
            LegacyState.toggleGamma();
        } else if (args.length == 1) {
            try {
                double value = Double.parseDouble(args[0]);
                LegacyState.setGamma(value);
            } catch (IllegalArgumentException exception) {
                send(sender, "message.gamma.invalid_value");
                return;
            }
        } else {
            send(sender, "message.gamma.usage");
            return;
        }
        send(sender, "message.gamma.status", enabled(LegacyState.isGammaEnabled()), LegacyState.getGammaValue());
    }

    private static void executeNightVision(ICommandSender sender, String[] args) {
        if (args.length == 0) {
            LegacyState.toggleNightVision();
        } else if (args.length != 1) {
            send(sender, "message.gamma.usage");
            return;
        } else if ("toggle".equalsIgnoreCase(args[0])) {
            LegacyState.toggleNightVision();
        } else if ("on".equalsIgnoreCase(args[0])) {
            LegacyState.setNightVisionEnabled(true);
        } else if ("off".equalsIgnoreCase(args[0])) {
            LegacyState.setNightVisionEnabled(false);
        } else if ("status".equalsIgnoreCase(args[0])) {
            send(sender, "message.gamma.nightvision.status", enabled(LegacyState.isNightVisionEnabled()));
            return;
        } else {
            send(sender, "message.gamma.usage");
            return;
        }
        send(sender, "message.gamma.nightvision.status", enabled(LegacyState.isNightVisionEnabled()));
    }

    private static TextComponentTranslation enabled(boolean value) {
        return new TextComponentTranslation(value ? "message.gamma.enabled" : "message.gamma.disabled");
    }

    private static void send(ICommandSender sender, String key, Object... args) {
        sender.sendMessage(LegacyState.prefixChat(new TextComponentTranslation(key, args)));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if ("gamma".equals(name)) {
            return args.length == 1 ? getListOfStringsMatchingLastWord(args, "on", "off", "toggle", "status")
                    : Collections.<String>emptyList();
        }
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "on", "off", "toggle", "status")
                : Collections.<String>emptyList();
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true;
    }

    @Override
    public List<String> getAliases() {
        return Collections.emptyList();
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return false;
    }

    @Override
    public boolean allowUsageWithoutPrefix(ICommandSender sender, String message) {
        return false;
    }

    @Override
    public int compareTo(ICommand command) {
        return getName().compareTo(command.getName());
    }
}

package com.heihun.toolkits.client.tabtps;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.heihun.toolkits.client.ClientState;
import com.heihun.toolkits.text.ChatPrefix;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class TabTpsCommands {
    private TabTpsCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("tabtps");
        for (String display : new String[]{"tab", "bossbar", "actionbar"}) {
            root.then(Commands.literal(display)
                    .then(Commands.argument("value", StringArgumentType.word())
                            .suggests((context, builder) -> {
                                for (String value : new String[]{"on", "off"}) {
                                    if (value.startsWith(builder.getRemainingLowerCase())) builder.suggest(value);
                                }
                                return builder.buildFuture();
                            })
                            .executes(context -> run(context, "tabtps", new String[]{display,
                                    StringArgumentType.getString(context, "value")}))));
        }
        dispatcher.register(root);
    }

    private static int run(CommandContext<CommandSourceStack> context, String name, String[] args) {
        TabTpsClient.command(name, args, component -> context.getSource().sendSuccess(
                () -> ChatPrefix.decorate(component, ClientState.isChatPrefixEnabled()), false));
        return 1;
    }
}

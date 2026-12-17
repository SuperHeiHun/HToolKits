package com.heihun.toolkits.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import com.heihun.toolkits.text.ChatPrefix;

public final class ClientCommands {
    private static final SimpleCommandExceptionType INVALID_GAMMA = new SimpleCommandExceptionType(
            Component.translatable("message.gamma.invalid_value"));

    private ClientCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("gamma")
                .executes(context -> {
                    reply(context, ClientMessages.gammaStatus());
                    reply(context, Component.translatable("message.gamma.usage"));
                    return 1;
                })
                .then(Commands.argument("value", DoubleArgumentType.doubleArg(GammaValues.MIN_GAMMA, GammaValues.MAX_GAMMA))
                        .executes(context -> {
                            double value = DoubleArgumentType.getDouble(context, "value");
                            if (!GammaValues.isValid(value)) {
                                throw INVALID_GAMMA.create();
                            }
                            ClientState.setGamma(value);
                            return reply(context, ClientMessages.gammaStatus());
                        }))
                .then(Commands.literal("on").executes(context -> {
                    ClientState.setGammaEnabled(true);
                    return reply(context, ClientMessages.gammaStatus());
                }))
                .then(Commands.literal("off").executes(context -> {
                    ClientState.setGammaEnabled(false);
                    return reply(context, ClientMessages.gammaStatus());
                }))
                .then(Commands.literal("toggle").executes(context -> {
                    ClientState.toggleGamma();
                    return reply(context, ClientMessages.gammaStatus());
                }))
                .then(Commands.literal("enhanced")
                        .executes(context -> {
                            ClientState.toggleEnhancedGamma();
                            return reply(context, ClientMessages.gammaStatus());
                        })
                        .then(Commands.literal("on").executes(context -> {
                            ClientState.setEnhancedGammaEnabled(true);
                            return reply(context, ClientMessages.gammaStatus());
                        }))
                        .then(Commands.literal("off").executes(context -> {
                            ClientState.setEnhancedGammaEnabled(false);
                            return reply(context, ClientMessages.gammaStatus());
                        }))
                        .then(Commands.literal("toggle").executes(context -> {
                            ClientState.toggleEnhancedGamma();
                            return reply(context, ClientMessages.gammaStatus());
                        })))
                .then(Commands.literal("lock")
                        .executes(context -> {
                            ClientState.toggleGammaLock();
                            return reply(context, ClientMessages.gammaStatus());
                        })
                        .then(Commands.literal("on").executes(context -> {
                            ClientState.setGammaLockEnabled(true);
                            return reply(context, ClientMessages.gammaStatus());
                        }))
                        .then(Commands.literal("off").executes(context -> {
                            ClientState.setGammaLockEnabled(false);
                            return reply(context, ClientMessages.gammaStatus());
                        }))
                        .then(Commands.literal("toggle").executes(context -> {
                            ClientState.toggleGammaLock();
                            return reply(context, ClientMessages.gammaStatus());
                        })))
                .then(Commands.literal("status").executes(context -> reply(context, ClientMessages.gammaStatus()))));

        dispatcher.register(Commands.literal("nightvision")
                .executes(ClientCommands::toggleNightVision)
                .then(Commands.literal("on").executes(context -> {
                    ClientState.setNightVisionEnabled(true);
                    return reply(context, ClientMessages.nightVisionStatus());
                }))
                .then(Commands.literal("off").executes(context -> {
                    ClientState.setNightVisionEnabled(false);
                    return reply(context, ClientMessages.nightVisionStatus());
                }))
                .then(Commands.literal("toggle").executes(ClientCommands::toggleNightVision))
                .then(Commands.literal("status").executes(context -> reply(context, ClientMessages.nightVisionStatus()))));
    }

    private static int toggleNightVision(CommandContext<CommandSourceStack> context) {
        ClientState.toggleNightVision();
        return reply(context, ClientMessages.nightVisionStatus());
    }

    private static int reply(CommandContext<CommandSourceStack> context, Component message) {
        context.getSource().sendSuccess(() -> ChatPrefix.decorate(message, ClientState.isChatPrefixEnabled()), false);
        return 1;
    }
}

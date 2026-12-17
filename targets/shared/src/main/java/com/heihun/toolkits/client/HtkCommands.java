package com.heihun.toolkits.client;

import com.heihun.toolkits.client.freelook.FreeLookClient;
import com.heihun.toolkits.client.tabtps.TabTpsClient;
import com.heihun.toolkits.client.particles.EffectParticlesClient;
import com.heihun.toolkits.client.particles.EffectRegistry;
import com.heihun.toolkits.particles.EffectParticleSettings;
import com.heihun.toolkits.config.HtkSettingsCommand;
import com.heihun.toolkits.freelook.FreeLookSettings;
import com.heihun.toolkits.tabtps.TpsSettings;
import com.heihun.toolkits.text.ChatPrefix;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** Modern client command adapter for the loader-independent /htk settings parser. */
public final class HtkCommands {
    private static final SuggestionProvider<CommandSourceStack> VALUES = (context, builder) -> {
        for (String value : new String[]{"on", "off"}) {
            if (value.startsWith(builder.getRemainingLowerCase())) builder.suggest(value);
        }
        return builder.buildFuture();
    };

    private HtkCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("htk");
        root.then(Commands.literal("where").executes(context -> WhereClient.query()));
        dispatcher.register(Commands.literal("htkwhere").executes(context -> WhereClient.query()));
        dispatcher.register(Commands.literal("hw").executes(context -> WhereClient.query()));
        addCategory(root, "gamma", "enabled", "value", "enhanced", "lock");
        addCategory(root, "nightvision", "enabled");
        addCategory(root, "nofog", "enabled");
        addCategory(root, "weather", "hide");
        addCategory(root, "reconnect", "enabled", "attempts", "delay");
        addCategory(root, "hud", "fps", "coords", "kills", "souls");
        addCategory(root, "outline", "enabled", "color", "rgb");
        addCategory(root, "map", "safemode", "sound");
        addCategory(root, "freelook", "enabled", "distance", "sensitivity", "collision");
        addCategory(root, "filter", "actionbar", "title", "subtitle", "chat");
        addCategory(root, "chat", "prefix");
        addCategory(root, "gui", "portal");
        addCategory(root, "tabtps", "tab", "bossbar", "actionbar", "source");
        root.then(Commands.literal("particles")
                .then(Commands.literal("list").executes(context -> {
                    context.getSource().sendSuccess(() -> ChatPrefix.decorate(
                            Component.literal(String.join(", ", EffectRegistry.ids())), ClientState.isChatPrefixEnabled()), false);
                    return 1;
                }))
                .then(Commands.literal("all").then(Commands.argument("value", StringArgumentType.word())
                        .suggests(VALUES).executes(context -> execute(context, "particles", "all"))))
                .then(Commands.literal("enabled").then(Commands.argument("value", StringArgumentType.word())
                        .suggests(VALUES).executes(context -> execute(context, "particles", "enabled"))))
                .then(Commands.argument("effect", ResourceLocationArgument.id())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(EffectRegistry.ids(), builder))
                        .then(Commands.argument("value", StringArgumentType.word()).suggests(VALUES)
                                .executes(context -> execute(context, "particles", ResourceLocationArgument.getId(context, "effect").toString())))));
        dispatcher.register(root);
    }

    private static void addCategory(LiteralArgumentBuilder<CommandSourceStack> root, String category, String... keys) {
        LiteralArgumentBuilder<CommandSourceStack> categoryNode = Commands.literal(category);
        for (String key : keys) {
            com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> value =
                    Commands.argument("value", "filter".equals(category) || ("outline".equals(category) && "color".equals(key)) || "sound".equals(key)
                            ? StringArgumentType.greedyString() : StringArgumentType.word());
            if (HtkSettingsCommand.usesBooleanValue(category, key)) value.suggests(VALUES);
            if ("hud".equals(category)) value.suggests((context, builder) -> SharedSuggestionProvider.suggest(
                    new String[]{"off", "top_left", "top_right", "bottom_left", "bottom_right"}, builder));
            if ("sound".equals(key)) value.suggests((context, builder) -> SharedSuggestionProvider.suggest(XaeroMapClient.soundIds(), builder));
            categoryNode.then(Commands.literal(key).then(value.executes(context -> execute(context, category, key))));
        }
        root.then(categoryNode);
    }

    private static int execute(CommandContext<CommandSourceStack> context, String category, String key) {
        String value = StringArgumentType.getString(context, "value");
        HtkSettingsCommand.Result result = HtkSettingsCommand.apply(category, key, value, new Backend());
        context.getSource().sendSuccess(() -> ChatPrefix.decorate(Component.literal(result.message), ClientState.isChatPrefixEnabled()), false);
        return result.success ? 1 : 0;
    }

    private static final class Backend implements HtkSettingsCommand.Backend {
        @Override public void setHud(String key, com.heihun.toolkits.config.core.HudPosition position) {
            ClientState.setHud(key, position);
        }
        @Override public void setFilter(com.heihun.toolkits.config.core.TextFilters.Channel channel, String text) {
            var draft = ClientState.getFilters().draft();
            draft.put(channel, text);
            ClientState.saveFilters(draft);
        }
        @Override public boolean setMapSound(String id) {
            if (!XaeroMapClient.hasSound(id)) return false;
            ClientState.applyMapSettings(ClientState.isMapSafeMode(), id);
            return true;
        }
        @Override public void setOutlineColor(int argb) { ClientState.setOutline(true, argb); }
        @Override public void setBoolean(String category, String key, boolean value) {
            if ("tabtps".equals(category)) {
                if ("source".equals(key)) TabTpsClient.settings().setSourceEnabled(value);
                else TabTpsClient.settings().setEnabled(display(key), value);
                TabTpsClient.settingsChanged();
            } else if ("gamma".equals(category)) {
                if ("enabled".equals(key)) ClientState.setGammaEnabled(value);
                else if ("enhanced".equals(key)) ClientState.setEnhancedGammaEnabled(value);
                else if ("lock".equals(key)) ClientState.setGammaLockEnabled(value);
                else throw new IllegalArgumentException("Unknown gamma setting");
            } else if ("outline".equals(category)) {
                if ("rgb".equals(key)) ClientState.setOutlineRgb(value);
                else ClientState.setOutlineEnabled(value);
            } else if ("reconnect".equals(category)) {
                ClientState.setReconnect(key, value ? 1 : 0);
            } else if ("weather".equals(category)) {
                ClientState.setHideWeather(value);
            } else if ("nofog".equals(category)) {
                ClientState.setNoFogEnabled(value);
            } else if ("nightvision".equals(category) && "enabled".equals(key)) {
                ClientState.setNightVisionEnabled(value);
            } else if ("map".equals(category) && "safemode".equals(key)) {
                ClientState.setMapSafeMode(value);
            } else if ("chat".equals(category) && "prefix".equals(key)) {
                ClientState.setChatPrefixEnabled(value);
            } else if ("gui".equals(category) && "portal".equals(key)) {
                ClientState.setPortalInventoryEnabled(value);
            } else if ("freelook".equals(category)) {
                FreeLookSettings.Draft draft = new FreeLookSettings.Draft(FreeLookClient.settings().values());
                if ("collision".equals(key)) draft.collision = value;
                else draft.enabled = value;
                FreeLookClient.configure(draft.validated());
            } else if ("particles".equals(category) && ("enabled".equals(key) || "all".equals(key))) {
                EffectParticleSettings.Draft draft = new EffectParticleSettings.Draft(EffectParticlesClient.settings().values());
                if ("all".equals(key)) draft.setAllHidden(EffectRegistry.ids(), value);
                else draft.enabled = value;
                EffectParticlesClient.configure(draft.validated());
            } else throw new IllegalArgumentException("Unknown setting");
        }

        @Override public void setNumber(String category, String key, double value) {
            if ("reconnect".equals(category)) { ClientState.setReconnect(key, (int) value); return; }
            if ("gamma".equals(category) && "value".equals(key)) {
                ClientState.setGamma(value);
            } else if ("freelook".equals(category)) {
                FreeLookSettings.Values current = FreeLookClient.settings().values();
                if ("distance".equals(key)) FreeLookClient.configure(new FreeLookSettings.Values(current.enabled, value, current.sensitivity, current.collision));
                else if ("sensitivity".equals(key)) FreeLookClient.configure(new FreeLookSettings.Values(current.enabled, current.distance, value, current.collision));
                else throw new IllegalArgumentException("Unknown FreeLook setting");
            } else throw new IllegalArgumentException("Unknown numeric setting");
        }

        private static TpsSettings.Display display(String key) {
            return TpsSettings.Display.valueOf(key.toUpperCase(Locale.ROOT));
        }

        @Override public boolean isEffectRegistered(String id) { return EffectRegistry.contains(id); }
        @Override public void setEffectHidden(String id, boolean hidden) {
            EffectParticleSettings.Draft draft = new EffectParticleSettings.Draft(EffectParticlesClient.settings().values());
            draft.setHidden(id, hidden);
            EffectParticlesClient.configure(draft.validated());
        }
    }
}

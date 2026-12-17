package com.heihun.toolkits.legacy;

import com.heihun.toolkits.config.HtkSettingsCommand;
import com.heihun.toolkits.config.core.MapSound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import com.heihun.toolkits.freelook.FreeLookSettings;
import com.heihun.toolkits.particles.EffectParticleSettings;
import com.heihun.toolkits.legacy.particles.LegacyEffectParticles;
import com.heihun.toolkits.legacy.freelook.LegacyFreeLook;
import com.heihun.toolkits.legacy.tabtps.LegacyTabTpsClient;
import com.heihun.toolkits.tabtps.TpsSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.IClientCommand;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class HtkLegacyCommand extends CommandBase implements IClientCommand {
    @Override public String getName() { return "htk"; }
    @Override public String getUsage(ICommandSender sender) { return HtkSettingsCommand.usage(); }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) { return true; }
    @Override public boolean allowUsageWithoutPrefix(ICommandSender sender, String message) { return false; }

    @Override public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length == 1 && "where".equalsIgnoreCase(args[0])) { LegacyWhereClient.query(); return; }
        if (args.length == 2 && "particles".equalsIgnoreCase(args[0]) && "list".equalsIgnoreCase(args[1])) {
            reply(sender, String.join(", ", LegacyEffectParticles.ids()));
            return;
        }
        if (args.length < 3 || (args.length > 3 && !"filter".equalsIgnoreCase(args[0]))) { reply(sender, HtkSettingsCommand.usage()); return; }
        HtkSettingsCommand.Result result = HtkSettingsCommand.apply(args[0], args[1], buildString(args, 2), new Backend());
        reply(sender, result.message);
    }

    @Override public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                                     @Nullable BlockPos target) {
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "where", "gamma", "nightvision", "nofog", "map", "freelook", "tabtps", "particles", "outline", "filter", "weather", "hud", "reconnect", "chat", "gui");
        if (args.length == 2) {
            String category = args[0].toLowerCase(Locale.ROOT);
            if ("gamma".equals(category)) return getListOfStringsMatchingLastWord(args, "enabled", "value");
            if ("reconnect".equals(category)) return getListOfStringsMatchingLastWord(args, "enabled", "attempts", "delay");
            if ("weather".equals(category)) return getListOfStringsMatchingLastWord(args, "hide");
            if ("hud".equals(category)) return getListOfStringsMatchingLastWord(args, "fps", "coords", "kills", "souls");
            if ("nightvision".equals(category) || "nofog".equals(category)) return getListOfStringsMatchingLastWord(args, "enabled");
            if ("outline".equals(category)) return getListOfStringsMatchingLastWord(args, "enabled", "color", "rgb");
            if ("map".equals(category)) return getListOfStringsMatchingLastWord(args, "safemode", "sound");
            if ("freelook".equals(category)) return getListOfStringsMatchingLastWord(args, "enabled", "distance", "sensitivity", "collision");
            if ("filter".equals(category)) return getListOfStringsMatchingLastWord(args, "actionbar", "title", "subtitle", "chat");
            if ("chat".equals(category)) return getListOfStringsMatchingLastWord(args, "prefix");
            if ("gui".equals(category)) return getListOfStringsMatchingLastWord(args, "portal");
            if ("tabtps".equals(category)) return getListOfStringsMatchingLastWord(args, "tab", "bossbar", "actionbar", "source");
            if ("particles".equals(category)) {
                List<String> entries = new java.util.ArrayList<>(LegacyEffectParticles.ids());
                entries.add("enabled"); entries.add("list"); entries.add("all");
                return getListOfStringsMatchingLastWord(args, entries.toArray(new String[0]));
            }
        }
        if (args.length == 3 && "map".equalsIgnoreCase(args[0]) && "sound".equalsIgnoreCase(args[1])) {
            List<String> sounds = new java.util.ArrayList<>();
            sounds.add(MapSound.DEFAULT);
            sounds.add(MapSound.OFF);
            for (ResourceLocation id : SoundEvent.REGISTRY.getKeys()) sounds.add(id.toString());
            return getListOfStringsMatchingLastWord(args, sounds);
        }
        if (args.length == 3 && "hud".equalsIgnoreCase(args[0]))
            return getListOfStringsMatchingLastWord(args, "off", "top_left", "top_right", "bottom_left", "bottom_right");
        if (args.length == 3 && HtkSettingsCommand.usesBooleanValue(args[0], args[1]))
            return getListOfStringsMatchingLastWord(args, "on", "off");
        return Collections.emptyList();
    }

    @Override public int compareTo(ICommand command) { return getName().compareTo(command.getName()); }

    private static void reply(ICommandSender sender, String message) { sender.sendMessage(LegacyState.prefixChat(new TextComponentString(message))); }

    private static final class Backend implements HtkSettingsCommand.Backend {
        @Override public void setHud(String key, com.heihun.toolkits.config.core.HudPosition position) {
            LegacyState.setHud(key, position);
        }
        @Override public void setFilter(com.heihun.toolkits.config.core.TextFilters.Channel channel, String text) {
            LegacyState.setFilter(channel, text);
        }
        @Override public boolean setMapSound(String id) {
            if (!MapSound.special(id) && !SoundEvent.REGISTRY.containsKey(new ResourceLocation(id))) return false;
            LegacyState.setMapSound(id);
            return true;
        }
        @Override public void setOutlineColor(int argb) { LegacyState.setOutline(true, argb, false); }
        @Override public void setBoolean(String category, String key, boolean value) {
            if ("tabtps".equals(category)) {
                if ("source".equals(key)) LegacyTabTpsClient.settings().setSourceEnabled(value);
                else LegacyTabTpsClient.settings().setEnabled(display(key), value);
            } else if ("gamma".equals(category)) {
                if ("enabled".equals(key)) LegacyState.setGammaEnabled(value);
                else throw new IllegalArgumentException("Only gamma.enabled is available on Forge 1.12.2");
            } else if ("outline".equals(category)) {
                if ("rgb".equals(key)) LegacyState.setOutlineRgb(value);
                else LegacyState.setOutlineEnabled(value);
            } else if ("reconnect".equals(category)) {
                LegacyState.setReconnect(key, value ? 1 : 0);
            } else if ("weather".equals(category)) {
                LegacyState.setHideWeather(value);
            } else if ("nofog".equals(category)) {
                LegacyState.setNoFogEnabled(value);
            } else if ("nightvision".equals(category) && "enabled".equals(key)) {
                LegacyState.setNightVisionEnabled(value);
            } else if ("map".equals(category) && "safemode".equals(key)) {
                LegacyState.setMapSafeMode(value);
            } else if ("chat".equals(category) && "prefix".equals(key)) {
                LegacyState.setChatPrefixEnabled(value);
            } else if ("gui".equals(category) && "portal".equals(key)) {
                LegacyState.setPortalInventoryEnabled(value);
            } else if ("freelook".equals(category)) {
                FreeLookSettings.Draft draft = new FreeLookSettings.Draft(LegacyFreeLook.settings().values());
                if ("collision".equals(key)) draft.collision = value;
                else draft.enabled = value;
                configure(draft.validated());
            } else if ("particles".equals(category) && ("enabled".equals(key) || "all".equals(key))) {
                EffectParticleSettings.Draft draft = new EffectParticleSettings.Draft(LegacyEffectParticles.settings().values());
                if ("all".equals(key)) draft.setAllHidden(LegacyEffectParticles.ids(), value);
                else draft.enabled = value;
                LegacyEffectParticles.configure(draft.validated());
            } else throw new IllegalArgumentException("Unknown setting");
        }

        @Override public void setNumber(String category, String key, double value) {
            if ("reconnect".equals(category)) { LegacyState.setReconnect(key, (int) value); return; }
            if ("gamma".equals(category) && "value".equals(key)) {
                LegacyState.setGamma(value);
            } else if ("freelook".equals(category)) {
                FreeLookSettings.Values current = LegacyFreeLook.settings().values();
                if ("distance".equals(key)) configure(new FreeLookSettings.Values(current.enabled, value, current.sensitivity, current.collision));
                else if ("sensitivity".equals(key)) configure(new FreeLookSettings.Values(current.enabled, current.distance, value, current.collision));
                else throw new IllegalArgumentException("Unknown FreeLook setting");
            } else throw new IllegalArgumentException("Unknown numeric setting");
        }

        private static void configure(FreeLookSettings.Values values) {
            try { LegacyFreeLook.configure(values); }
            catch (IOException error) { throw new IllegalArgumentException("Could not save FreeLook settings", error); }
        }
        private static TpsSettings.Display display(String key) { return TpsSettings.Display.valueOf(key.toUpperCase(Locale.ROOT)); }
        @Override public boolean isEffectRegistered(String id) { return LegacyEffectParticles.contains(id); }
        @Override public void setEffectHidden(String id, boolean hidden) {
            EffectParticleSettings.Draft draft = new EffectParticleSettings.Draft(LegacyEffectParticles.settings().values());
            draft.setHidden(id, hidden);
            LegacyEffectParticles.configure(draft.validated());
        }
    }
}

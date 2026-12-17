package com.heihun.toolkits.client.config;

import com.heihun.toolkits.client.ClientState;
import com.heihun.toolkits.client.XaeroMapClient;
import com.heihun.toolkits.config.core.MapSound;
import com.heihun.toolkits.config.core.TextFilters.Channel;
import dev.isxander.yacl3.api.controller.DropdownStringControllerBuilder;
import com.heihun.toolkits.config.core.OutlineColor;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import java.awt.Color;
import com.heihun.toolkits.client.GammaValues;
import com.heihun.toolkits.client.tabtps.TabTpsClient;
import com.heihun.toolkits.client.freelook.FreeLookClient;
import com.heihun.toolkits.client.particles.EffectParticlesClient;
import com.heihun.toolkits.client.particles.EffectRegistry;
import com.heihun.toolkits.particles.EffectParticleSettings;
import com.heihun.toolkits.antiboom.AntiBoomDraft;
import com.heihun.toolkits.antiboom.AntiBoomStore;
import com.heihun.toolkits.antiboom.ProtectionMode;
import com.heihun.toolkits.freelook.FreeLookSettings;
import com.heihun.toolkits.tabtps.TpsSettings;
import com.heihun.toolkits.integration.IntegrationRuntime;
import com.heihun.toolkits.module.BuiltinModuleRuntime;
import com.heihun.toolkits.module.ModuleCatalog;
import com.heihun.toolkits.module.ModuleDescriptor;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.DoubleFieldControllerBuilder;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import com.heihun.toolkits.config.core.ReconnectSettings;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import com.heihun.toolkits.config.core.HudPosition;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The only class linked to YACL. Loaded lazily, only after the optional mod is detected. */
public final class YaclConfigScreen {
    private YaclConfigScreen() {}

    static Screen create(Screen parent, ConfigHomeScreen.Page page) {
        TpsSettings settings = TabTpsClient.settings();
        ClientConfigDraft draft = new ClientConfigDraft(new ClientConfigDraft.VisualSettings(ClientState.isGammaEnabled(),
                ClientState.getGammaValue(), ClientState.isEnhancedGammaEnabled(), ClientState.isGammaLockEnabled(),
                ClientState.isNightVisionEnabled(), ClientState.isMapSafeMode(), ClientState.isOutlineEnabled(),
                ClientState.getOutlineColor(), ClientState.isOutlineRgb(), ClientState.isNoFogEnabled()), settings);
        boolean[] chatPrefix = {ClientState.isChatPrefixEnabled()};
        boolean[] portalInventory = {ClientState.isPortalInventoryEnabled()};
        OptionGroup lighting = OptionGroup.createBuilder().name(text("lighting"))
                .option(toggle("gamma.enabled", false, () -> draft.gammaEnabled, value -> draft.gammaEnabled = value))
                .option(Option.<Double>createBuilder().name(text("gamma.value")).description(description("gamma.value"))
                        .binding(GammaValues.DEFAULT_GAMMA, () -> draft.gammaValue, value -> draft.gammaValue = value)
                        .controller(option -> DoubleFieldControllerBuilder.create(option).range(GammaValues.MIN_GAMMA, GammaValues.MAX_GAMMA)).build())
                .option(toggle("gamma.enhanced", false, () -> draft.enhancedGamma, value -> draft.enhancedGamma = value))
                .option(toggle("gamma.lock", false, () -> draft.gammaLock, value -> draft.gammaLock = value))
                .option(toggle("nightvision", false, () -> draft.nightVision, value -> draft.nightVision = value))
                .option(toggle("nofog", false, () -> draft.noFog, value -> draft.noFog = value)).build();
        OptionGroup outline = OptionGroup.createBuilder().name(text("modules.block.outline"))
                .option(toggle("outline.enabled", false, () -> draft.outlineEnabled, value -> draft.outlineEnabled = value))
                .option(toggle("outline.rgb", false, () -> draft.outlineRgb, value -> draft.outlineRgb = value))
                .option(Option.<Color>createBuilder().name(text("outline.color")).description(description("outline.color"))
                        .binding(new Color(OutlineColor.DEFAULT, true), () -> new Color(draft.outlineColor, true),
                                value -> draft.outlineColor = value.getRGB())
                        .controller(option -> ColorControllerBuilder.create(option).allowAlpha(true)).build()).build();
        ConfigCategory visuals = ConfigCategory.createBuilder().name(text("visuals")).group(lighting).group(outline).build();
        ConfigCategory.Builder tabTps = ConfigCategory.createBuilder().name(Component.literal("TabTPS"))
                .tooltip(text("tabtps.desc"))
                .option(toggle("source.enabled", true, () -> draft.enabled("source.enabled"), value -> draft.setEnabled("source.enabled", value)));
        for (TpsSettings.Display display : TpsSettings.Display.values()) {
            String name = display.name().toLowerCase(Locale.ROOT);
            tabTps.group(OptionGroup.createBuilder().name(text(name))
                    .option(toggle("display.enabled", false, () -> draft.enabled(name + ".enabled"), value -> draft.setEnabled(name + ".enabled", value)))
                    .option(string("display.modules", "tps,mspt,ping", () -> draft.text(name + ".modules"), value -> draft.setText(name + ".modules", value)))
                    .build());
        }
        OptionGroup.Builder appearance = OptionGroup.createBuilder().name(text("appearance"))
                .option(string("separator", " | ", () -> draft.text("separator"), value -> draft.setText("separator", value)))
                .option(Option.<ClientConfigDraft.BossFill>createBuilder().name(text("bossbar.fill")).description(description("bossbar.fill"))
                        .binding(ClientConfigDraft.BossFill.MSPT, draft::bossFill, draft::setBossFill)
                        .controller(option -> EnumControllerBuilder.create(option).enumClass(ClientConfigDraft.BossFill.class)
                                .valueFormatter(value -> text("fill." + value.name().toLowerCase(Locale.ROOT)))).build());
        for (String performance : new String[]{"good", "medium", "low"}) {
            String key = "color." + performance;
            ClientConfigDraft.TextColor defaultColor = "good".equals(performance) ? ClientConfigDraft.TextColor.GREEN
                    : "medium".equals(performance) ? ClientConfigDraft.TextColor.GOLD : ClientConfigDraft.TextColor.RED;
            appearance.option(Option.<ClientConfigDraft.TextColor>createBuilder().name(text(key)).description(description("color"))
                    .binding(defaultColor, () -> draft.color(key), value -> draft.setColor(key, value))
                    .controller(option -> EnumControllerBuilder.create(option).enumClass(ClientConfigDraft.TextColor.class)
                            .valueFormatter(value -> text("color." + value.name().toLowerCase(Locale.ROOT))
                                    .copy().withStyle(ChatFormatting.getByCode(value.code)))).build());
        }
        tabTps.group(appearance.build());
        ConfigCategory.Builder map = ConfigCategory.createBuilder().name(text("map"))
                .option(toggle("map.safemode", true, () -> draft.mapSafeMode, value -> draft.mapSafeMode = value));
        if (page == ConfigHomeScreen.Page.MAP) {
            var sounds = XaeroMapClient.soundIds();
            draft.mapSound = sounds.contains(ClientState.getMapSound()) ? ClientState.getMapSound() : MapSound.DEFAULT;
            map.option(Option.<String>createBuilder().name(text("map.sound")).description(description("map.sound"))
                    .binding(MapSound.DEFAULT, () -> draft.mapSound, value -> draft.mapSound = value)
                    .controller(option -> DropdownStringControllerBuilder.create(option).values(sounds)
                            .allowEmptyValue(false).allowAnyValue(false)).build());
        }
        FreeLookSettings.Draft freeLook = new FreeLookSettings.Draft(FreeLookClient.settings().values());
        ConfigCategory freeLookCategory = ConfigCategory.createBuilder().name(Component.literal("FreeLook"))
                .option(toggle("freelook.enabled", true, () -> freeLook.enabled, value -> freeLook.enabled = value))
                .option(toggle("freelook.collision", false, () -> freeLook.collision, value -> freeLook.collision = value))
                .option(Option.<Double>createBuilder().name(text("freelook.distance")).description(description("freelook.distance"))
                        .binding(4D, () -> freeLook.distance, value -> freeLook.distance = value)
                        .controller(option -> DoubleFieldControllerBuilder.create(option).range(FreeLookSettings.MIN_DISTANCE, FreeLookSettings.MAX_DISTANCE)).build())
                .option(Option.<Double>createBuilder().name(text("freelook.sensitivity")).description(description("freelook.sensitivity"))
                        .binding(1D, () -> freeLook.sensitivity, value -> freeLook.sensitivity = value)
                        .controller(option -> DoubleFieldControllerBuilder.create(option).range(FreeLookSettings.MIN_SENSITIVITY, FreeLookSettings.MAX_SENSITIVITY)).build()).build();
        AntiBoomDraft antiBoom = new AntiBoomDraft(AntiBoomStore.settings());
        ConfigCategory.Builder antiBoomCategory = ConfigCategory.createBuilder().name(Component.literal("AntiBoom"))
                .tooltip(text("antiboom.desc"))
                .option(toggle("antiboom.enabled", true, () -> antiBoom.bool("explosion-protection.enabled", true),
                        value -> antiBoom.setBool("explosion-protection.enabled", value)))
                .option(toggle("antiboom.protect-support-blocks", true, () -> antiBoom.bool("explosion-protection.protect-support-blocks", true),
                        value -> antiBoom.setBool("explosion-protection.protect-support-blocks", value)))
                .option(toggle("antiboom.wind-enabled", true, () -> antiBoom.bool("wind-charge-protection.enabled", true),
                        value -> antiBoom.setBool("wind-charge-protection.enabled", value)));
        for (String source : new String[]{"creeper", "ghast-fireball", "ender-dragon", "sulfur-cube"}) {
            antiBoomCategory.option(Option.<ProtectionMode>createBuilder().name(text("antiboom.mode." + source))
                    .description(description("antiboom.mode"))
                    .binding(antiBoom.mode(source), () -> antiBoom.mode(source), value -> antiBoom.setMode(source, value))
                    .controller(option -> EnumControllerBuilder.create(option).enumClass(ProtectionMode.class)
                            .valueFormatter(value -> text("antiboom.mode." + value.name().toLowerCase(Locale.ROOT)))).build());
        }
        for (String category : new String[]{"explosion-protection", "wind-charge-protection"}) {
            String groupKey = category.equals("explosion-protection") ? "antiboom.entities" : "antiboom.wind-entities";
            OptionGroup.Builder group = OptionGroup.createBuilder().name(text(groupKey));
            for (String entity : new String[]{"painting", "armor_stand", "item_frame", "glow_item_frame", "boat", "chest_boat", "leash_knot"}) {
                group.option(toggle("antiboom.entity." + entity, antiBoom.entity(category, entity),
                        () -> antiBoom.entity(category, entity), value -> antiBoom.setEntity(category, entity, value)));
            }
            antiBoomCategory.group(group.build());
        }
        EffectParticleSettings.Draft particles = new EffectParticleSettings.Draft(EffectParticlesClient.settings().values());
        var master = toggle("particles.enabled", true, () -> particles.enabled, value -> particles.enabled = value);
        ConfigCategory.Builder particleCategory = ConfigCategory.createBuilder().name(text("particles"))
                .tooltip(text("particles.desc")).option(master);
        if (page == ConfigHomeScreen.Page.PARTICLES) {
            draft.hideWeather = ClientState.isWeatherHidden();
            particleCategory.option(toggle("weather.hide", false, () -> draft.hideWeather, value -> draft.hideWeather = value));
            var allEffects = new java.util.ArrayList<Option<Boolean>>();
            particleCategory.option(particleButton("particles.all.on", master, allEffects, true))
                    .option(particleButton("particles.all.off", master, allEffects, false));
            for (var entry : ClientConfigDraft.groupEffects(EffectRegistry.ids()).entrySet()) {
                var modEffects = new java.util.ArrayList<Option<Boolean>>();
                String name = EffectRegistry.modName(entry.getKey());
                OptionGroup.Builder group = OptionGroup.createBuilder().collapsed(true)
                        .name(Component.literal(name + " (" + entry.getValue().size() + ")"))
                        .option(particleButton("particles.group.on", master, modEffects, true))
                        .option(particleButton("particles.group.off", master, modEffects, false));
                for (String id : entry.getValue()) {
                    var effect = Option.<Boolean>createBuilder()
                            .name(EffectRegistry.name(id).copy().append(" (" + id + ")"))
                            .description(OptionDescription.of(Component.translatable("config.htoolkits.particles.effect.desc", id)))
                            .binding(false, () -> particles.hidden(id), value -> particles.setHidden(id, value))
                            .controller(option -> BooleanControllerBuilder.create(option).onOffFormatter()).build();
                    modEffects.add(effect);
                    group.option(effect);
                }
                allEffects.addAll(modEffects);
                particleCategory.group(group.build());
            }
        }
        ConfigCategory.Builder modules = ConfigCategory.createBuilder().name(text("modules"))
                .tooltip(text("modules.desc"));
        for (ModuleDescriptor descriptor : ModuleCatalog.builtIns()) {
            String key = descriptor.id().substring("htk:".length()).replace('_', '.');
            modules.option(statusOption("modules." + key, () -> BuiltinModuleRuntime.status(descriptor.id())));
        }
        ConfigCategory.Builder integrations = ConfigCategory.createBuilder().name(text("integration"))
                .tooltip(text("integration.desc"));
        for (String id : new String[]{"htk:yacl", "htk:xaero", "htk:iris", "htk:oculus"}) {
            String key = id.substring("htk:".length());
            integrations.option(statusOption("integration." + key, () -> IntegrationRuntime.status(id)));
        }
        ConfigCategory extensions = ConfigCategory.createBuilder().name(text("extensions"))
                .tooltip(text("extensions.desc"))
                .option(statusOption("extensions.spi", () -> "EXPERIMENTAL")).build();
        var editor = YetAnotherConfigLib.createBuilder().title(page.label());
        var filters = ClientState.getFilters().draft();
        switch (page) {
            case UTILITY -> {
                var settingsDraft = ClientState.getReconnect();
                draft.reconnectEnabled = settingsDraft.enabled;
                draft.reconnectAttempts = settingsDraft.attempts;
                draft.reconnectDelay = settingsDraft.delay;
                var reconnect = OptionGroup.createBuilder().name(text("reconnect"))
                        .option(toggle("reconnect.enabled", false, () -> draft.reconnectEnabled, value -> draft.reconnectEnabled = value))
                        .option(Option.<Integer>createBuilder().name(text("reconnect.attempts"))
                                .description(description("reconnect.attempts"))
                                .binding(ReconnectSettings.DEFAULT.attempts, () -> draft.reconnectAttempts, value -> draft.reconnectAttempts = value)
                                .controller(option -> IntegerFieldControllerBuilder.create(option).range(-1, ReconnectSettings.MAX_ATTEMPTS)).build())
                        .option(Option.<Integer>createBuilder().name(text("reconnect.delay"))
                                .description(description("reconnect.delay"))
                                .binding(ReconnectSettings.DEFAULT.delay, () -> draft.reconnectDelay, value -> draft.reconnectDelay = value)
                                 .controller(option -> IntegerFieldControllerBuilder.create(option).range(1, ReconnectSettings.MAX_DELAY)).build()).build();
                var gui = OptionGroup.createBuilder().name(text("gui"))
                        .option(toggle("gui.portal", false, () -> portalInventory[0], value -> portalInventory[0] = value)).build();
                var group = OptionGroup.createBuilder().name(text("filters"));
                for (Channel channel : Channel.values()) {
                    group.option(Option.<String>createBuilder().name(text("filters." + channel.key()))
                            .description(description("filters"))
                            .binding("", () -> filters.get(channel), value -> filters.put(channel, value))
                            .controller(StringControllerBuilder::create).build());
                }
                editor.category(ConfigCategory.createBuilder().name(page.label())
                        .group(reconnect).group(group.build()).group(gui).build());
            }
            case HUD -> {
                draft.fps = ClientState.getFpsPosition();
                draft.coords = ClientState.getCoordsPosition();
                draft.kills = ClientState.getKillsPosition();
                draft.souls = ClientState.getSoulsPosition();
                editor.category(ConfigCategory.createBuilder().name(page.label())
                        .option(position("hud.fps", () -> draft.fps, value -> draft.fps = value))
                        .option(position("hud.coords", () -> draft.coords, value -> draft.coords = value))
                        .option(position("hud.kills", () -> draft.kills, value -> draft.kills = value))
                        .option(position("hud.souls", () -> draft.souls, value -> draft.souls = value)).build());
            }
            case CHAT -> editor.category(ConfigCategory.createBuilder().name(page.label())
                    .group(OptionGroup.createBuilder().name(text("chat.bar"))
                            .option(toggle("chat.prefix", true, () -> chatPrefix[0], value -> chatPrefix[0] = value)).build()).build());
            case VISUALS -> editor.category(visuals);
            case TPS -> editor.category(tabTps.build());
            case MAP -> editor.category(map.build());
            case CAMERA -> editor.category(freeLookCategory);
            case PROTECTION -> editor.category(antiBoomCategory.build());
            case PARTICLES -> editor.category(particleCategory.build());
            case STATUS -> editor.category(modules.build()).category(integrations.build()).category(extensions);
        }
        return editor.save(() -> {
            switch (page) {
                case UTILITY -> {
                    ClientState.saveMisc(filters, ClientState.getFpsPosition(), ClientState.getCoordsPosition(),
                            ClientState.getKillsPosition(), ClientState.getSoulsPosition(), ClientState.isWeatherHidden(),
                            new ReconnectSettings(draft.reconnectEnabled, draft.reconnectAttempts, draft.reconnectDelay));
                    ClientState.setPortalInventoryEnabled(portalInventory[0]);
                }
                case HUD -> ClientState.saveMisc(ClientState.getFilters().draft(), draft.fps, draft.coords, draft.kills,
                        draft.souls, ClientState.isWeatherHidden(), ClientState.getReconnect());
                case CHAT -> ClientState.setChatPrefixEnabled(chatPrefix[0]);
                case MAP -> ClientState.applyMapSettings(draft.mapSafeMode, draft.mapSound);
                case VISUALS, TPS -> {
                    draft.apply(values -> ClientState.applySettings(values.gammaEnabled(), values.gammaValue(), values.enhancedGamma(),
                            values.gammaLock(), values.nightVision(), values.mapSafeMode(), values.outlineEnabled(),
                            values.outlineColor(), values.outlineRgb(), values.noFog()), settings);
                    if (page == ConfigHomeScreen.Page.TPS) TabTpsClient.settingsChanged();
                }
                case CAMERA -> FreeLookClient.configure(freeLook.validated());
                case PROTECTION -> antiBoom.apply();
                case PARTICLES -> {
                    EffectParticlesClient.configure(particles.validated());
                    ClientState.setHideWeather(draft.hideWeather);
                }
                case STATUS -> { }
            }
        }).build().generateScreen(parent);
    }

    private static ButtonOption particleButton(String key, Option<Boolean> master, java.util.List<Option<Boolean>> effects, boolean hide) {
        return ButtonOption.createBuilder().name(text(key)).text(text("particles.apply")).description(description(key))
                .action((screen, button) -> {
                    if (hide) master.requestSet(true);
                    effects.forEach(effect -> effect.requestSet(hide));
                }).build();
    }

    private static Option<HudPosition> position(String key, Supplier<HudPosition> getter, Consumer<HudPosition> setter) {
        return Option.<HudPosition>createBuilder().name(text(key)).description(description(key))
                .binding(HudPosition.OFF, getter, setter)
                .controller(option -> EnumControllerBuilder.create(option).enumClass(HudPosition.class)
                        .valueFormatter(value -> text("hud." + value.name().toLowerCase(Locale.ROOT)))).build();
    }

    private static Option<Boolean> toggle(String key, boolean defaultValue, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return Option.<Boolean>createBuilder().name(text(key)).description(description(key)).binding(defaultValue, getter, setter)
                .controller(option -> BooleanControllerBuilder.create(option).onOffFormatter()).build();
    }

    private static Option<String> string(String key, String defaultValue, Supplier<String> getter, Consumer<String> setter) {
        return Option.<String>createBuilder().name(text(key)).description(description(key)).binding(defaultValue, getter, setter)
                .controller(StringControllerBuilder::create).build();
    }

    /** Status rows are read-only; the no-op setter only satisfies YACL's binding contract. */
    private static Option<String> statusOption(String key, Supplier<String> getter) {
        return Option.<String>createBuilder().name(text(key)).description(description(key))
                .binding("", () -> statusText(getter.get()), ignored -> { })
                .available(false)
                .controller(StringControllerBuilder::create).build();
    }

    private static String statusText(String status) {
        if (status == null || status.isEmpty()) return "";
        String key = "config.htoolkits.status." + status.toLowerCase(Locale.ROOT).replace('_', '.');
        String translated = Component.translatable(key).getString();
        return translated.equals(key) ? status : translated;
    }

    private static Component text(String key) { return Component.translatable("config.htoolkits." + key); }
    private static OptionDescription description(String key) { return OptionDescription.of(text(key + ".desc")); }
}

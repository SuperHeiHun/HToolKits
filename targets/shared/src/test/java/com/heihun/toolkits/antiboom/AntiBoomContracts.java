package com.heihun.toolkits.antiboom;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/** Pure-Java AntiBoom contracts; no Minecraft, Bukkit, YACL or loader classes. */
public final class AntiBoomContracts {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.AntiBoomTest");

    private AntiBoomContracts() {}

    public static void defaultConfigParsesWithUpstreamItems() {
        Map<String, Object> parsed = AntiBoomYaml.parse(AntiBoomStore.DEFAULT_CONFIG);
        ExplosionSettings settings = new ExplosionSettings(parsed, LOGGER);
        check(settings.sourceMode("creeper", false) == ProtectionMode.FIREWORK);
        check(settings.sourceMode("fireball", true) == ProtectionMode.FIREWORK);
        check(settings.sourceMode("ender_dragon", false) == ProtectionMode.PROTECT);
        check(settings.sourceMode("sulfur_cube", false) == ProtectionMode.PROTECT);
        check(settings.sourceMode("zombie", false) == ProtectionMode.ALLOW);
        check(settings.sourceMode(null, true) == ProtectionMode.ALLOW);
        check(settings.protectSupportBlocks());
        check(settings.explosionProtected("painting") && settings.explosionProtected("armor_stand"));
        check(settings.explosionProtected("oak_boat") && settings.explosionProtected("bamboo_chest_raft"));
        check(settings.explosionProtected("leash_knot") && settings.explosionProtected("item_frame"));
        check(settings.windChargeProtected("boat") && settings.windChargeProtected("glow_item_frame"));
        check(!settings.hasRegions());
        check(settings.protectsHanging());
    }

    public static void modesFollowUpstreamAliasesAndFallbacks() {
        check(ProtectionMode.parse("protect", ProtectionMode.ALLOW, LOGGER, "p") == ProtectionMode.PROTECT);
        check(ProtectionMode.parse("true", ProtectionMode.ALLOW, LOGGER, "p") == ProtectionMode.PROTECT);
        check(ProtectionMode.parse("allow", ProtectionMode.PROTECT, LOGGER, "p") == ProtectionMode.ALLOW);
        check(ProtectionMode.parse("false", ProtectionMode.PROTECT, LOGGER, "p") == ProtectionMode.ALLOW);
        check(ProtectionMode.parse(" firework ", ProtectionMode.PROTECT, LOGGER, "p") == ProtectionMode.FIREWORK);
        check(ProtectionMode.parse("unknown", ProtectionMode.PROTECT, LOGGER, "p") == ProtectionMode.PROTECT);
        check(ProtectionMode.parse(null, ProtectionMode.ALLOW, LOGGER, "p") == ProtectionMode.ALLOW);
        Map<String, Object> missing = new LinkedHashMap<>();
        ExplosionSettings settings = new ExplosionSettings(missing, LOGGER);
        check(settings.sourceMode("creeper", false) == ProtectionMode.ALLOW);
        check(settings.sourceMode("ender_dragon", false) == ProtectionMode.PROTECT);
        check(settings.explosionProtected("painting")); // empty entities -> built-in default list
        check(settings.windChargeProtected("oak_chest_boat"));
    }

    public static void entityListsSupportAliasesAndDisabling() {
        Map<String, Object> config = yaml("explosion-protection:\n  enabled: true\n  entities:\n    painting: true\n    boat: false\n    chest_boat: true\n    unknown_entity: true\n");
        ExplosionSettings settings = new ExplosionSettings(config, LOGGER);
        check(settings.explosionProtected("painting"));
        check(settings.explosionProtected("item_frame") == false); // explicit list replaces defaults
        check(settings.explosionProtected("oak_boat") == false); // boat alias disabled
        check(settings.explosionProtected("bamboo_raft") == false);
        check(settings.explosionProtected("oak_chest_boat")); // chest alias enabled
        check(settings.explosionProtected("leash_knot") == false);
        check(settings.protectsHanging());

        Map<String, Object> disabled = yaml("explosion-protection:\n  enabled: false\nwind-charge-protection:\n  entities: {}\n");
        ExplosionSettings off = new ExplosionSettings(disabled, LOGGER);
        check(off.explosionProtected("painting") == false);
        // An empty-but-present entities section still resolves to the built-in default list,
        // exactly like Bukkit returning an empty ConfigurationSection upstream.
        check(off.windChargeProtected("painting"));
        check(off.windChargeProtected("bamboo_chest_raft"));
    }

    public static void regionsNormalizeBoundsAndSkipInvalidEntries() {
        Map<String, Object> config = yaml(""
                + "explosion-protection:\n"
                + "  xyz-regions:\n"
                + "    - world: World\n"
                + "      min: {x: 16, y: 80, z: 16}\n"
                + "      max: {x: -16, y: 60, z: -16}\n"
                + "      mode: firework\n"
                + "    - world: other\n"
                + "      min: {x: 1}\n"
                + "    - min: {x: 1, y: 1, z: 1}\n"
                + "      max: {x: 2, y: 2, z: 2}\n"
                + "    - world: numeric\n"
                + "      min: {x: '5', y: '5', z: '5'}\n"
                + "      max: {x: '6', y: '6', z: '6'}\n");
        ExplosionSettings settings = new ExplosionSettings(config, LOGGER);
        check(settings.hasRegions());
        check(settings.region("world", 0, 70, 0) == ProtectionMode.FIREWORK);
        check(settings.region("WORLD", -16, 60, -16) == ProtectionMode.FIREWORK);
        check(settings.region("world", 17, 70, 0) == null);
        check(settings.region("other", 1, 1, 1) == null); // invalid entry skipped
        check(settings.region("numeric", 5, 5, 5) == ProtectionMode.PROTECT); // default mode
    }

    public static void regionModeWinsOverSourceMode() {
        Map<String, Object> config = yaml(""
                + "explosions:\n"
                + "  creeper: allow\n"
                + "explosion-protection:\n"
                + "  xyz-regions:\n"
                + "    - world: overworld\n"
                + "      min: {x: 0, y: 0, z: 0}\n"
                + "      max: {x: 10, y: 10, z: 10}\n"
                + "      mode: protect\n");
        ExplosionSettings settings = new ExplosionSettings(config, LOGGER);
        check(settings.region("overworld", 5, 5, 5) == ProtectionMode.PROTECT);
        check(settings.sourceMode("creeper", false) == ProtectionMode.ALLOW);
        check(settings.region("overworld", 11, 5, 5) == null);
        check(settings.region(null, 5, 5, 5) == null);
    }

    public static void yamlParserHandlesNestingListsAndComments() {
        Map<String, Object> parsed = AntiBoomYaml.parse(""
                + "# header\n"
                + "root:\n"
                + "  enabled: true\n"
                + "  count: -12\n"
                + "  quoted: \"a: b # c\"\n"
                + "  nested:\n"
                + "    deep: value\n"
                + "  list:\n"
                + "    - world: a\n"
                + "      min:\n"
                + "        x: 1\n"
                + "      mode: protect\n"
                + "    - world: b\n"
                + "      min:\n"
                + "        x: 2\n"
                + "      max:\n"
                + "        x: 3\n"
                + "  empty: \n");
        check(Boolean.TRUE.equals(get(parsed, "root.enabled")));
        check(Integer.valueOf(-12).equals(get(parsed, "root.count")));
        check("a: b # c".equals(get(parsed, "root.quoted")));
        check("value".equals(get(parsed, "root.nested.deep")));
        List<?> list = (List<?>) get(parsed, "root.list");
        check(list != null && list.size() == 2);
        check("protect".equals(get(parsed, "root.list[0].mode")));
        check(Integer.valueOf(2).equals(get(parsed, "root.list[1].min.x")));
        check(Integer.valueOf(3).equals(get(parsed, "root.list[1].max.x")));
        check(get(parsed, "root.empty") instanceof Map);
    }

    public static void boatAliasesMatchVanillaAndChestVariants() {
        for (String name : new String[]{"boat", "oak_boat", "spruce_boat", "mangrove_boat", "bamboo_raft"})
            check(AntiBoomSettingsHelper.isBoat(name, false), name);
        for (String name : new String[]{"chest_boat", "oak_chest_boat", "dark_oak_chest_boat", "bamboo_chest_raft"})
            check(AntiBoomSettingsHelper.isBoat(name, true), name);
        check(!AntiBoomSettingsHelper.isBoat("oak_chest_boat", false));
        check(!AntiBoomSettingsHelper.isBoat("oak_boat", true));
        check(!AntiBoomSettingsHelper.isBoat("chest_minecart", true));
        check(!AntiBoomSettingsHelper.isBoat("minecart", false));
    }

    public static void yamlWriteRoundTripsConfiguration() {
        Map<String, Object> parsed = AntiBoomYaml.parse(AntiBoomStore.DEFAULT_CONFIG);
        Map<String, Object> reparsed = AntiBoomYaml.parse(AntiBoomYaml.write(parsed));
        check(deepEquals(parsed, reparsed), "default config round-trip");
        Map<String, Object> withRegions = AntiBoomYaml.parse(""
                + "explosion-protection:\n"
                + "  xyz-regions:\n"
                + "    - world: overworld\n"
                + "      min:\n"
                + "        x: -16\n"
                + "        y: 60\n"
                + "        z: -16\n"
                + "      max:\n"
                + "        x: 16\n"
                + "        y: 80\n"
                + "        z: 16\n"
                + "      mode: firework\n"
                + "    - world: {}\n");
        Map<String, Object> regionsReparsed = AntiBoomYaml.parse(AntiBoomYaml.write(withRegions));
        check(deepEquals(withRegions, regionsReparsed), "region round-trip");
    }

    public static void draftAppliesEditsPreservingUnknownsAndRegions() {
        Map<String, Object> config = AntiBoomYaml.parse(""
                + "explosion-protection:\n"
                + "  entities:\n"
                + "    painting: true\n"
                + "  xyz-regions:\n"
                + "    - world: overworld\n"
                + "      min: {x: 0, y: 0, z: 0}\n"
                + "      max: {x: 10, y: 10, z: 10}\n"
                + "      mode: protect\n"
                + "custom.setting: keep\n");
        AntiBoomDraft draft = new AntiBoomDraft(new ExplosionSettings(config, LOGGER));
        draft.setMode("creeper", ProtectionMode.PROTECT);
        draft.setMode("ghast-fireball", ProtectionMode.ALLOW);
        draft.setBool("explosion-protection.enabled", false);
        draft.setEntity("explosion-protection", "painting", false);
        draft.setEntity("wind-charge-protection", "boat", false);
        ExplosionSettings applied = new ExplosionSettings(draft.snapshot(), LOGGER);
        check(applied.sourceMode("creeper", false) == ProtectionMode.PROTECT);
        check(applied.sourceMode("fireball", true) == ProtectionMode.ALLOW);
        check(!applied.explosionProtected("painting")); // explicit section + false
        check(applied.explosionProtected("item_frame") == false); // absent key in explicit section
        check(!applied.windChargeProtected("oak_boat"));
        check(applied.windChargeProtected("leash_knot") == false);
        check(applied.region("overworld", 5, 5, 5) == ProtectionMode.PROTECT); // regions preserved
        check("keep".equals(draft.snapshot().get("custom.setting"))); // unknown keys preserved
        // Absent entities section still reads as the built-in defaults.
        AntiBoomDraft defaults = new AntiBoomDraft(new ExplosionSettings(new LinkedHashMap<String, Object>(), LOGGER));
        check(defaults.entity("explosion-protection", "painting"));
        check(defaults.bool("explosion-protection.enabled", true));
    }

    public static void storeApplyWritesAndReloadsTheFile() throws Exception {
        java.nio.file.Path directory = java.nio.file.Files.createTempDirectory("antiboom-contract");
        java.nio.file.Path file = directory.resolve("antiboom.yml");
        AntiBoomStore.load(file);
        AntiBoomDraft draft = new AntiBoomDraft(AntiBoomStore.settings());
        draft.setMode("ender-dragon", ProtectionMode.ALLOW);
        draft.setBool("explosion-protection.protect-support-blocks", false);
        Map<String, Object> values = draft.snapshot();
        AntiBoomStore.apply(file, values);
        ExplosionSettings reloaded = AntiBoomStore.settings();
        check(reloaded.sourceMode("ender_dragon", false) == ProtectionMode.ALLOW);
        check(!reloaded.protectSupportBlocks());
        Map<String, Object> fromDisk = AntiBoomYaml.parse(new String(java.nio.file.Files.readAllBytes(file),
                java.nio.charset.StandardCharsets.UTF_8));
        check(deepEquals(values, fromDisk), "apply writes exactly the draft");
        AntiBoomStore.reload(file);
        check(AntiBoomStore.settings().sourceMode("ender_dragon", false) == ProtectionMode.ALLOW);
        java.nio.file.Files.walk(directory).sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
    }

    private static boolean deepEquals(Object left, Object right) {
        if (left instanceof Map && right instanceof Map) {
            Map<?, ?> a = (Map<?, ?>) left;
            Map<?, ?> b = (Map<?, ?>) right;
            if (!a.keySet().equals(b.keySet())) return false;
            for (Object key : a.keySet()) if (!deepEquals(a.get(key), b.get(key))) return false;
            return true;
        }
        if (left instanceof List && right instanceof List) {
            List<?> a = (List<?>) left;
            List<?> b = (List<?>) right;
            if (a.size() != b.size()) return false;
            for (int i = 0; i < a.size(); i++) if (!deepEquals(a.get(i), b.get(i))) return false;
            return true;
        }
        return java.util.Objects.equals(left, right);
    }

    /** Test-only accessor so contracts avoid reflective access. */
    public static final class AntiBoomSettingsHelper {
        private AntiBoomSettingsHelper() {}
        public static boolean isBoat(String name, boolean chest) { return ExplosionSettings.isBoatName(name, chest); }
    }

    private static Map<String, Object> yaml(String text) { return AntiBoomYaml.parse(text); }

    private static Object get(Map<?, ?> root, String path) {
        Object current = root;
        for (String part : path.replace("]", "").replace("[", ".").split("\\.")) {
            if (current instanceof Map) current = ((Map<?, ?>) current).get(part);
            else if (current instanceof List) {
                try { current = ((List<?>) current).get(Integer.parseInt(part)); }
                catch (NumberFormatException | IndexOutOfBoundsException error) { return null; }
            } else return null;
        }
        return current;
    }

    private static void check(boolean value, String detail) {
        if (!value) throw new AssertionError("AntiBoom contract failed: " + detail);
    }

    private static void check(boolean value) {
        if (!value) throw new AssertionError("AntiBoom contract failed");
    }
}

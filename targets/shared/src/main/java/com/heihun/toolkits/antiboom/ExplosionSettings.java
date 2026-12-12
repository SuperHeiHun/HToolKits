package com.heihun.toolkits.antiboom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Immutable AntiBoom configuration. Adapted from MinesunshineOne's AntiBoom 1.0.4
 * (https://github.com/Minecraft-InCraftTime-Server/antiboom). Contains no Bukkit,
 * Minecraft or loader types; loader adapters feed parsed maps in.
 */
public final class ExplosionSettings {
    private final Map<String, ProtectionMode> modes = new LinkedHashMap<>();
    private final EntityProtection explosionEntities;
    private final EntityProtection windEntities;
    private final List<RegionProtectionRule> regions;
    private final Map<String, List<RegionProtectionRule>> regionsByWorld;
    private final boolean protectSupportBlocks;
    private final Map<?, ?> source;

    public boolean protectSupportBlocks() { return protectSupportBlocks; }

    public ExplosionSettings(Map<?, ?> config, Logger logger) {
        logger = logger == null ? Logger.getLogger("HToolKits.AntiBoom") : logger;
        source = config;
        modes.put("creeper", mode(config, "creeper", ProtectionMode.ALLOW, logger));
        modes.put("ghast-fireball", mode(config, "ghast-fireball", ProtectionMode.ALLOW, logger));
        modes.put("ender-dragon", mode(config, "ender-dragon", ProtectionMode.PROTECT, logger));
        modes.put("sulfur-cube", mode(config, "sulfur-cube", ProtectionMode.PROTECT, logger));
        explosionEntities = entities(config, "explosion-protection", logger);
        windEntities = entities(config, "wind-charge-protection", logger);
        protectSupportBlocks = bool(get(config, "explosion-protection.protect-support-blocks"), true);
        regions = readRegions(config, logger);
        regionsByWorld = groupByWorld(regions);
    }

    /** Bukkit-parity fallbacks: creeper/ghast allow, dragon/sulfur-cube protect. */
    private static ProtectionMode mode(Map<?, ?> config, String name, ProtectionMode fallback, Logger logger) {
        return ProtectionMode.parse(get(config, "explosions." + name), fallback, logger, "explosions." + name);
    }

    /** Region mode wins over the source mode; null source is only protected inside regions. */
    public ProtectionMode sourceMode(String entityTypeName, boolean ghastFireball) {
        if (entityTypeName == null) return ProtectionMode.ALLOW;
        String name = normalize(entityTypeName);
        if (name.equals("ENDER_DRAGON")) return modes.get("ender-dragon");
        if (name.equals("CREEPER")) return modes.get("creeper");
        if (ghastFireball) return modes.get("ghast-fireball");
        if (name.equals("SULFUR_CUBE")) return modes.get("sulfur-cube");
        return ProtectionMode.ALLOW;
    }

    public ProtectionMode region(String worldName, int x, int y, int z) {
        if (worldName == null) return null;
        List<RegionProtectionRule> rules = regionsByWorld.get(worldName.trim().toLowerCase(Locale.ROOT));
        if (rules == null) return null;
        for (RegionProtectionRule rule : rules) if (rule.contains(x, y, z)) return rule.mode;
        return null;
    }

    public boolean hasRegions() { return !regions.isEmpty(); }
    public boolean explosionProtected(String entityTypeName) { return explosionEntities.covers(entityTypeName); }
    public boolean windChargeProtected(String entityTypeName) { return windEntities.covers(entityTypeName); }
    public boolean protectsHanging() {
        return explosionProtected("painting") || explosionProtected("item_frame") || explosionProtected("glow_item_frame");
    }

    public static String normalize(String name) {
        return name == null ? "" : name.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
    }

    /** Detached deep copy of the parsed configuration for editor drafts. */
    public Map<String, Object> editableCopy() {
        return deepCopy(source);
    }

    private static Map<String, Object> deepCopy(Map<?, ?> map) {
        Map<String, Object> copy = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            copy.put(String.valueOf(entry.getKey()), deepCopyValue(entry.getValue()));
        }
        return copy;
    }

    private static Object deepCopyValue(Object value) {
        if (value instanceof Map) return deepCopy((Map<?, ?>) value);
        if (value instanceof List) {
            List<Object> copy = new ArrayList<>();
            for (Object entry : (List<?>) value) copy.add(deepCopyValue(entry));
            return copy;
        }
        return value;
    }

    /** Boat/chest-boat aliases resolve dynamically, matching upstream's EntityType scan. */
    public static boolean isBoatName(String name, boolean chest) {
        String value = normalize(name);
        if (value.isEmpty()) return false;
        if (value.equals(chest ? "CHEST_BOAT" : "BOAT")) return true;
        return (value.endsWith("_BOAT") || value.endsWith("_RAFT")) && value.contains("CHEST") == chest;
    }

    public static final class EntityProtection {
        public static final EntityProtection NONE = new EntityProtection(Collections.<String>emptySet(), false, false);
        private final Set<String> names;
        private final boolean boat, chestBoat;

        EntityProtection(Set<String> names, boolean boat, boolean chestBoat) {
            this.names = Collections.unmodifiableSet(names);
            this.boat = boat;
            this.chestBoat = chestBoat;
        }

        public boolean covers(String entityTypeName) {
            String name = normalize(entityTypeName);
            return names.contains(name) || (boat && isBoatName(name, false)) || (chestBoat && isBoatName(name, true));
        }
    }

    private static EntityProtection entities(Map<?, ?> config, String path, Logger logger) {
        if (!bool(get(config, path + ".enabled"), true)) return EntityProtection.NONE;
        Map<String, Boolean> configured = new LinkedHashMap<>();
        Object raw = get(config, path + ".entities");
        if (raw instanceof Map) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) raw).entrySet()) {
                String key = normalize(String.valueOf(entry.getKey()));
                if (key.isEmpty()) continue;
                if (key.equals("BOAT")) configured.put("@boat", bool(entry.getValue(), false));
                else if (key.equals("CHEST_BOAT")) configured.put("@chestBoat", bool(entry.getValue(), false));
                else configured.put(key, bool(entry.getValue(), false));
            }
        }
        if (configured.isEmpty()) {
            Set<String> defaults = new LinkedHashSet<>();
            Collections.addAll(defaults, "PAINTING", "ARMOR_STAND", "ITEM_FRAME", "GLOW_ITEM_FRAME", "LEASH_KNOT");
            return new EntityProtection(defaults, true, true);
        }
        Set<String> names = new LinkedHashSet<>();
        for (Map.Entry<String, Boolean> entry : configured.entrySet()) {
            if (!entry.getValue()) continue;
            if (entry.getKey().equals("@boat")) continue; // alias handled by the flag below
            names.add(entry.getKey());
        }
        return new EntityProtection(names, bool(configured.get("@boat"), false), bool(configured.get("@chestBoat"), false));
    }

    private static List<RegionProtectionRule> readRegions(Map<?, ?> config, Logger logger) {
        Object raw = get(config, "explosion-protection.xyz-regions");
        if (!(raw instanceof List)) return Collections.emptyList();
        List<RegionProtectionRule> regions = new ArrayList<>();
        List<?> entries = (List<?>) raw;
        for (int index = 0; index < entries.size(); index++) {
            String path = "explosion-protection.xyz-regions[" + index + "]";
            Object entry = entries.get(index);
            if (!(entry instanceof Map)) {
                logger.warning("Skipped " + path + " because world/min/max is missing.");
                continue;
            }
            Map<?, ?> map = (Map<?, ?>) entry;
            Object world = map.get("world");
            Object min = map.get("min");
            Object max = map.get("max");
            if (!(world instanceof String) || String.valueOf(world).trim().isEmpty()
                    || !(min instanceof Map) || !(max instanceof Map)) {
                logger.warning("Skipped " + path + " because world/min/max is missing.");
                continue;
            }
            Integer minX = asInt(((Map<?, ?>) min).get("x"));
            Integer minY = asInt(((Map<?, ?>) min).get("y"));
            Integer minZ = asInt(((Map<?, ?>) min).get("z"));
            Integer maxX = asInt(((Map<?, ?>) max).get("x"));
            Integer maxY = asInt(((Map<?, ?>) max).get("y"));
            Integer maxZ = asInt(((Map<?, ?>) max).get("z"));
            if (minX == null || minY == null || minZ == null || maxX == null || maxY == null || maxZ == null) {
                logger.warning("Skipped " + path + " because some coordinates are missing or invalid.");
                continue;
            }
            ProtectionMode parsed = ProtectionMode.parse(map.get("mode"), ProtectionMode.PROTECT, logger, path + ".mode");
            regions.add(new RegionProtectionRule((String) world, minX, minY, minZ, maxX, maxY, maxZ, parsed));
        }
        return Collections.unmodifiableList(regions);
    }

    private static Map<String, List<RegionProtectionRule>> groupByWorld(List<RegionProtectionRule> regions) {
        Map<String, List<RegionProtectionRule>> grouped = new LinkedHashMap<>();
        for (RegionProtectionRule rule : regions) {
            List<RegionProtectionRule> rules = grouped.get(rule.world);
            if (rules == null) grouped.put(rule.world, rules = new ArrayList<>());
            rules.add(rule);
        }
        return Collections.unmodifiableMap(grouped);
    }

    private static Integer asInt(Object value) {
        if (value instanceof Number) return Integer.valueOf(((Number) value).intValue());
        if (value instanceof String) {
            try { return Integer.valueOf(((String) value).trim()); }
            catch (NumberFormatException ignored) { return null; }
        }
        return null;
    }

    private static Object get(Map<?, ?> root, String path) {
        Object current = root;
        for (String part : path.split("\\.")) {
            if (!(current instanceof Map)) return null;
            current = ((Map<?, ?>) current).get(part);
        }
        return current;
    }

    private static boolean bool(Object value, boolean fallback) {
        return value instanceof Boolean ? (Boolean) value : fallback;
    }
}

package com.heihun.toolkits.antiboom;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Loads and reloads config/antiboom.yml. The default file is written once with
 * the upstream AntiBoom config items (kept verbatim); broken files are logged
 * and never overwritten, matching the original plugin's behaviour.
 */
public final class AntiBoomStore {
    public static final String FILE_NAME = "antiboom.yml";
    private static final Logger LOGGER = Logger.getLogger("HToolKits.AntiBoom");
    private static volatile ExplosionSettings settings = new ExplosionSettings(new LinkedHashMap<String, Object>(), LOGGER);

    private AntiBoomStore() {}

    private static Path configFile;
    public static ExplosionSettings settings() { return settings; }

    /** Writes the default file when missing, then parses it; failures keep defaults. */
    public static synchronized void load(Path path) {
        Logger logger = LOGGER;
        configFile = path;
        try {
            if (!Files.isRegularFile(path)) {
                Files.createDirectories(path.toAbsolutePath().getParent());
                Path temporary = Files.createTempFile(path.toAbsolutePath().getParent(), "antiboom-", ".tmp");
                try {
                    Files.write(temporary, DEFAULT_CONFIG.getBytes(StandardCharsets.UTF_8));
                    try {
                        Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                    } catch (AtomicMoveNotSupportedException ignored) {
                        Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
                    }
                } finally {
                    Files.deleteIfExists(temporary);
                }
            }
            Map<String, Object> parsed = AntiBoomYaml.parse(new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
            settings = new ExplosionSettings(parsed, logger);
        } catch (IOException | RuntimeException error) {
            logger.log(Level.WARNING, "Could not read " + path + "; using AntiBoom defaults without overwriting the file", error);
            settings = new ExplosionSettings(new LinkedHashMap<String, Object>(), logger);
        }
    }

    /** Mirrors /antiboom reload: re-reads the file and swaps the snapshot atomically. */
    public static synchronized long reload(Path configFile) {
        long start = System.currentTimeMillis();
        load(configFile);
        return System.currentTimeMillis() - start;
    }

    /** Editor save: validates the draft, rewrites the YAML file, swaps the snapshot. */
    public static synchronized void apply(Map<String, Object> values) {
        if (configFile == null) throw new IllegalStateException("AntiBoom config path not initialised");
        apply(configFile, values);
    }

    public static synchronized void apply(Path file, Map<String, Object> values) {
        ExplosionSettings next = new ExplosionSettings(values, LOGGER); // validates with upstream fallbacks
        try {
            Path parent = file.toAbsolutePath().getParent();
            Files.createDirectories(parent);
            Path temporary = Files.createTempFile(parent, "antiboom-", ".tmp");
            try {
                Files.write(temporary, AntiBoomYaml.write(values).getBytes(StandardCharsets.UTF_8));
                try {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException ignored) {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException error) {
            throw new IllegalStateException("Could not save " + file, error);
        }
        settings = next;
    }

    static final String DEFAULT_CONFIG = ""
            + "# AntiBoom 默认配置\n"
            + "# 可选项：'protect'（阻止破坏方块）、'allow'（允许破坏方块）、'firework'（展示烟花效果并阻止破坏）\n"
            + "\n"
            + "explosions:\n"
            + "  creeper: firework\n"
            + "  ghast-fireball: firework\n"
            + "  ender-dragon: protect\n"
            + "  sulfur-cube: protect\n"
            + "\n"
            + "explosion-protection:\n"
            + "  enabled: true\n"
            + "  # 是否保护被列入保护清单的挂饰背后的支撑方块（true 表示同时阻止支撑方块被破坏）\n"
            + "  protect-support-blocks: true\n"
            + "  entities:\n"
            + "    painting: true\n"
            + "    armor_stand: true\n"
            + "    item_frame: true\n"
            + "    glow_item_frame: true\n"
            + "    # 船类支持 `oak_boat`、`bamboo_raft` 等别名\n"
            + "    boat: true\n"
            + "    # 箱船支持 `oak_chest_boat`、`bamboo_chest_raft` 等别名\n"
            + "    chest_boat: true\n"
            + "    leash_knot: true\n"
            + "  # 可选：按 XYZ 范围定义区域防爆，示例结构如下（去掉注释后生效）：\n"
            + "  # xyz-regions:\n"
            + "  #   - world: world\n"
            + "  #     min:\n"
            + "  #       x: -16\n"
            + "  #       y: 60\n"
            + "  #       z: -16\n"
            + "  #     max:\n"
            + "  #       x: 16\n"
            + "  #       y: 80\n"
            + "  #       z: 16\n"
            + "  #     mode: protect\n"
            + "  # 区域启用 protect/firework 时，区域内激活的 TNT、TNT 矿车、苦力怕与硫方怪会在爆炸前被移除，床导致的爆炸会被取消，不会影响方块。\n"
            + "\n"
            + "wind-charge-protection:\n"
            + "  enabled: true\n"
            + "  entities:\n"
            + "    painting: true\n"
            + "    armor_stand: true\n"
            + "    item_frame: true\n"
            + "    glow_item_frame: true\n"
            + "    boat: true\n"
            + "    chest_boat: true\n"
            + "    leash_knot: true\n";
}

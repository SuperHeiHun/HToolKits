package com.heihun.toolkits.client.freelook;

import com.heihun.toolkits.freelook.FreeLookKeyLatch;
import com.heihun.toolkits.freelook.FreeLookController;
import com.heihun.toolkits.freelook.FreeLookSettings;
import com.heihun.toolkits.module.BuiltinModuleRuntime;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Common Forge/NeoForge frontend. The player remains the camera entity and is never rotated by FreeLook. */
public final class FreeLookClient {
    private static final FreeLookController CAMERA = new FreeLookController();
    private static final FreeLookKeyLatch TOGGLE = new FreeLookKeyLatch(), CONFIG = new FreeLookKeyLatch();
    private static FreeLookSettings settings;
    private static boolean internalPerspective;
    private FreeLookClient() {}

    public static FreeLookSettings settings() {
        if (settings == null) {
            settings = new FreeLookSettings(Minecraft.getInstance().gameDirectory.toPath().resolve("config/htoolkits-freelook.properties"));
            try { settings.load(); }
            catch (IOException | IllegalArgumentException error) {
                Logger.getLogger("HToolKits.FreeLook").log(Level.WARNING, "Could not load FreeLook settings; preserving file, using defaults", error);
            }
        }
        return settings;
    }

    public static FreeLookController camera() { return CAMERA; }
    public static void configure(FreeLookSettings.Values values) {
        try { settings().apply(values); }
        catch (IOException error) { throw new UncheckedIOException("Could not save FreeLook settings", error); }
        active(); // Saving a disabled configuration immediately restores the old perspective.
    }

    public static boolean active() {
        if (!BuiltinModuleRuntime.isEnabled("htk:freelook")) {
            stop();
            return false;
        }
        if (!CAMERA.active()) return false;
        Minecraft mc = Minecraft.getInstance();
        boolean eligible = settings().values().enabled && mc.player != null && mc.level != null
                && mc.player.isAlive() && !mc.player.isRemoved() && !mc.player.isSleeping() && mc.getCameraEntity() == mc.player;
        if (!CAMERA.valid(mc.level, mc.player, eligible)) stop();
        return CAMERA.active();
    }

    public static boolean blockPerspectiveChange() { return !internalPerspective && active(); }
    private static void perspective(CameraType type) {
        internalPerspective = true;
        try { Minecraft.getInstance().options.setCameraType(type); }
        finally { internalPerspective = false; }
    }
    public static void stop() {
        if (!CAMERA.active()) return;
        int previous = CAMERA.previousPerspective();
        CAMERA.end();
        perspective(CameraType.values()[previous]);
    }

    public static boolean captureMouse(Entity player, double x, double y) {
        if (!active() || player != Minecraft.getInstance().player) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null && mc.isWindowActive()) CAMERA.turn(x, y, settings().values().sensitivity);
        return true; // Never forward captured deltas to the player's yaw/pitch, including while a menu is opening.
    }

    public static void tick(KeyMapping toggleKey, KeyMapping configKey) {
        Minecraft mc = Minecraft.getInstance();
        active();
        boolean toggleClicked = drain(toggleKey), configClicked = drain(configKey);
        boolean allowed = mc.player != null && mc.level != null && mc.player.isAlive() && !mc.player.isSleeping()
                && mc.getCameraEntity() == mc.player && mc.screen == null && mc.isWindowActive();
        boolean open = CONFIG.update(configKey.isDown(), configClicked, allowed);
        boolean toggle = TOGGLE.update(toggleKey.isDown(), toggleClicked, allowed && !open);
        if (open) mc.setScreen(FreeLookScreens.create(mc.screen)); // Configuration remains accessible when disabled.
        if (toggle && BuiltinModuleRuntime.isEnabled("htk:freelook") && settings().values().enabled) {
            if (CAMERA.active()) stop();
            else if (CAMERA.begin(mc.level, mc.player, mc.options.getCameraType().ordinal(), mc.player.getYRot(), mc.player.getXRot()))
                perspective(CameraType.THIRD_PERSON_BACK);
            mc.player.displayClientMessage(Component.translatable(CAMERA.active() ? "message.htoolkits.freelook.on" : "message.htoolkits.freelook.off"), true);
        }
    }
    private static boolean drain(KeyMapping key) { boolean clicked = false; while (key.consumeClick()) clicked = true; return clicked; }
}

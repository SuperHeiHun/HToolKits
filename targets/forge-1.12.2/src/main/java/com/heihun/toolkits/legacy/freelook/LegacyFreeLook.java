package com.heihun.toolkits.legacy.freelook;

import com.heihun.toolkits.freelook.FreeLookController;
import com.heihun.toolkits.freelook.FreeLookSettings;
import com.heihun.toolkits.freelook.FreeLookKeyLatch;
import com.heihun.toolkits.module.BuiltinModuleRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** 1.12.2 adapter. No transient writes to player yaw/pitch, even while rendering. */
public final class LegacyFreeLook {
    private static final FreeLookController CAMERA = new FreeLookController();
    private static final KeyBinding TOGGLE = new KeyBinding("key.htoolkits.freelook.toggle", Keyboard.KEY_V, "key.categories.gamma");
    private static final KeyBinding CONFIG = new KeyBinding("key.htoolkits.freelook.config", Keyboard.KEY_F8, "key.categories.gamma");
    private static final FreeLookKeyLatch TOGGLE_LATCH = new FreeLookKeyLatch(), CONFIG_LATCH = new FreeLookKeyLatch();
    private static FreeLookSettings settings;
    private LegacyFreeLook() {}

    public static void register() { ClientRegistry.registerKeyBinding(TOGGLE); ClientRegistry.registerKeyBinding(CONFIG); }
    public static FreeLookSettings settings() {
        if (settings == null) {
            settings = new FreeLookSettings(Minecraft.getMinecraft().mcDataDir.toPath().resolve("config/htoolkits-freelook.properties"));
            try { settings.load(); }
            catch (IOException | IllegalArgumentException error) {
                Logger.getLogger("HToolKits.FreeLook").log(Level.WARNING, "Could not load FreeLook settings; preserving file, using defaults", error);
            }
        }
        return settings;
    }
    public static void configure(FreeLookSettings.Values values) throws IOException { settings().apply(values); active(); }

    public static boolean active() {
        if (!BuiltinModuleRuntime.isEnabled("htk:freelook")) {
            stop();
            return false;
        }
        if (!CAMERA.active()) return false;
        Minecraft mc = Minecraft.getMinecraft();
        boolean eligible = settings().values().enabled && mc.player != null && mc.world != null && !mc.player.isDead
                && mc.player.isEntityAlive() && !mc.player.isPlayerSleeping() && !mc.gameSettings.debugCamEnable
                && mc.getRenderViewEntity() == mc.player;
        if (!CAMERA.valid(mc.world, mc.player, eligible)) stop();
        return CAMERA.active();
    }
    public static void stop() {
        if (!CAMERA.active()) return;
        int previous = CAMERA.previousPerspective(); CAMERA.end();
        Minecraft.getMinecraft().gameSettings.thirdPersonView = previous;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getMinecraft(); active();
        boolean toggleClicked = drain(TOGGLE), configClicked = drain(CONFIG);
        boolean allowed = mc.player != null && mc.world != null && mc.player.isEntityAlive() && !mc.player.isPlayerSleeping()
                && !mc.gameSettings.debugCamEnable && mc.getRenderViewEntity() == mc.player
                && mc.currentScreen == null && mc.inGameHasFocus;
        boolean open = CONFIG_LATCH.update(CONFIG.isKeyDown(), configClicked, allowed);
        boolean toggle = TOGGLE_LATCH.update(TOGGLE.isKeyDown(), toggleClicked, allowed && !open);
        if (open) mc.displayGuiScreen(new LegacyFreeLookScreen(mc.currentScreen));
        if (toggle && BuiltinModuleRuntime.isEnabled("htk:freelook") && settings().values().enabled) {
            if (CAMERA.active()) stop();
            else if (CAMERA.begin(mc.world, mc.player, mc.gameSettings.thirdPersonView, mc.player.rotationYaw, mc.player.rotationPitch))
                mc.gameSettings.thirdPersonView = 1;
            mc.player.sendStatusMessage(new TextComponentTranslation(CAMERA.active()
                    ? "message.htoolkits.freelook.on" : "message.htoolkits.freelook.off"), true);
        }
    }
    private static boolean drain(KeyBinding key) { boolean clicked = false; while (key.isPressed()) clicked = true; return clicked; }

    /** ASM ABI: receives vanilla's sensitivity/smoothing/inversion-adjusted deltas. Legacy pitch has the opposite sign. */
    public static void turn(Object player, float x, float y) {
        if (active() && player == Minecraft.getMinecraft().player) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.currentScreen == null && mc.inGameHasFocus) CAMERA.turn(x, -y, settings().values().sensitivity);
        } else ((Entity) player).turn(x, y);
    }
    public static float yaw(float vanilla) { return active() ? CAMERA.yaw() : vanilla; }
    public static float pitch(float vanilla) { return active() ? CAMERA.pitch() : vanilla; }
    public static float distance(float vanilla) { return active() ? (float) settings().values().distance : vanilla; }
    public static int perspective(int requested) { return active() ? 1 : requested; }
    /** Match the original FreeLook's unclipped camera, while leaving vanilla tracing untouched when disabled. */
    public static Object cameraRayTrace(Object world, Object from, Object to) {
        return active() ? null : ((World) world).rayTraceBlocks((Vec3d) from, (Vec3d) to);
    }
}

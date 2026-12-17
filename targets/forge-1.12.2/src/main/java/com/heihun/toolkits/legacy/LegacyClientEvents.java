package com.heihun.toolkits.legacy;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import com.heihun.toolkits.config.core.HudPosition;
import com.heihun.toolkits.config.core.BladeCounts;
import net.minecraft.item.ItemStack;
import com.heihun.toolkits.config.core.ReconnectTimer;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.client.event.GuiScreenEvent;

import com.heihun.toolkits.config.core.MapSound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;

import com.heihun.toolkits.compat.xaero.XaeroMapClicks;
import com.heihun.toolkits.legacy.tabtps.LegacyTabTpsClient;
import com.heihun.toolkits.legacy.tabtps.LegacyTpsClientCommand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

public final class LegacyClientEvents {
    private static final KeyBinding TOGGLE_GAMMA = new KeyBinding(
            "key.gamma.toggle_gamma", Keyboard.KEY_G, "key.categories.gamma");
    private static final KeyBinding TOGGLE_NIGHT_VISION = new KeyBinding(
            "key.gamma.toggle_nightvision", Keyboard.KEY_N, "key.categories.gamma");
    private static final LegacyToggleKeyLatch GAMMA_KEY = new LegacyToggleKeyLatch();
    private static final LegacyToggleKeyLatch NIGHT_VISION_KEY = new LegacyToggleKeyLatch();

    private LegacyClientEvents() {}

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void copyItem(net.minecraftforge.client.event.GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (event.isCanceled() || !(event.getGui() instanceof net.minecraft.client.gui.inventory.GuiContainer)
                || !Keyboard.getEventKeyState() || Keyboard.getEventKey() != Keyboard.KEY_C
                || !net.minecraft.client.gui.GuiScreen.isCtrlKeyDown()
                || net.minecraft.client.gui.GuiScreen.isShiftKeyDown() || net.minecraft.client.gui.GuiScreen.isAltKeyDown()) return;
        net.minecraft.client.gui.inventory.GuiContainer screen = (net.minecraft.client.gui.inventory.GuiContainer) event.getGui();
        // 不抢占铁砧、创造物品栏及模组容器中的文本输入复制。
        for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                if (!net.minecraft.client.gui.GuiTextField.class.isAssignableFrom(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    net.minecraft.client.gui.GuiTextField text = (net.minecraft.client.gui.GuiTextField) field.get(screen);
                    if (text != null && text.isFocused()) return;
                } catch (ReflectiveOperationException | RuntimeException ignored) { return; }
            }
        }
        net.minecraft.inventory.Slot slot = screen.getSlotUnderMouse();
        if (slot == null || !slot.getHasStack()) return;
        ResourceLocation id = slot.getStack().getItem().getRegistryName();
        if (id == null) return;
        net.minecraft.client.gui.GuiScreen.setClipboardString(id.toString());
        event.setCanceled(true);
    }

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void keepInventoryDuringPortal(net.minecraftforge.client.event.GuiOpenEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.getGui() == null && LegacyState.isPortalInventoryEnabled() && mc.player != null
                && mc.player.isInsideOfMaterial(net.minecraft.block.material.Material.PORTAL)
                && mc.currentScreen instanceof net.minecraft.client.gui.inventory.GuiContainer) {
            event.setCanceled(true);
        }
    }

    private final ReconnectTimer<ServerData> reconnect = new ReconnectTimer<>();

    private void tickReconnect(Minecraft mc) {
        if (mc.world != null && mc.player != null) {
            ServerData server = mc.getCurrentServerData();
            reconnect.joined(LegacyState.getReconnect().enabled && !mc.isSingleplayer() && !mc.isConnectedToRealms()
                    && server != null && !server.isOnLAN() ? server : null);
            return;
        }
        ServerData retry = reconnect.tick(LegacyState.getReconnect(), mc.currentScreen instanceof GuiDisconnected,
                mc.currentScreen instanceof GuiConnecting, Minecraft.getSystemTime());
        if (retry != null) mc.displayGuiScreen(new GuiConnecting(new GuiMultiplayer(new GuiMainMenu()), mc, retry));
    }

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void countdown(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.getGui() instanceof GuiDisconnected)) return;
        long seconds = reconnect.secondsLeft(Minecraft.getSystemTime());
        if (seconds == 0) return;
        String text = I18n.format("message.htoolkits.reconnect", seconds, reconnect.nextAttempt());
        event.getGui().drawCenteredString(Minecraft.getMinecraft().fontRenderer, text,
                event.getGui().width / 2, 8, 0xFFFFAA);
    }

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void hud(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.gameSettings.hideGUI) return;
        HudPosition fps = LegacyState.getFpsPosition(), coords = LegacyState.getCoordsPosition();
        HudPosition kills = LegacyState.getKillsPosition(), souls = LegacyState.getSoulsPosition();
        boolean blade = kills != HudPosition.OFF || souls != HudPosition.OFF;
        if (!blade && fps == HudPosition.OFF && coords == HudPosition.OFF) return;
        HudPosition.Rows rows = new HudPosition.Rows();
        int w = event.getResolution().getScaledWidth(), h = event.getResolution().getScaledHeight();
        if (fps != HudPosition.OFF) {
            String text = Minecraft.getDebugFPS() + " FPS";
            mc.fontRenderer.drawStringWithShadow(text, fps.x(w, mc.fontRenderer.getStringWidth(text)),
                    fps.y(h, mc.fontRenderer.FONT_HEIGHT, rows.next(fps)), 0xFFFFFF);
        }
        if (coords != HudPosition.OFF && !mc.isReducedDebug()) {
            String text = HudPosition.coordinates(mc.player.posX, mc.player.posY, mc.player.posZ);
            mc.fontRenderer.drawStringWithShadow(text, coords.x(w, mc.fontRenderer.getStringWidth(text)),
                    coords.y(h, mc.fontRenderer.FONT_HEIGHT, rows.next(coords)), 0xFFFFFF);
        }
        if (!blade) return;
        ItemStack stack = mc.player.getHeldItemMainhand();
        if (stack.isEmpty() || !BladeCounts.isBlade(stack.getItem())) stack = mc.player.getHeldItemOffhand();
        if (stack.isEmpty() || !BladeCounts.isBlade(stack.getItem())) return;
        net.minecraft.nbt.NBTTagCompound tag = stack.getTagCompound();
        if (kills != HudPosition.OFF) drawCount(mc, rows, kills, w, h, "kills", tag == null ? 0 : tag.getInteger("killCount"));
        if (souls != HudPosition.OFF) drawCount(mc, rows, souls, w, h, "souls", tag == null ? 0 : tag.getInteger("ProudSoul"));
    }

    private static void drawCount(Minecraft mc, HudPosition.Rows rows, HudPosition pos, int w, int h, String key, int count) {
        String text = I18n.format("hud.htoolkits." + key, count);
        mc.fontRenderer.drawStringWithShadow(text, pos.x(w, mc.fontRenderer.getStringWidth(text)),
                pos.y(h, mc.fontRenderer.FONT_HEIGHT, rows.next(pos)), 0xFFFFFF);
    }

    public static void configureXaero() {
        IntegrationBootstrap.initialize();
        XaeroMapClicks.configure(() -> "AVAILABLE".equals(com.heihun.toolkits.integration.IntegrationRuntime.status("htk:xaero")),
                LegacyState::isMapSafeMode,
                () -> Minecraft.getMinecraft().playerController == null || Minecraft.getMinecraft().playerController.shouldDrawHUD(),
                LegacyClientEvents::teleportUnavailable);
    }

    public static void register() {
        IntegrationBootstrap.initialize();
        ClientRegistry.registerKeyBinding(TOGGLE_GAMMA);
        ClientRegistry.registerKeyBinding(TOGGLE_NIGHT_VISION);
        com.heihun.toolkits.legacy.freelook.LegacyFreeLook.register();
        ClientCommandHandler.instance.registerCommand(new LegacyCommand("gamma"));
        ClientCommandHandler.instance.registerCommand(new LegacyCommand("nightvision"));
        ClientCommandHandler.instance.registerCommand(new HtkLegacyCommand());
        ClientCommandHandler.instance.registerCommand(new LegacyWhereClient.WhereCommand());
        ClientCommandHandler.instance.registerCommand(new LegacyWhereClient.CopyCommand());
        LegacyTabTpsClient.init();
        ClientCommandHandler.instance.registerCommand(new LegacyTpsClientCommand("tabtps"));
        MinecraftForge.EVENT_BUS.register(new LegacyClientEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyStatsSearch());
    }

    private static void teleportUnavailable() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.player != null && minecraft.world != null) {
            String id = LegacyState.getMapSound();
            if (MapSound.OFF.equals(id)) return;
            SoundEvent sound = MapSound.DEFAULT.equals(id) ? null : SoundEvent.REGISTRY.getObject(new ResourceLocation(id));
            minecraft.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(
                    sound == null ? SoundEvents.BLOCK_NOTE_BASS : sound, 1.0F));
        }
    }

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void removeFog(EntityViewRenderEvent.FogDensity event) {
        if (!LegacyState.isNoFogRuntimeEnabled()) return;
        // Forge 只覆盖密度；显式选择指数雾，防止沿用上一帧的线性雾距离。
        GlStateManager.setFog(GlStateManager.FogMode.EXP);
        event.setDensity(0F);
        event.setCanceled(true);
    }

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        XaeroMapClicks.screenChanged(minecraft.currentScreen);
        tickReconnect(minecraft);
        boolean gammaClicked = consumePresses(TOGGLE_GAMMA);
        boolean nightVisionClicked = consumePresses(TOGGLE_NIGHT_VISION);
        boolean allowed = canToggle(minecraft);

        if (GAMMA_KEY.update(TOGGLE_GAMMA.isKeyDown(), gammaClicked, allowed)) {
            LegacyState.toggleGamma();
            status(minecraft, "message.gamma.status", enabled(LegacyState.isGammaEnabled()), LegacyState.getGammaValue());
        }
        if (NIGHT_VISION_KEY.update(TOGGLE_NIGHT_VISION.isKeyDown(), nightVisionClicked, allowed)) {
            LegacyState.toggleNightVision();
            status(minecraft, "message.gamma.nightvision.status", enabled(LegacyState.isNightVisionEnabled()));
        }
        LegacyTabTpsClient.tick();
        com.heihun.toolkits.legacy.freelook.LegacyFreeLook.tick();
    }

    private static boolean consumePresses(KeyBinding key) {
        boolean clicked = false;
        while (key.isPressed()) {
            clicked = true;
        }
        return clicked;
    }

    private static boolean canToggle(Minecraft minecraft) {
        return minecraft.player != null && minecraft.world != null
                && minecraft.currentScreen == null && minecraft.inGameHasFocus;
    }

    private static void status(Minecraft minecraft, String key, Object... args) {
        minecraft.player.sendStatusMessage(new TextComponentTranslation(key, args), true);
    }

    private static TextComponentTranslation enabled(boolean enabled) {
        return new TextComponentTranslation(enabled ? "message.gamma.enabled" : "message.gamma.disabled");
    }
}

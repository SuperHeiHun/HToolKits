package com.heihun.toolkits.client.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.logging.Level;
import java.util.logging.Logger;

/** Loader-facing boundary: no YACL types in fields or method signatures. */
public final class OptionalConfigScreens {
    public static final String YACL_MOD_ID = "yet_another_config_lib_v3";
    private OptionalConfigScreens() {}

    public static Screen create(Screen parent) {
        return new ConfigHomeScreen(parent);
    }

    static Screen editor(Screen parent, ConfigHomeScreen.Page page) {
        try {
            return YaclConfigScreen.create(parent, page);
        } catch (LinkageError | RuntimeException error) {
            Logger.getLogger("HToolKits.YACL").log(Level.WARNING, "Could not open the optional YACL configuration screen", error);
            return new ErrorScreen(parent);
        }
    }

    private static final class ErrorScreen extends Screen {
        private final Screen parent;
        private ErrorScreen(Screen parent) { super(Component.translatable("config.htoolkits.error")); this.parent = parent; }
        @Override protected void init() {
            addRenderableWidget(Button.builder(Component.translatable("gui.back"), button -> onClose())
                    .bounds(width / 2 - 100, height / 2 + 35, 200, 20).build());
        }
        @Override public void onClose() { Minecraft.getInstance().setScreen(parent); }
        @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.fill(0, 0, width, height, 0xEE101010);
            graphics.drawCenteredString(font, title, width / 2, height / 2 - 40, 0xFFFFFF);
            graphics.drawWordWrap(font, Component.translatable("config.htoolkits.error.desc"), 20, height / 2 - 15, width - 40, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, partialTick);
        }
    }
}

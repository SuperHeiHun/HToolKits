package com.heihun.toolkits.client.freelook;

import com.heihun.toolkits.freelook.FreeLookSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Dependency-free F8 fallback. Edits remain detached until Save, so YACL is never a required mod. */
public final class FreeLookScreen extends Screen {
    private final Screen parent;
    private final FreeLookSettings.Draft draft = new FreeLookSettings.Draft(FreeLookClient.settings().values());
    private EditBox distance, sensitivity;
    private Button enabled, collision;
    private Component error = Component.empty();

    public FreeLookScreen(Screen parent) { super(text("title")); this.parent = parent; }
    private static Component text(String key) { return Component.translatable("config.htoolkits.freelook." + key); }

    @Override protected void init() {
        String distanceText = distance == null ? Double.toString(draft.distance) : distance.getValue();
        String sensitivityText = sensitivity == null ? Double.toString(draft.sensitivity) : sensitivity.getValue();
        enabled = addRenderableWidget(Button.builder(enabledText(), button -> { draft.enabled = !draft.enabled; button.setMessage(enabledText()); })
                .bounds(width / 2 - 120, height / 2 - 78, 240, 20).build());
        distance = new EditBox(font, width / 2 + 20, height / 2 - 44, 100, 20, text("distance"));
        sensitivity = new EditBox(font, width / 2 + 20, height / 2 - 12, 100, 20, text("sensitivity"));
        distance.setValue(distanceText); sensitivity.setValue(sensitivityText);
        addRenderableWidget(distance); addRenderableWidget(sensitivity);
        distance.setResponder(value -> { try { draft.distance = Double.parseDouble(value); } catch (NumberFormatException ignored) { } });
        sensitivity.setResponder(value -> { try { draft.sensitivity = Double.parseDouble(value); } catch (NumberFormatException ignored) { } });
        collision = addRenderableWidget(Button.builder(collisionText(), button -> {
            draft.collision = !draft.collision; button.setMessage(collisionText());
        }).bounds(width / 2 - 120, height / 2 + 14, 240, 20).build());
        addRenderableWidget(Button.builder(text("defaults"), button -> {
            draft.reset(FreeLookSettings.DEFAULTS); enabled.setMessage(enabledText());
            collision.setMessage(collisionText());
            distance.setValue(Double.toString(draft.distance)); sensitivity.setValue(Double.toString(draft.sensitivity));
        }).bounds(width / 2 - 120, height / 2 + 36, 240, 20).build());
        addRenderableWidget(Button.builder(text("save"), button -> save()).bounds(width / 2 - 120, height / 2 + 58, 116, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose()).bounds(width / 2 + 4, height / 2 + 58, 116, 20).build());
    }
    private Component collisionText() { return text("collision").copy().append(": ").append(Component.translatable(draft.collision ? "options.on" : "options.off")); }
    private Component enabledText() { return text("enabled").copy().append(": ").append(Component.translatable(draft.enabled ? "options.on" : "options.off")); }
    private void save() {
        try {
            draft.distance = Double.parseDouble(distance.getValue()); draft.sensitivity = Double.parseDouble(sensitivity.getValue());
            FreeLookClient.configure(draft.validated()); onClose();
        } catch (RuntimeException failure) {
            error = text("error");
            if (!(failure instanceof IllegalArgumentException))
                java.util.logging.Logger.getLogger("HToolKits.FreeLook").log(java.util.logging.Level.WARNING, "Could not save FreeLook settings", failure);
        }
    }
    @Override public void onClose() { Minecraft.getInstance().setScreen(parent); }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xEE101010);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 112, 0xFFFFFF);
        graphics.drawString(font, text("distance"), width / 2 - 120, height / 2 - 38, 0xFFFFFF);
        graphics.drawString(font, text("sensitivity"), width / 2 - 120, height / 2 - 6, 0xFFFFFF);
        graphics.drawWordWrap(font, error, 20, height / 2 + 94, width - 40, 0xFF7777);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}

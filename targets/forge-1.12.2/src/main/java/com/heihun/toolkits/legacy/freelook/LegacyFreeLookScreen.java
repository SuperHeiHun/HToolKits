package com.heihun.toolkits.legacy.freelook;

import com.heihun.toolkits.freelook.FreeLookSettings;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import java.io.IOException;
import org.lwjgl.input.Keyboard;

/** Native 1.12.2 configuration screen; no Mixin/YACL dependency and no writes until Save. */
public final class LegacyFreeLookScreen extends GuiScreen {
    private final GuiScreen parent;
    private final FreeLookSettings.Draft draft = new FreeLookSettings.Draft(LegacyFreeLook.settings().values());
    private GuiTextField distance, sensitivity;
    private GuiButton enabled, collision;
    private String collisionText() { return text("collision") + ": " + I18n.format(draft.collision ? "options.on" : "options.off"); }
    private String error = "";
    public LegacyFreeLookScreen(GuiScreen parent) { this.parent = parent; }
    private static String text(String key) { return I18n.format("config.htoolkits.freelook." + key); }
    private String enabledText() { return text("enabled") + ": " + I18n.format(draft.enabled ? "options.on" : "options.off"); }

    @Override public void initGui() {
        String distanceText = distance == null ? Double.toString(draft.distance) : distance.getText();
        String sensitivityText = sensitivity == null ? Double.toString(draft.sensitivity) : sensitivity.getText();
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        enabled = addButton(new GuiButton(0, width / 2 - 120, height / 2 - 78, 240, 20, enabledText()));
        distance = new GuiTextField(0, fontRenderer, width / 2 + 20, height / 2 - 44, 100, 20);
        sensitivity = new GuiTextField(1, fontRenderer, width / 2 + 20, height / 2 - 12, 100, 20);
        distance.setText(distanceText); sensitivity.setText(sensitivityText);
        collision = addButton(new GuiButton(4, width / 2 - 120, height / 2 + 14, 240, 20, collisionText()));
        addButton(new GuiButton(1, width / 2 - 120, height / 2 + 36, 240, 20, text("defaults")));
        addButton(new GuiButton(2, width / 2 - 120, height / 2 + 58, 116, 20, text("save")));
        addButton(new GuiButton(3, width / 2 + 4, height / 2 + 58, 116, 20, I18n.format("gui.cancel")));
    }
    @Override protected void actionPerformed(GuiButton button) {
        if (button.id == 0) { draft.enabled = !draft.enabled; enabled.displayString = enabledText(); }
        else if (button.id == 4) { draft.collision = !draft.collision; collision.displayString = collisionText(); }
        else if (button.id == 1) {
            draft.reset(FreeLookSettings.DEFAULTS); enabled.displayString = enabledText();
            collision.displayString = collisionText();
            distance.setText(Double.toString(draft.distance)); sensitivity.setText(Double.toString(draft.sensitivity));
        } else if (button.id == 2) {
            try {
                draft.distance = Double.parseDouble(distance.getText()); draft.sensitivity = Double.parseDouble(sensitivity.getText());
                LegacyFreeLook.configure(draft.validated()); mc.displayGuiScreen(parent);
            } catch (IOException | RuntimeException failure) {
                error = text("error");
                if (!(failure instanceof IllegalArgumentException))
                    java.util.logging.Logger.getLogger("HToolKits.FreeLook").log(java.util.logging.Level.WARNING, "Could not save FreeLook settings", failure);
            }
        } else if (button.id == 3) mc.displayGuiScreen(parent);
    }
    @Override protected void keyTyped(char character, int key) throws IOException {
        if (key == Keyboard.KEY_ESCAPE) { mc.displayGuiScreen(parent); return; }
        if (key == Keyboard.KEY_TAB) { boolean first = !distance.isFocused(); distance.setFocused(first); sensitivity.setFocused(!first); return; }
        distance.textboxKeyTyped(character, key); sensitivity.textboxKeyTyped(character, key);
    }
    @Override protected void mouseClicked(int x, int y, int button) throws IOException {
        super.mouseClicked(x, y, button); distance.mouseClicked(x, y, button); sensitivity.mouseClicked(x, y, button);
    }
    @Override public void updateScreen() { distance.updateCursorCounter(); sensitivity.updateCursorCounter(); }
    @Override public void onGuiClosed() { Keyboard.enableRepeatEvents(false); }
    @Override public void drawScreen(int mouseX, int mouseY, float partialTick) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, text("title"), width / 2, height / 2 - 112, 0xFFFFFF);
        drawString(fontRenderer, text("distance"), width / 2 - 120, height / 2 - 38, 0xFFFFFF);
        drawString(fontRenderer, text("sensitivity"), width / 2 - 120, height / 2 - 6, 0xFFFFFF);
        fontRenderer.drawSplitString(error, 20, height / 2 + 94, width - 40, 0xFF7777);
        distance.drawTextBox(); sensitivity.drawTextBox(); super.drawScreen(mouseX, mouseY, partialTick);
    }
}

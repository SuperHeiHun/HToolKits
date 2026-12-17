package com.heihun.toolkits.legacy;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.achievement.GuiStats;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityList;
import net.minecraft.stats.StatBase;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Client-only search UI. The transformer supplies filtered views, never mutating StatList. */
public final class LegacyStatsSearch {
    private static GuiStats screen;
    private static GuiTextField search;

    @SubscribeEvent public void close(net.minecraftforge.client.event.GuiOpenEvent event) {
        if (event.getGui() instanceof GuiStats) return;
        screen = null;
        search = null;
    }

    @SubscribeEvent public void init(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.getGui() instanceof GuiStats)) return;
        String value = screen == event.getGui() && search != null ? search.getText() : "";
        screen = (GuiStats) event.getGui();
        int width = Math.max(60, Math.min(140, screen.width / 2 - 50));
        search = new GuiTextField(917, Minecraft.getMinecraft().fontRenderer, screen.width - width - 8, 6, width, 20);
        search.setMaxStringLength(100);
        search.setText(value);
    }

    @SubscribeEvent public void draw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (event.getGui() != screen || search == null) return;
        search.drawTextBox();
        if (search.getText().isEmpty() && !search.isFocused())
            Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(I18n.format("gui.htoolkits.stats.search"),
                    search.x + 4, search.y + 6, 0x888888);
    }

    @SubscribeEvent public void key(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (event.getGui() != screen || search == null || !Keyboard.getEventKeyState()) return;
        if (search.textboxKeyTyped(Keyboard.getEventCharacter(), Keyboard.getEventKey())) event.setCanceled(true);
    }

    @SubscribeEvent public void mouse(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (event.getGui() != screen || search == null || !Mouse.getEventButtonState()) return;
        Minecraft mc = Minecraft.getMinecraft();
        int x = Mouse.getEventX() * screen.width / mc.displayWidth;
        int y = screen.height - Mouse.getEventY() * screen.height / mc.displayHeight - 1;
        search.mouseClicked(x, y, Mouse.getEventButton());
        if (search.isFocused()) event.setCanceled(true);
    }

    public static List<?> filter(List<?> source) {
        if (Minecraft.getMinecraft().currentScreen != screen || search == null) return source;
        String needle = search.getText().trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) return source;
        List<Object> result = new ArrayList<>();
        for (Object entry : source) {
            String name;
            if (entry instanceof StatBase) name = ((StatBase) entry).getStatName().getUnformattedText();
            else if (entry instanceof EntityList.EntityEggInfo) {
                EntityList.EntityEggInfo egg = (EntityList.EntityEggInfo) entry;
                name = I18n.format("entity." + EntityList.getTranslationName(egg.spawnedID) + ".name");
            } else { result.add(entry); continue; }
            if (com.heihun.toolkits.config.core.PinyinSearch.matches(name, needle)) result.add(entry);
        }
        return result;
    }
}

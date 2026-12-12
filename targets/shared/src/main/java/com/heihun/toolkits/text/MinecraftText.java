package com.heihun.toolkits.text;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Converts the version-neutral formatter's legacy colors to native component styles. */
public final class MinecraftText {
    private MinecraftText() {}

    public static Component colored(String text) {
        MutableComponent result = Component.empty();
        ChatFormatting color = ChatFormatting.WHITE;
        int start = 0;
        for (int i = 0; i + 1 < text.length(); i++) {
            if (text.charAt(i) != '\u00a7') continue;
            if (i > start) result.append(Component.literal(text.substring(start, i)).withStyle(color));
            ChatFormatting next = ChatFormatting.getByCode(text.charAt(++i));
            color = next == null || next == ChatFormatting.RESET ? ChatFormatting.WHITE : next;
            start = i + 1;
        }
        if (start < text.length()) result.append(Component.literal(text.substring(start)).withStyle(color));
        return result;
    }
}

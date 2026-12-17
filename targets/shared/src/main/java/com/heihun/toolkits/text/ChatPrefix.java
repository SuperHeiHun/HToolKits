package com.heihun.toolkits.text;

import net.minecraft.network.chat.Component;

/** Idempotent decoration for HToolKits-owned chat messages. */
public final class ChatPrefix {
    private ChatPrefix() {}

    public static Component decorate(Component text, boolean enabled) {
        if (text == null || !enabled) return text;
        String plain = text.getString();
        if (plain.startsWith("[HToolKits]")) return text;
        boolean ownLine = plain.indexOf('\n') >= 0 || plain.indexOf('\r') >= 0;
        Component prefix = Component.literal("[HToolKits]").withStyle(style -> style.withColor(0x00BFFF));
        return Component.empty().append(prefix).append(ownLine ? "\n" : " ").append(text);
    }
}

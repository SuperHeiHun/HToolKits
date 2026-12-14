package com.heihun.toolkits.config.core;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** 仅对本地显示文本做字面匹配，不解析正则或修改收到的消息。 */
public final class TextFilters {
    public enum Channel {
        ACTIONBAR, TITLE, SUBTITLE, CHAT;
        public String key() { return name().toLowerCase(Locale.ROOT); }
    }

    private static final Pattern FORMAT = Pattern.compile("(?i)§[0-9a-fk-orx]");
    private final EnumMap<Channel, String> raw = new EnumMap<>(Channel.class);
    private final EnumMap<Channel, List<String>> rules = new EnumMap<>(Channel.class);

    public TextFilters(Map<Channel, String> values) {
        for (Channel channel : Channel.values()) {
            String text = values.getOrDefault(channel, "");
            raw.put(channel, text);
            List<String> words = new ArrayList<>();
            for (String part : text.split("\\|")) {
                String word = plain(part).trim();
                if (!word.isEmpty()) words.add(word);
            }
            rules.put(channel, words);
        }
    }

    private static String plain(String text) {
        return FORMAT.matcher(text).replaceAll("").toLowerCase(Locale.ROOT);
    }

    public EnumMap<Channel, String> draft() { return new EnumMap<>(raw); }
    public boolean blocks(Channel channel, String text) {
        List<String> words = rules.get(channel);
        if (words.isEmpty() || text == null || text.isEmpty()) return false;
        String visible = plain(text);
        for (String word : words) if (visible.contains(word)) return true;
        return false;
    }
}

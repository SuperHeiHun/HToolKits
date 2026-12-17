package com.heihun.toolkits.config.core;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Offline Han syllable lookup shared by Java 8/17/21, with bounded search caching. */
public final class PinyinSearch {
    private static final Map<Integer, String> PINYIN = load();
    private static Map<Integer, String> load() {
        Map<Integer, String> result = new java.util.HashMap<>();
        try (java.io.InputStream input = PinyinSearch.class.getResourceAsStream("/assets/htoolkits/search/pinyin.tsv.gz")) {
            if (input == null) throw new java.io.IOException("Missing pinyin table");
            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(
                    new java.util.zip.GZIPInputStream(input), java.nio.charset.StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    int split = line.indexOf('=');
                    result.put(Integer.parseInt(line.substring(0, split), 16), line.substring(split + 1));
                }
            }
        } catch (java.io.IOException error) { throw new IllegalStateException("Cannot load pinyin table", error); }
        return result;
    }
    private static final Map<String, String[]> CACHE = new LinkedHashMap<String, String[]>(256, 0.75F, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String[]> entry) { return size() > 2048; }
    };
    private PinyinSearch() {}

    private static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).toLowerCase(Locale.ROOT)
                .replaceAll("\\p{M}+", "").replaceAll("[^\\p{L}\\p{N}]", "");
    }

    public static synchronized boolean matches(String text, String query) {
        if (text == null || query == null) return false;
        String needle = normalize(query);
        if (needle.isEmpty()) return true;
        if (normalize(text).contains(needle)) return true;
        String[] tokens = CACHE.get(text);
        if (tokens == null) {
            int[] points = text.codePoints().toArray();
            tokens = new String[points.length];
            for (int i = 0; i < points.length; i++) {
                String character = new String(Character.toChars(points[i]));
                tokens[i] = PINYIN.getOrDefault(points[i], normalize(character));
            }
            CACHE.put(text, tokens);
        }
        // Each character may match literally, as a full syllable, or as its initial.
        // Start at any token and permit a partial last syllable for incremental typing.
        boolean[] positions = new boolean[needle.length() + 1];
        int offset = 0;
        for (String token : tokens) {
            String raw = normalize(new String(Character.toChars(text.codePointAt(offset))));
            offset += Character.charCount(text.codePointAt(offset));
            boolean[] next = new boolean[positions.length];
            positions[0] = true;
            for (int pos = 0; pos < needle.length(); pos++) {
                if (!positions[pos]) continue;
                for (String option : new String[]{raw, token, token.isEmpty() ? "" : token.substring(0, 1)}) {
                    if (option.isEmpty()) { next[pos] = true; continue; }
                    String rest = needle.substring(pos);
                    if (option.startsWith(rest)) return true;
                    if (rest.startsWith(option)) next[pos + option.length()] = true;
                }
            }
            if (next[needle.length()]) return true;
            positions = next;
        }
        return false;
    }
}

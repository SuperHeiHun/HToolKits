package com.heihun.toolkits.legacy.core;

/** Pure-Java hook adapted from the user-supplied No Unicode project. No Minecraft initialization. */
public final class UnicodePolicy {
    private UnicodePolicy() {}

    public static boolean filterAutomaticUnicode(boolean original, String languageCode) {
        if (languageCode == null) return original;

        boolean chinese = "zh".equalsIgnoreCase(languageCode)
                || languageCode.regionMatches(true, 0, "zh_", 0, 3)
                || languageCode.regionMatches(true, 0, "zh-", 0, 3);

        // Only filter automatic locale detection. The caller's forceUnicodeFont option remains intact.
        return original && !chinese;
    }
}

package com.heihun.toolkits.legacy.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class UnicodePolicyTest {
    @Test
    public void disablesAutomaticUnicodeForChineseVariants() {
        for (String language : new String[]{"zh_cn", "zh_tw", "zh_hk", "zh_mo", "zh_sg", "ZH_CN", "zh-CN", "ZH-tw", "zh"})
            assertFalse(language, UnicodePolicy.filterAutomaticUnicode(true, language));
    }

    @Test
    public void preservesOtherAndUnknownLanguages() {
        for (String language : new String[]{"en_us", "ja_jp", "ko_kr", "ar_sa", "", "z", "zho", "zhx_cn", "xzh_cn", null}) {
            assertTrue(String.valueOf(language), UnicodePolicy.filterAutomaticUnicode(true, language));
            assertFalse(String.valueOf(language), UnicodePolicy.filterAutomaticUnicode(false, language));
        }
    }

    @Test
    public void neverEnablesAnOriginallyDisabledFlag() {
        for (String language : new String[]{"zh_cn", "zh_tw", "zh-hk", "zh", "en_us", null})
            assertFalse(UnicodePolicy.filterAutomaticUnicode(false, language));
    }

    @Test
    public void preservesManualForceUnicodeInTheVanillaExpression() {
        for (String language : new String[]{"zh_cn", "zh_tw", "en_us", "ja_jp", null}) {
            for (boolean original : new boolean[]{false, true}) {
                for (boolean force : new boolean[]{false, true}) {
                    boolean actual = UnicodePolicy.filterAutomaticUnicode(original, language) || force;
                    boolean expected = "zh_cn".equals(language) || "zh_tw".equals(language) ? force : original || force;
                    assertEquals(String.valueOf(language), expected, actual);
                }
            }
        }
    }
}

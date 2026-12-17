package com.heihun.toolkits.config;

import com.heihun.toolkits.config.core.PinyinSearch;
import org.junit.Test;
import static org.junit.Assert.*;

public class PinyinSearchTest {
    @Test public void supportsMinecraftIcuOnJava8() {
        assertTrue(PinyinSearch.matches("钻石镐", "zuanshigao"));
        assertTrue(PinyinSearch.matches("钻石镐", "zsg"));
        assertTrue(PinyinSearch.matches("钻石镐", "钻shi镐"));
        assertFalse(PinyinSearch.matches("钻石镐", "nitu"));
    }
}

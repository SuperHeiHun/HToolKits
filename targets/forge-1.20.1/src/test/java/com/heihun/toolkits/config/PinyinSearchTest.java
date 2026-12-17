package com.heihun.toolkits.config;

import com.heihun.toolkits.config.core.PinyinSearch;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PinyinSearchTest {
    @Test void supportsGeneralChineseFullInitialAndMixedQueries() {
        assertTrue(PinyinSearch.matches("钻石镐", "zuanshigao"));
        assertTrue(PinyinSearch.matches("钻石镐", "zsg"));
        assertTrue(PinyinSearch.matches("钻石镐", "钻shi镐"));
        assertTrue(PinyinSearch.matches("钻石镐", "zuanshig"));
        assertTrue(PinyinSearch.matches("泥土", "nitu"));
        assertTrue(PinyinSearch.matches("FPS 坐标", "fpszb"));
        assertTrue(PinyinSearch.matches("Diamond Pickaxe", "PICKAXE"));
        assertTrue(PinyinSearch.matches("钻石镐", ""));
        assertFalse(PinyinSearch.matches("钻石镐", "nitu"));
        assertFalse(PinyinSearch.matches("钻石镐", "zg"));
    }
}

package com.heihun.toolkits.neoforge.config;

import com.heihun.toolkits.integration.IntegrationBootstrapAudit;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/** NeoForge-side optional YACL boundary check; no Minecraft or YACL runtime is started. */
class NeoYaclWiringTest {
    @Test
    void optionalBoundaryLoadsWithoutYacl() throws Exception {
        ClassLoader loader = getClass().getClassLoader();
        assertNull(loader.getResource("dev/isxander/yacl3/api/YetAnotherConfigLib.class"));
        assertNotNull(Class.forName("com.heihun.toolkits.client.config.OptionalConfigScreens", false, loader));
        assertNotNull(Class.forName("com.heihun.toolkits.client.ConfigScreenRegistration", false, loader));
        for (String name : new String[]{"com/heihun/toolkits/client/config/OptionalConfigScreens.class",
                "com/heihun/toolkits/client/config/ClientConfigDraft.class", "com/heihun/toolkits/client/ConfigScreenRegistration.class"}) {
            assertFalse(new String(resource(name), StandardCharsets.ISO_8859_1).contains("dev/isxander/yacl3/"), name);
        }
    }

    @Test
    void screenRegistrationUsesCompatibleIntegrationStatusBeforeLoaderPresence() throws Exception {
        IntegrationBootstrapAudit.yaclScreenGate(getClass().getClassLoader());
    }

    @Test
    void statusLabelsAreBilingualAndScreenReferencesStatusBridges() throws Exception {
        String english = text("assets/htoolkits/lang/en_us.json");
        String chinese = text("assets/htoolkits/lang/zh_cn.json");
        for (String key : new String[]{"config.htoolkits.modules", "config.htoolkits.integration",
                "config.htoolkits.extensions", "config.htoolkits.integration.yacl", "config.htoolkits.extensions.spi"}) {
            assertTrue(english.contains("\"" + key + "\""), key);
            assertTrue(chinese.contains("\"" + key + "\""), key + " zh");
        }
        for (String key : new String[]{"config.htoolkits.modules.gamma", "config.htoolkits.modules.night.vision",
                "config.htoolkits.integration.iris", "config.htoolkits.extensions.spi"}) {
            assertTrue(english.contains("\"" + key + "\""), key);
            assertTrue(chinese.contains("\"" + key + "\""), key + " zh");
            assertFalse(jsonValue(english, key).contains("%s"), key + " English placeholder");
            assertFalse(jsonValue(chinese, key).contains("%s"), key + " Chinese placeholder");
        }
        for (String key : new String[]{"config.htoolkits.status.enabled", "config.htoolkits.status.not.initialized"}) {
            assertTrue(english.contains("\"" + key + "\""), key);
            assertTrue(chinese.contains("\"" + key + "\""), key + " zh");
        }
        String screen = new String(resource("com/heihun/toolkits/client/config/YaclConfigScreen.class"), StandardCharsets.ISO_8859_1);
        assertTrue(screen.contains("ModuleCatalog"));
        assertTrue(screen.contains("IntegrationRuntime"));
        assertTrue(screen.contains("available"));
        assertTrue(screen.contains("status."));
    }

    private static String text(String name) throws Exception { return new String(resource(name), StandardCharsets.UTF_8); }
    private static String jsonValue(String json, String key) {
        String prefix = "\"" + key + "\": \"";
        int start = json.indexOf(prefix);
        assertTrue(start >= 0, key);
        start += prefix.length();
        int end = json.indexOf('"', start);
        assertTrue(end >= 0, key);
        return json.substring(start, end);
    }
    private static byte[] resource(String name) throws Exception {
        try (InputStream input = NeoYaclWiringTest.class.getClassLoader().getResourceAsStream(name)) {
            assertNotNull(input, name);
            return input.readAllBytes();
        }
    }
}

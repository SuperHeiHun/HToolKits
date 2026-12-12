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
        String screen = new String(resource("com/heihun/toolkits/client/config/YaclConfigScreen.class"), StandardCharsets.ISO_8859_1);
        assertTrue(screen.contains("ModuleCatalog"));
        assertTrue(screen.contains("IntegrationRuntime"));
    }

    private static String text(String name) throws Exception { return new String(resource(name), StandardCharsets.UTF_8); }
    private static byte[] resource(String name) throws Exception {
        try (InputStream input = NeoYaclWiringTest.class.getClassLoader().getResourceAsStream(name)) {
            assertNotNull(input, name);
            return input.readAllBytes();
        }
    }
}

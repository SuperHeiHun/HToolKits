package com.heihun.toolkits.client.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.heihun.toolkits.integration.IntegrationBootstrapAudit;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/** Bytecode/resource checks only. YACL is compileOnly and deliberately absent from this runtime. */
class YaclWiringTest {
    @Test
    void yaclIsNotRequiredToLoadTheBoundaryOrTheDraftModel() throws Exception {
        ClassLoader loader = getClass().getClassLoader();
        assertNull(loader.getResource("dev/isxander/yacl3/api/YetAnotherConfigLib.class"));
        assertNotNull(Class.forName("com.heihun.toolkits.client.config.OptionalConfigScreens", false, loader));
        assertNotNull(Class.forName("com.heihun.toolkits.client.ConfigScreenRegistration", false, loader));
        assertNotNull(Class.forName("com.heihun.toolkits.client.config.ClientConfigDraft", false, loader));
        for (String name : new String[]{"GammaMod", "client/ClientModEvents", "client/ConfigScreenRegistration",
                "client/config/OptionalConfigScreens", "client/config/ClientConfigDraft", "client/ClientState", "tabtps/TpsSettings"}) {
            String constants = new String(resource("com/heihun/toolkits/" + name + ".class"), StandardCharsets.ISO_8859_1);
            assertFalse(constants.contains("dev/isxander/yacl3/"), name + " must not link YACL types");
        }
    }

    @Test
    void metadataDeclaresAClientSideOptionalDependency() throws Exception {
        String metadata = text("META-INF/mods.toml");
        String dependency = java.util.Arrays.stream(metadata.split("\\[\\[dependencies.htoolkits]]"))
                .filter(section -> section.contains("modId=\"yet_another_config_lib_v3\"")).findFirst().orElseThrow();
        assertTrue(dependency.contains("mandatory=false"));
        assertTrue(dependency.contains("side=\"CLIENT\""));
        assertTrue(dependency.contains("ordering=\"AFTER\""));
    }

    @Test
    void configFactoryIsRegisteredOnlyAfterCheckingTheOptionalMod() throws Exception {
        IntegrationBootstrapAudit.yaclScreenGate(getClass().getClassLoader());
        ClassNode registration = read("client/ConfigScreenRegistration");
        MethodNode register = registration.methods.stream().filter(method -> method.name.equals("register")).findFirst().orElseThrow();
        int index = 0, detection = -1, factoryRegistration = -1;
        for (MethodNode method : registration.methods) {
            for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.name.equals("registerExtensionPoint")) factoryRegistration = 1;
            }
        }
        for (AbstractInsnNode instruction : register.instructions) {
            if (instruction instanceof MethodInsnNode call) {
                if (call.name.equals("isLoaded")) detection = index;
                if (call.name.equals("getModContainerById")) assertTrue(detection >= 0 && detection < index);
            }
            index++;
        }
        assertTrue(detection >= 0);
        assertEquals(1, factoryRegistration);
        assertTrue(textClass("client/ConfigScreenRegistration").contains("yet_another_config_lib_v3"));
        ClassNode events = read("client/ClientModEvents");
        assertTrue(events.methods.stream().anyMatch(method -> method.name.equals("clientSetup")));
        assertFalse(textClass("GammaMod").contains("YaclConfigScreen"));
    }

    @Test
    void visualDraftAppliesAllValuesWithoutCallingTheAutoEnableCommandSetter() throws Exception {
        MethodNode apply = read("client/ClientState").methods.stream()
                .filter(method -> method.name.equals("applySettings") && method.desc.equals("(ZDZZZZZIZZ)V"))
                .findFirst().orElseThrow();
        java.util.Set<String> writes = new java.util.HashSet<>();
        int saves = 0;
        for (AbstractInsnNode instruction : apply.instructions) {
            if (instruction instanceof FieldInsnNode field && field.getOpcode() == org.objectweb.asm.Opcodes.PUTSTATIC) writes.add(field.name);
            if (instruction instanceof MethodInsnNode call) {
                assertNotEquals("setGamma", call.name);
                if (call.name.equals("save")) saves++;
            }
        }
        assertEquals(java.util.Set.of("gammaEnabled", "gammaValue", "enhancedGammaEnabled", "gammaLockEnabled",
                "nightVisionEnabled", "mapSafeMode", "outlineEnabled", "outlineColor", "outlineRgb", "noFogEnabled"), writes);
        assertEquals(1, saves);
    }

    @Test
    void openingAnEditorDoesNotApplySettingsAndSavesOnlyThroughTheCallback() throws Exception {
        ClassNode screen = read("client/config/YaclConfigScreen");
        MethodNode create = screen.methods.stream().filter(method -> method.name.equals("create")).findFirst().orElseThrow();
        for (AbstractInsnNode instruction : create.instructions) {
            if (instruction instanceof MethodInsnNode call) {
                if (call.owner.equals("com/heihun/toolkits/client/ClientState")) {
                    assertTrue(call.name.startsWith("is") || call.name.startsWith("get"), "Only read-only getters are allowed when opening");
                }
                assertFalse(call.owner.equals("com/heihun/toolkits/client/config/ClientConfigDraft") && call.name.equals("apply"));
            }
        }
        int applyCalls = 0;
        for (MethodNode method : screen.methods) {
            for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.owner.equals("com/heihun/toolkits/client/config/ClientConfigDraft")
                        && call.name.equals("apply")) {
                    assertTrue(method.name.startsWith("lambda$create$"));
                    applyCalls++;
                }
            }
        }
        assertEquals(1, applyCalls);
    }

    @Test
    void bothLanguagesContainAllScreenLabelsAndDescriptions() throws Exception {
        JsonObject english = JsonParser.parseString(text("assets/htoolkits/lang/en_us.json")).getAsJsonObject();
        JsonObject chinese = JsonParser.parseString(text("assets/htoolkits/lang/zh_cn.json")).getAsJsonObject();
        assertEquals(english.keySet(), chinese.keySet());
        for (String key : new String[]{"gamma.enabled", "gamma.value", "gamma.enhanced", "gamma.lock", "nightvision", "source.enabled",
                "display.enabled", "display.modules", "separator", "bossbar.fill", "color", "error", "map.safemode"}) {
            assertTrue(english.has("config.htoolkits." + key + ".desc"), key);
            if (!key.equals("color")) assertTrue(english.has("config.htoolkits." + key), key);
        }
    }

    @Test
    void statusPagesExposeModulesIntegrationsAndExperimentalExtensions() throws Exception {
        JsonObject english = JsonParser.parseString(text("assets/htoolkits/lang/en_us.json")).getAsJsonObject();
        JsonObject chinese = JsonParser.parseString(text("assets/htoolkits/lang/zh_cn.json")).getAsJsonObject();
        for (String key : new String[]{"modules", "integration", "extensions"}) {
            assertTrue(english.has("config.htoolkits." + key), key);
            assertTrue(english.has("config.htoolkits." + key + ".desc"), key + ".desc");
            assertTrue(chinese.has("config.htoolkits." + key), key + " zh");
            assertTrue(chinese.has("config.htoolkits." + key + ".desc"), key + ".desc zh");
        }
        for (String key : new String[]{"modules.gamma", "modules.night.vision", "modules.particle.control",
                "modules.freelook", "modules.tab.tps", "modules.xaero", "modules.antiboom", "modules.no.unicode",
                "integration.yacl", "integration.xaero", "integration.iris", "integration.oculus", "extensions.spi"}) {
            String translationKey = "config.htoolkits." + key;
            assertTrue(english.has(translationKey), key);
            assertTrue(chinese.has(translationKey), key + " zh");
            assertFalse(english.get(translationKey).getAsString().contains("%s"), key + " unresolved English placeholder");
            assertFalse(chinese.get(translationKey).getAsString().contains("%s"), key + " unresolved Chinese placeholder");
        }
        for (String state : new String[]{"discovered", "resolved", "initializing", "enabled", "disabled", "failed",
                "stopped", "available", "absent", "incompatible", "not.initialized", "not.registered", "experimental"}) {
            assertTrue(english.has("config.htoolkits.status." + state), "status." + state);
            assertTrue(chinese.has("config.htoolkits.status." + state), "status." + state + " zh");
        }
        String screen = textClass("client/config/YaclConfigScreen");
        assertTrue(screen.contains("ModuleCatalog"));
        assertTrue(screen.contains("IntegrationRuntime"));
        assertTrue(screen.contains("available"));
        assertTrue(screen.contains("status."));
        assertTrue(screen.contains("EXPERIMENTAL"));
    }

    @Test
    void gammaModeUsesTheNewDisplayNameWithoutChangingTranslationKeysOrCommandSpelling() throws Exception {
        JsonObject chinese = JsonParser.parseString(text("assets/htoolkits/lang/zh_cn.json")).getAsJsonObject();
        JsonObject english = JsonParser.parseString(text("assets/htoolkits/lang/en_us.json")).getAsJsonObject();
        assertEquals("修改配置模式", chinese.get("config.htoolkits.gamma.enhanced").getAsString());
        assertEquals("Configuration modification mode", english.get("config.htoolkits.gamma.enhanced").getAsString());
        for (JsonObject language : new JsonObject[]{chinese, english}) {
            String status = language.get("message.gamma.status").getAsString();
            assertEquals(4, status.split("%s", -1).length - 1, "Preserve the status message argument contract");
            assertTrue(language.get("message.gamma.usage").getAsString().contains("enhanced [on|off|toggle]"));
            assertTrue(language.get("config.htoolkits.gamma.enhanced.desc").getAsString().contains("options.txt"));
        }
        for (String key : new String[]{"message.gamma.status", "config.htoolkits.gamma.enhanced",
                "config.htoolkits.gamma.enhanced.desc", "config.htoolkits.gamma.lock", "config.htoolkits.gamma.lock.desc"}) {
            assertFalse(chinese.get(key).getAsString().contains("增强"));
            assertFalse(english.get(key).getAsString().toLowerCase(java.util.Locale.ROOT).contains("enhanced"));
        }
    }

    private static ClassNode read(String name) throws Exception {
        ClassNode node = new ClassNode();
        new ClassReader(resource("com/heihun/toolkits/" + name + ".class")).accept(node, 0);
        return node;
    }

    private static String textClass(String name) throws Exception {
        return new String(resource("com/heihun/toolkits/" + name + ".class"), StandardCharsets.ISO_8859_1);
    }

    private static String text(String name) throws Exception { return new String(resource(name), StandardCharsets.UTF_8); }
    private static byte[] resource(String name) throws Exception {
        try (InputStream input = YaclWiringTest.class.getClassLoader().getResourceAsStream(name)) {
            assertNotNull(input, name);
            return input.readAllBytes();
        }
    }
}

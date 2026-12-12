package com.heihun.toolkits;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/** Static identity/configuration checks; never loads the mod or starts Minecraft. */
class ModIdentityTest {
    @Test
    void compiledEntryPointUsesTheNewModId() throws Exception {
        ClassNode entry = entryPoint();
        assertTrue(entry.fields.stream().anyMatch(field -> field.name.equals("MOD_ID")
                && "htoolkits".equals(field.value)));
        assertTrue(entry.visibleAnnotations.stream().anyMatch(annotation ->
                annotation.desc.equals("Lnet/minecraftforge/fml/common/Mod;")
                        && annotation.values.equals(java.util.List.of("value", "htoolkits"))));
    }

    @Test
    void metadataAndDependenciesUseTheNewIdentity() throws Exception {
        String metadata = text("META-INF/mods.toml");
        assertTrue(metadata.contains("modId=\"htoolkits\""));
        assertTrue(metadata.contains("displayName=\"HToolKits\""));
        assertTrue(metadata.contains("[[dependencies.htoolkits]]"));
        assertFalse(metadata.contains("modId=\"gamma\""));
        assertFalse(metadata.contains("[[dependencies.gamma]]"));
    }

    @Test
    void configRegistrationExplicitlyKeepsTheExistingGammaFile() throws Exception {
        MethodNode constructor = entryPoint().methods.stream()
                .filter(method -> method.name.equals("<init>"))
                .findFirst().orElseThrow();
        int registrations = 0;
        for (AbstractInsnNode instruction : constructor.instructions) {
            if (!(instruction instanceof MethodInsnNode call)
                    || !call.name.equals("registerConfig")) continue;
            Type[] arguments = Type.getArgumentTypes(call.desc);
            assertEquals(3, arguments.length, "Use the overload with an explicit configuration filename.");
            assertEquals("Ljava/lang/String;", arguments[2].getDescriptor());
            LdcInsnNode filename = assertInstanceOf(LdcInsnNode.class, call.getPrevious());
            assertEquals("gamma-client.toml", filename.cst);
            registrations++;
        }
        assertEquals(1, registrations);
    }

    @Test
    void mixinConfigAndTranslationsUseTheNewResourceNamespaceButKeepBindingKeys() throws Exception {
        assertTrue(text("htoolkits.mixins.json").contains("\"refmap\": \"htoolkits.refmap.json\""));
        // MixinGradle adds the generated refmap only when packaging the JAR, not to the test classpath.
        // Its contents must be verified in the release archive rather than loaded as a test resource.
        assertNull(getClass().getClassLoader().getResource("gamma.mixins.json"));
        assertNull(getClass().getClassLoader().getResource("gamma.refmap.json"));
        for (String language : new String[]{"en_us", "zh_cn"}) {
            String translations = text("assets/htoolkits/lang/" + language + ".json");
            assertTrue(translations.contains("\"key.categories.gamma\": \"HToolKits"));
            assertTrue(translations.contains("\"key.gamma.toggle_gamma\""));
            assertTrue(translations.contains("\"key.gamma.toggle_nightvision\""));
            assertTrue(translations.contains("\"message.gamma.status\""));
        }
    }

    private static ClassNode entryPoint() throws Exception {
        try (InputStream input = resource("com/heihun/toolkits/GammaMod.class")) {
            ClassNode entry = new ClassNode();
            new ClassReader(input).accept(entry, 0);
            return entry;
        }
    }

    private static String text(String path) throws Exception {
        try (InputStream input = resource(path)) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static InputStream resource(String path) {
        InputStream input = ModIdentityTest.class.getClassLoader().getResourceAsStream(path);
        assertNotNull(input, path);
        return input;
    }
}

package com.heihun.toolkits.particles;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

/** Bytecode-only link audit. Never initializes Minecraft, registries, an event bus or Mixin. */
class EffectParticleWiringTest {
    private static byte[] bytes(String entry) throws Exception {
        try (InputStream input = EffectParticleWiringTest.class.getClassLoader().getResourceAsStream(entry)) {
            if (input != null) return input.readAllBytes();
        }
        String archive = System.getProperty("htoolkits.particles.nativeJar");
        assertNotNull(archive, entry);
        try (JarFile jar = new JarFile(archive)) {
            assertNotNull(jar.getJarEntry(entry), entry);
            try (InputStream input = jar.getInputStream(jar.getJarEntry(entry))) { return input.readAllBytes(); }
        }
    }
    private static ClassNode read(String type) throws Exception {
        ClassNode node = new ClassNode();
        new ClassReader(bytes(type + ".class")).accept(node, 0);
        return node;
    }
    private static boolean calls(ClassNode node, String owner, String name) {
        for (MethodNode method : node.methods) for (AbstractInsnNode instruction : method.instructions)
            if (instruction instanceof MethodInsnNode call && call.owner.equals(owner) && call.name.equals(name)) return true;
        return false;
    }

    @Test void redirectMatchesBothNativeMetadataReadsAndShadowFields() throws Exception {
        ClassNode nativeType = read("net/minecraft/world/entity/LivingEntity");
        ClassNode mixin = read("com/heihun/toolkits/mixin/client/EffectParticlesMixin");
        MethodNode tick = nativeType.methods.stream().filter(method -> method.name.equals("tickEffects") && method.desc.equals("()V"))
                .findFirst().orElseThrow();
        int reads = 0;
        Set<String> fields = new HashSet<>();
        for (AbstractInsnNode instruction : tick.instructions) {
            if (instruction instanceof MethodInsnNode call && call.owner.equals("net/minecraft/network/syncher/SynchedEntityData")
                    && call.name.equals("get") && call.desc.equals("(Lnet/minecraft/network/syncher/EntityDataAccessor;)Ljava/lang/Object;")) {
                reads++;
                AbstractInsnNode previous = instruction.getPrevious();
                while (previous != null && previous.getOpcode() < 0) previous = previous.getPrevious();
                fields.add(assertInstanceOf(FieldInsnNode.class, previous).name);
            }
        }
        assertEquals(2, reads);
        for (FieldNode field : mixin.fields) {
            assertTrue(fields.contains(field.name), field.name);
            assertTrue(nativeType.fields.stream().anyMatch(nativeField -> nativeField.name.equals(field.name) && nativeField.desc.equals(field.desc)));
        }
        MethodNode redirect = mixin.methods.stream().filter(method -> method.name.equals("htoolkits$particleMetadata")).findFirst().orElseThrow();
        assertEquals("(Lnet/minecraft/network/syncher/SynchedEntityData;Lnet/minecraft/network/syncher/EntityDataAccessor;)Ljava/lang/Object;", redirect.desc);
        AnnotationNode annotation = redirect.visibleAnnotations.stream().filter(value -> value.desc.endsWith("/Redirect;")).findFirst().orElseThrow();
        int methodIndex = annotation.values.indexOf("method");
        assertTrue(methodIndex >= 0 && methodIndex + 1 < annotation.values.size());
        assertEquals(java.util.List.of("tickEffects"), annotation.values.get(methodIndex + 1));
        assertTrue(calls(mixin, "com/heihun/toolkits/client/particles/EffectParticlesClient", "remaining"));
    }

    @Test void frontendGuardsClientAndPlayerIdentityWithoutMutatingEffectsOrMetadata() throws Exception {
        ClassNode frontend = read("com/heihun/toolkits/client/particles/EffectParticlesClient");
        MethodNode remaining = frontend.methods.stream().filter(method -> method.name.equals("remaining")).findFirst().orElseThrow();
        assertTrue(calls(frontend, "com/heihun/toolkits/module/BuiltinModuleRuntime", "isEnabled"),
                "A disabled Particle Control module must preserve native metadata.");
        assertTrue(java.util.Arrays.stream(remaining.instructions.toArray()).anyMatch(instruction -> instruction.getOpcode() == Opcodes.IF_ACMPEQ
                || instruction.getOpcode() == Opcodes.IF_ACMPNE));
        assertTrue(java.util.Arrays.stream(remaining.instructions.toArray()).anyMatch(instruction -> instruction instanceof FieldInsnNode field
                && field.name.equals("isClientSide")));
        for (ClassNode node : new ClassNode[]{frontend, read("com/heihun/toolkits/mixin/client/EffectParticlesMixin")}) {
            for (MethodNode method : node.methods) for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call) {
                    assertFalse(call.owner.equals("net/minecraft/network/syncher/SynchedEntityData") && !call.name.equals("get"));
                    assertFalse(call.name.equals("removeEffect") || call.name.equals("removeAllEffects") || call.name.equals("addEffect"));
                }
                assertFalse(instruction instanceof FieldInsnNode field && instruction.getOpcode() == Opcodes.PUTFIELD
                        && field.owner.startsWith("net/minecraft/"));
            }
        }
    }

    @Test void registryDiscoveryAndValidationAreDynamicIncludingHolderVersion() throws Exception {
        ClassNode registry = read("com/heihun/toolkits/client/particles/EffectRegistry");
        for (String method : new String[]{"keySet", "getKey", "containsKey"})
            assertTrue(registry.methods.stream().flatMap(value -> java.util.Arrays.stream(value.instructions.toArray()))
                    .anyMatch(instruction -> instruction instanceof MethodInsnNode call && call.name.equals(method)), method);
        String constants = new String(bytes(registry.name + ".class"), StandardCharsets.ISO_8859_1);
        assertFalse(constants.contains("MobEffects"));
        ClassNode mixin = read("com/heihun/toolkits/mixin/client/EffectParticlesMixin");
        if (mixin.fields.stream().anyMatch(field -> field.name.equals("DATA_EFFECT_PARTICLES"))) {
            assertTrue(calls(registry, "net/minecraft/core/Holder", "value"));
            assertTrue(calls(mixin, "net/minecraft/world/effect/MobEffectInstance", "getParticleOptions"));
        } else {
            assertTrue(calls(mixin, "net/minecraft/world/item/alchemy/PotionUtils", "getColor"));
        }
    }

    @Test void mixinIsClientOnlyAndTheUiUsesADetachedRegistryDrivenDraft() throws Exception {
        boolean neo = System.getProperty("htoolkits.particles.nativeJar") != null;
        String config = new String(bytes(neo ? "htoolkits.neoforge.mixins.json" : "htoolkits.mixins.json"), StandardCharsets.UTF_8);
        assertTrue(config.indexOf("\"EffectParticlesMixin\"") > config.indexOf("\"client\""));
        ClassNode screen = read("com/heihun/toolkits/client/config/YaclConfigScreen");
        assertTrue(calls(screen, "com/heihun/toolkits/client/particles/EffectRegistry", "ids"));
        assertTrue(calls(screen, "com/heihun/toolkits/particles/EffectParticleSettings$Draft", "<init>"));
        int saves = 0;
        for (MethodNode method : screen.methods) for (AbstractInsnNode instruction : method.instructions) {
            if (instruction instanceof MethodInsnNode call && call.owner.equals("com/heihun/toolkits/client/particles/EffectParticlesClient")
                    && call.name.equals("configure")) {
                assertTrue(method.name.startsWith("lambda$create$")); saves++;
            }
        }
        assertEquals(1, saves);
        for (String language : new String[]{"en_us", "zh_cn"}) {
            String text = new String(bytes("assets/htoolkits/lang/" + language + ".json"), StandardCharsets.UTF_8);
            assertTrue(text.contains("config.htoolkits.particles.effect.desc"));
            assertTrue(text.contains("config.htoolkits.particles.enabled.desc"));
        }
    }
}

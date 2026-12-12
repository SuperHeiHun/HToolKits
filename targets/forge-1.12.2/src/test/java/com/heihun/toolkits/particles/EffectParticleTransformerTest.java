package com.heihun.toolkits.particles;

import com.heihun.toolkits.legacy.core.EffectParticleTransformer;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import static org.junit.Assert.*;

public class EffectParticleTransformerTest {
    private static byte[] resource(String name) throws Exception {
        try (InputStream input = EffectParticleTransformerTest.class.getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
            assertNotNull(name, input); return EffectParticleNativeAudit.read(input);
        }
    }
    @Test public void ignoresOtherClassesAndNull() {
        EffectParticleTransformer transformer = new EffectParticleTransformer(); byte[] bytes = {1, 2, 3};
        assertSame(bytes, transformer.transform("other", "other", bytes));
        assertNull(transformer.transform(EffectParticleNativeAudit.TARGET, EffectParticleNativeAudit.TARGET, null));
    }
    @Test public void actualLivingEntityRetainsStructureAndVerifies() throws Exception {
        EffectParticleNativeAudit.check(resource(EffectParticleNativeAudit.TARGET));
    }
    @Test public void supportsSrgNamesWithoutChangingEffectTicking() throws Exception {
        ClassNode node = EffectParticleNativeAudit.parse(resource(EffectParticleNativeAudit.TARGET));
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry; method.name = srg(method.name);
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof FieldInsnNode) ((FieldInsnNode) instruction).name = srg(((FieldInsnNode) instruction).name);
                if (instruction instanceof MethodInsnNode) ((MethodInsnNode) instruction).name = srg(((MethodInsnNode) instruction).name);
            }
        }
        for (Object entry : node.fields) ((FieldNode) entry).name = srg(((FieldNode) entry).name);
        ClassWriter writer = new ClassWriter(0); node.accept(writer); EffectParticleNativeAudit.check(writer.toByteArray());
    }
    @Test(expected = IllegalStateException.class) public void refusesAnUnknownMetadataLayout() throws Exception {
        ClassNode node = EffectParticleNativeAudit.parse(resource(EffectParticleNativeAudit.TARGET));
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof FieldInsnNode && ((FieldInsnNode) instruction).name.equals("POTION_EFFECTS"))
                    ((FieldInsnNode) instruction).name = "changedParticleField";
            }
        }
        ClassWriter writer = new ClassWriter(0); node.accept(writer);
        new EffectParticleTransformer().transform(EffectParticleNativeAudit.TARGET, EffectParticleNativeAudit.TARGET, writer.toByteArray());
    }
    @Test public void frontendUsesRegistryAndClientIdentityWithoutMutations() throws Exception {
        byte[] bytes = resource("com.heihun.toolkits.legacy.particles.LegacyEffectParticles");
        String constants = new String(bytes, StandardCharsets.ISO_8859_1);
        assertTrue(constants.contains("ForgeRegistries"));
        assertTrue(constants.contains("getKeys"));
        assertTrue(constants.contains("getKey"));
        assertTrue(constants.contains("containsKey"));
        assertFalse(constants.contains("MobEffects"));
        ClassNode node = EffectParticleNativeAudit.parse(bytes);
        boolean identity = false, client = false;
        for (Object entry : node.methods) for (AbstractInsnNode instruction : ((MethodNode) entry).instructions.toArray()) {
            if (instruction.getOpcode() == Opcodes.IF_ACMPEQ || instruction.getOpcode() == Opcodes.IF_ACMPNE) identity = true;
            if (instruction instanceof FieldInsnNode) {
                FieldInsnNode field = (FieldInsnNode) instruction;
                if (field.name.equals("isRemote")) client = true;
                assertFalse(instruction.getOpcode() == Opcodes.PUTFIELD && field.owner.startsWith("net/minecraft/"));
            }
            if (instruction instanceof MethodInsnNode) {
                String name = ((MethodInsnNode) instruction).name;
                assertFalse(name.equals("removePotionEffect") || name.equals("clearActivePotions") || name.equals("addPotionEffect"));
            }
        }
        assertTrue(identity); assertTrue(client);
    }
    private static String srg(String name) {
        if (name.equals("updatePotionEffects")) return "func_70679_bo";
        if (name.equals("POTION_EFFECTS")) return "field_184633_f";
        if (name.equals("HIDE_PARTICLES")) return "field_184634_g";
        if (name.equals("get")) return "func_187225_a";
        return name;
    }
}

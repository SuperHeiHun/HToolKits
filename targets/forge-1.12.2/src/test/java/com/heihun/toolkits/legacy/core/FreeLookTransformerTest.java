package com.heihun.toolkits.legacy.core;

import java.io.InputStream;
import org.junit.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.*;
import static org.junit.Assert.*;

public class FreeLookTransformerTest {
    private static final String RENDERER = "net.minecraft.client.renderer.EntityRenderer";
    private static final String MC = "net.minecraft.client.Minecraft";
    private static byte[] resource(String name) throws Exception {
        try (InputStream input = FreeLookTransformerTest.class.getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
            assertNotNull(input); return FreeLookNativeAudit.read(input);
        }
    }
    @Test public void ignoresUnrelatedAndAbsentClasses() {
        FreeLookTransformer transformer = new FreeLookTransformer(); byte[] bytes = {1, 2, 3};
        assertSame(bytes, transformer.transform("other", "other", bytes)); assertNull(transformer.transform(RENDERER, RENDERER, null));
    }
    @Test public void actualRendererIsStructurallyUnchangedAndVerifies() throws Exception { FreeLookNativeAudit.check(RENDERER, resource(RENDERER)); }
    @Test public void actualMinecraftPreservesStructureAndVerifies() throws Exception { FreeLookNativeAudit.check(MC, resource(MC)); }
    @Test public void supportsSrgAliasesIncludingBothSmoothMouseBranches() throws Exception {
        for (String name : new String[]{RENDERER, MC}) {
            ClassNode node = FreeLookNativeAudit.parse(resource(name));
            for (Object entry : node.methods) {
                MethodNode method = (MethodNode) entry; method.name = srg(method.name);
                for (AbstractInsnNode instruction : method.instructions.toArray()) {
                    if (instruction instanceof MethodInsnNode) ((MethodInsnNode) instruction).name = srg(((MethodInsnNode) instruction).name);
                    if (instruction instanceof FieldInsnNode) ((FieldInsnNode) instruction).name = srg(((FieldInsnNode) instruction).name);
                }
            }
            for (Object entry : node.fields) ((FieldNode) entry).name = srg(((FieldNode) entry).name);
            ClassWriter writer = new ClassWriter(0); node.accept(writer); FreeLookNativeAudit.check(name, writer.toByteArray());
        }
    }
    @Test(expected = IllegalStateException.class) public void refusesUnknownLayoutRatherThanEnablingPartialCameraCapture() throws Exception {
        ClassNode node = FreeLookNativeAudit.parse(resource(RENDERER));
        for (Object entry : node.methods) if ("orientCamera".equals(((MethodNode) entry).name)) ((MethodNode) entry).name = "changedCameraLayout";
        ClassWriter writer = new ClassWriter(0); node.accept(writer); new FreeLookTransformer().transform(RENDERER, RENDERER, writer.toByteArray());
    }
    private static String srg(String value) {
        String[] mcp = {"orientCamera", "updateCameraAndRender", "turn", "rayTraceBlocks", "rotationYaw", "prevRotationYaw", "rotationPitch", "prevRotationPitch", "thirdPersonDistancePrev", "thirdPersonView"};
        String[] srg = {"func_78467_g", "func_181560_a", "func_70082_c", "func_72933_a", "field_70177_z", "field_70126_B", "field_70125_A", "field_70127_C", "field_78491_C", "field_74320_O"};
        for (int i = 0; i < mcp.length; i++) if (mcp[i].equals(value)) return srg[i]; return value;
    }
}

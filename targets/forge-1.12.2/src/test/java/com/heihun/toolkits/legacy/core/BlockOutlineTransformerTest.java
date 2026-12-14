package com.heihun.toolkits.legacy.core;

import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.BasicVerifier;

import java.io.InputStream;

import static org.junit.Assert.*;

public class BlockOutlineTransformerTest {
    @Test public void replacesOnlyTheSelectionCallOnce() throws Exception {
        String renderer = "net.minecraft.client.renderer.RenderGlobal";
        byte[] original;
        try (InputStream in = getClass().getResourceAsStream("/net/minecraft/client/renderer/RenderGlobal.class")) {
            original = com.google.common.io.ByteStreams.toByteArray(in);
        }
        LegacyTransformer transformer = new LegacyTransformer();
        byte[] result = transformer.transform(renderer, renderer, original);
        assertSame(result, transformer.transform(renderer, renderer, result));
        ClassNode node = new ClassNode();
        new ClassReader(result).accept(node, 0);
        int hooks = 0;
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            for (Object instruction : method.instructions.toArray()) {
                if (!(instruction instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (!call.name.equals("drawBlockOutline")) continue;
                assertEquals("drawSelectionBox", method.name);
                assertEquals("com/heihun/toolkits/legacy/LegacyState", call.owner);
                assertEquals("(Lnet/minecraft/util/math/AxisAlignedBB;FFFF)V", call.desc);
                new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
                hooks++;
            }
        }
        assertEquals(1, hooks);
    }
}

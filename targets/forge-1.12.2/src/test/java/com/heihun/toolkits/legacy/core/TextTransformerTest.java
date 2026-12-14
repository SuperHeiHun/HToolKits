package com.heihun.toolkits.legacy.core;

import com.google.common.io.ByteStreams;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.BasicVerifier;
import static org.junit.Assert.*;

public class TextTransformerTest {
    @Test public void checksDisplayHooksAgainstNativeGuiClasses() throws Exception {
        Set<String> hooks = new HashSet<>();
        for (String type : new String[]{"GuiIngame", "GuiNewChat"}) {
            String name = "net.minecraft.client.gui." + type;
            ClassNode node = new ClassNode();
            try (InputStream in = getClass().getResourceAsStream("/" + name.replace('.', '/') + ".class")) {
                byte[] result = new LegacyTransformer().transform(name, name, ByteStreams.toByteArray(in));
                new ClassReader(result).accept(node, ClassReader.EXPAND_FRAMES);
            }
            for (Object entry : node.methods) {
                MethodNode method = (MethodNode) entry;
                for (Object insn : method.instructions.toArray()) {
                    if (!(insn instanceof MethodInsnNode)) continue;
                    MethodInsnNode call = (MethodInsnNode) insn;
                    if (!call.owner.equals("com/heihun/toolkits/legacy/LegacyState")) continue;
                    assertTrue(hooks.add(call.name));
                    new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
                }
            }
        }
        assertEquals(new HashSet<>(java.util.Arrays.asList("filterTitle", "filterSubtitle", "blockOverlay", "blockChat")), hooks);
    }
}

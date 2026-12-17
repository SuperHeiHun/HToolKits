package com.heihun.toolkits.legacy.core;

import com.google.common.io.ByteStreams;
import java.io.InputStream;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import static org.junit.Assert.*;

public class StatsSearchTransformerTest {
    @Test public void filtersNativeRowsWithoutWritingGlobalStatistics() throws Exception {
        for (String suffix : new String[]{"StatsGeneral", "Stats", "StatsMobsList"}) {
            String name = "net.minecraft.client.gui.achievement.GuiStats$" + suffix;
            ClassNode node = new ClassNode();
            try (InputStream input = getClass().getResourceAsStream("/" + name.replace('.', '/') + ".class")) {
                assertNotNull(input);
                new ClassReader(new LegacyTransformer().transform(name, name, ByteStreams.toByteArray(input)))
                        .accept(node, ClassReader.EXPAND_FRAMES);
            }
            int hooks = 0;
            for (Object raw : node.methods) {
                MethodNode method = (MethodNode) raw;
                for (Object instruction : method.instructions.toArray()) {
                    if (!(instruction instanceof MethodInsnNode)) continue;
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (!call.owner.equals("com/heihun/toolkits/legacy/LegacyStatsSearch")) continue;
                    hooks++;
                    assertEquals("filter", call.name);
                    assertNotEquals("<init>", method.name);
                    new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
                }
            }
            assertTrue(suffix, hooks >= 2);
        }
    }
}

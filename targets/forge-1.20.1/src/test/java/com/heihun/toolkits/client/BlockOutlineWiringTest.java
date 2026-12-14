package com.heihun.toolkits.client;

import java.io.InputStream;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

import static org.junit.jupiter.api.Assertions.*;

class BlockOutlineWiringTest {
    @Test void outlineDoesNotRequireSyntheticArgsClasses() throws Exception {
        ClassNode mixin = new ClassNode();
        try (InputStream in = getClass().getResourceAsStream("/com/heihun/toolkits/mixin/client/BlockOutlineMixin.class")) {
            new ClassReader(in).accept(mixin, 0);
        }
        var channels = new java.util.HashSet<Integer>();
        for (var method : mixin.methods) {
            assertFalse(method.desc.contains("/invoke/arg/Args;"));
            if (method.visibleAnnotations == null) continue;
            for (var annotation : method.visibleAnnotations) {
                assertFalse(annotation.desc.endsWith("/ModifyArgs;"));
                if (!annotation.desc.endsWith("/ModifyArg;")) continue;
                assertEquals("(F)F", method.desc);
                channels.add((Integer) annotation.values.get(annotation.values.indexOf("index") + 1));
            }
        }
        assertEquals(java.util.Set.of(6, 7, 8, 9), channels);
    }

    @Test void nativeSelectionHasOneMatchingShapeCall() throws Exception {
        String path = "net/minecraft/client/renderer/LevelRenderer.class";
        String archive = System.getProperty("htoolkits.outline.nativeJar");
        ClassNode renderer = new ClassNode();
        try (JarFile jar = archive == null ? null : new JarFile(archive);
             InputStream in = jar == null ? getClass().getClassLoader().getResourceAsStream(path)
                     : jar.getInputStream(jar.getJarEntry(path))) {
            new ClassReader(in).accept(renderer, 0);
        }
        int matches = 0;
        for (var method : renderer.methods) {
            if (!method.name.equals("renderHitOutline")) continue;
            for (var instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.owner.equals(renderer.name)
                        && call.name.equals("renderShape") && call.desc.endsWith("VoxelShape;DDDFFFF)V")) matches++;
            }
        }
        assertEquals(1, matches);
    }
}

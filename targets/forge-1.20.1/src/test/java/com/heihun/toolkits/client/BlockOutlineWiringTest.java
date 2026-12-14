package com.heihun.toolkits.client;

import java.io.InputStream;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

import static org.junit.jupiter.api.Assertions.*;

class BlockOutlineWiringTest {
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

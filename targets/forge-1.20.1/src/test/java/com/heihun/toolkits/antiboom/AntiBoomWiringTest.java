package com.heihun.toolkits.antiboom;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Wiring only: reads our own compiled classes; no Minecraft classes are loaded. */
class AntiBoomWiringTest {
    @Test
    void serverListenersCommandsAndFireworkAreWired() throws Exception {
        byte[] server = resource("com/heihun/toolkits/antiboom/AntiBoomServer");
        String references = new String(server, StandardCharsets.ISO_8859_1);
        for (String expected : new String[]{
                "net/minecraftforge/event/level/ExplosionEvent$Start",
                "net/minecraftforge/event/level/ExplosionEvent$Detonate",
                "net/minecraftforge/event/entity/EntityMobGriefingEvent",
                "net/minecraftforge/event/entity/living/LivingHurtEvent",
                "net/minecraftforge/event/RegisterCommandsEvent",
                "net/minecraft/world/entity/projectile/FireworkRocketEntity",
                "net/minecraft/world/entity/decoration/HangingEntity",
                "htoolkits_antiboom_ghast"}) {
            assertTrue(references.contains(expected), "Missing reference: " + expected);
        }
        ClassNode node = read("com/heihun/toolkits/antiboom/AntiBoomServer");
        assertTrue(calls(node, "init", "load"));
        // The detonate handler filters entities inside a lambda synthetic method.
        assertTrue(callsAnywhere(node, "explosionProtected"));
        assertTrue(callsAnywhere(node, "filterAttachedSupportBlocks"));
    }

    @Test
    void modConstructorLoadsTheConfig() throws Exception {
        ClassNode mod = read("com/heihun/toolkits/GammaMod");
        assertTrue(calls(mod, "<init>", "initialize"));
        ClassNode bootstrap = read("com/heihun/toolkits/CommonModuleBootstrap");
        assertTrue(calls(bootstrap, "initialize", "<init>"));
    }

    private static byte[] resource(String name) throws Exception {
        InputStream input = AntiBoomWiringTest.class.getClassLoader().getResourceAsStream(name + ".class");
        assertTrue(input != null, name);
        byte[] bytes = new byte[input.available()];
        int read = 0;
        while (read < bytes.length) {
            int chunk = input.read(bytes, read, bytes.length - read);
            if (chunk < 0) break;
            read += chunk;
        }
        input.close();
        return bytes;
    }

    private static ClassNode read(String name) throws Exception {
        ClassNode node = new ClassNode();
        new ClassReader(resource(name)).accept(node, 0);
        return node;
    }

    private static boolean calls(ClassNode node, String from, String target) {
        for (Object entry : node.methods) {
            org.objectweb.asm.tree.MethodNode method = (org.objectweb.asm.tree.MethodNode) entry;
            if (!method.name.equals(from)) continue;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode && ((MethodInsnNode) instruction).name.equals(target)) return true;
            }
        }
        return false;
    }

    private static boolean callsAnywhere(ClassNode node, String target) {
        for (Object entry : node.methods) {
            org.objectweb.asm.tree.MethodNode method = (org.objectweb.asm.tree.MethodNode) entry;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode && ((MethodInsnNode) instruction).name.equals(target)) return true;
            }
        }
        return false;
    }
}

package com.heihun.toolkits.antiboom;

import com.heihun.toolkits.legacy.antiboom.AntiBoomTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

import java.io.InputStream;
import java.util.jar.JarFile;

/**
 * Explicit SRG-jar audit: transforms the real runtime Explosion class (SRG
 * names) and checks the Forge mob-griefing gating the dragon/wither protection
 * relies on. Reads class bytes only; never loads or starts Minecraft.
 */
public final class AntiBoomNativeAudit {
    private AntiBoomNativeAudit() {}

    public static void main(String[] args) throws Exception {
        if (args.length == 0) throw new IllegalArgumentException("Pass the Forge 1.12.2 SRG jar path");
        try (JarFile jar = new JarFile(args[0])) {
            byte[] explosion = read(jar, "net/minecraft/world/Explosion.class");
            byte[] transformed = new AntiBoomTransformer().transform(
                    "net.minecraft.world.Explosion", "net.minecraft.world.Explosion", explosion);
            ClassNode node = parse(transformed);
            check(node, "preExplosionA", 1);
            check(node, "filterEntities", 1);
            check(node, "preExplosionB", 1);
            AntiBoomTransformerTest.verifyAll(node);
            byte[] twice = new AntiBoomTransformer().transform(
                    "net.minecraft.world.Explosion", "net.minecraft.world.Explosion", transformed);
            if (twice != transformed) throw new AssertionError("SRG transform not idempotent");

            ClassNode wither = parse(read(jar, "net/minecraft/entity/boss/EntityWither.class"));
            requireReferencesMobGriefing(wither, "EntityWither.onLivingUpdate");
            ClassNode dragon = parse(read(jar, "net/minecraft/entity/boss/EntityDragon.class"));
            requireReferencesMobGriefing(dragon, "EntityDragon.destroyBlocksInAABB");
        }
        System.out.println("PASS AntiBoom SRG audit: 3 hooks, BasicVerifier, idempotent, mob-griefing gating present");
    }

    private static void requireReferencesMobGriefing(ClassNode node, String label) {
        for (Object entry : node.methods) {
            ClassNode owner = node;
            for (AbstractInsnNode instruction : ((org.objectweb.asm.tree.MethodNode) entry).instructions.toArray()) {
                if (instruction instanceof MethodInsnNode
                        && ((MethodInsnNode) instruction).name.contains("getMobGriefingEvent")) return;
            }
        }
        throw new AssertionError("Forge patch missing (mob griefing event) in " + label);
    }

    private static void check(ClassNode node, String hookName, int expected) {
        int count = 0;
        for (Object entry : node.methods) {
            for (AbstractInsnNode instruction : ((org.objectweb.asm.tree.MethodNode) entry).instructions.toArray()) {
                if (instruction instanceof MethodInsnNode && AntiBoomTransformer.HOOK.equals(((MethodInsnNode) instruction).owner)
                        && hookName.equals(((MethodInsnNode) instruction).name)) count++;
            }
        }
        if (count != expected) throw new AssertionError(hookName + " hooks=" + count);
    }

    private static byte[] read(JarFile jar, String name) throws Exception {
        InputStream input = jar.getInputStream(jar.getJarEntry(name));
        if (input == null) throw new AssertionError("Missing " + name);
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

    private static ClassNode parse(byte[] bytes) {
        ClassNode node = new ClassNode(Opcodes.ASM5);
        new ClassReader(bytes).accept(node, 0);
        return node;
    }
}

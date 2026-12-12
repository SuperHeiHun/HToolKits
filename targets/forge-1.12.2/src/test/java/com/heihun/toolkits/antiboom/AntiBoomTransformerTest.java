package com.heihun.toolkits.antiboom;

import com.heihun.toolkits.legacy.antiboom.AntiBoomTransformer;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.BasicVerifier;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** Transforms the real dev-jar Explosion class; never loads Minecraft. */
public class AntiBoomTransformerTest {
    private static final String HOOK = "com/heihun/toolkits/legacy/antiboom/AntiBoomHook";

    @Test
    public void explosionReceivesThreeHooksAndKeepsStructure() throws Exception {
        byte[] original = resource("net/minecraft/world/Explosion.class");
        ClassNode before = parse(original);
        byte[] transformed = new AntiBoomTransformer().transform(EXPLOSION, EXPLOSION, original);
        ClassNode after = parse(transformed);
        assertEquals(before.fields.size(), after.fields.size());
        assertEquals(before.methods.size(), after.methods.size());
        assertEquals(1, hookCount(after, "preExplosionA"));
        assertEquals(1, hookCount(after, "filterEntities"));
        assertEquals(1, hookCount(after, "preExplosionB"));
        verifyAll(after);
    }

    @Test
    public void transformationIsIdempotent() throws Exception {
        byte[] original = resource("net/minecraft/world/Explosion.class");
        AntiBoomTransformer transformer = new AntiBoomTransformer();
        byte[] once = transformer.transform(EXPLOSION, EXPLOSION, original);
        byte[] twice = transformer.transform(EXPLOSION, EXPLOSION, once);
        assertTrue(twice == once);
    }

    @Test
    public void nonExplosionClassesPassThrough() throws Exception {
        byte[] bytes = {1, 2, 3};
        assertTrue(new AntiBoomTransformer().transform("other.Class", "other.Class", bytes) == bytes);
    }

    /** The SRG constants must match this build's MCP→SRG mapping used at runtime. */
    @Test
    public void srgConstantsMatchTheBuildMapping() throws Exception {
        Path mapping = Paths.get("build", "createMcpToSrg", "output.tsrg");
        assertTrue("Run createMcpToSrg first", Files.isRegularFile(mapping));
        String text = new String(Files.readAllBytes(mapping), "UTF-8");
        for (String expected : new String[]{
                "doExplosionA ()V func_77278_a",
                "doExplosionB (Z)V func_77279_a",
                "affectedBlockPositions field_77281_g",
                "world field_77287_j",
                "x field_77284_b",
                "y field_77285_c",
                "z field_77282_d",
                "exploder field_77283_e",
                "getEntitiesWithinAABBExcludingEntity (Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/AxisAlignedBB;)Ljava/util/List; func_72839_b"}) {
            assertTrue("Missing SRG mapping: " + expected, text.contains(expected));
        }
    }

    private static final String EXPLOSION = "net.minecraft.world.Explosion";

    private static byte[] resource(String name) throws Exception {
        InputStream input = AntiBoomTransformerTest.class.getClassLoader().getResourceAsStream(name);
        assertNotNull(name, input);
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = input.read(chunk)) >= 0) buffer.write(chunk, 0, read);
        input.close();
        return buffer.toByteArray();
    }

    private static ClassNode parse(byte[] bytes) throws Exception {
        ClassNode node = new ClassNode(Opcodes.ASM5);
        new ClassReader(bytes).accept(node, 0);
        return node;
    }

    private static int hookCount(ClassNode node, String hookName) {
        int count = 0;
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode && HOOK.equals(((MethodInsnNode) instruction).owner)
                        && hookName.equals(((MethodInsnNode) instruction).name)) count++;
            }
        }
        return count;
    }

    static void verifyAll(ClassNode node) throws Exception {
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
        }
    }
}

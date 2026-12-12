package com.heihun.toolkits.legacy.core;

import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.BasicVerifier;

/** Byte-array-only audit of MCP or native Forge SRG classes. Never defines/initializes Minecraft classes. */
public final class FreeLookNativeAudit {
    private static final String HOOK = "com/heihun/toolkits/legacy/freelook/LegacyFreeLook";
    private FreeLookNativeAudit() {}
    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Pass the actual 1.12.2 Forge SRG JAR");
        try (JarFile jar = new JarFile(args[0])) {
            for (String name : new String[]{"net.minecraft.client.renderer.EntityRenderer", "net.minecraft.client.Minecraft"}) {
                try (java.io.InputStream in = jar.getInputStream(jar.getJarEntry(name.replace('.', '/') + ".class"))) {
                    check(name, read(in)); System.out.println("PASS FreeLook native SRG bytecode: " + name);
                }
            }
        }
    }
    static byte[] read(java.io.InputStream in) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[4096]; int count; while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
        return out.toByteArray();
    }
    static byte[] check(String name, byte[] bytes) throws Exception {
        FreeLookTransformer transformer = new FreeLookTransformer();
        byte[] patched = transformer.transform(name, name, bytes);
        ClassNode before = parse(bytes), after = parse(patched);
        if (!shape(before).equals(shape(after))) throw new AssertionError("Changed class structure");
        int turn = 0, ray = 0, perspective = 0;
        for (Object entry : after.methods) {
            MethodNode method = (MethodNode) entry; boolean modified = false;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode && HOOK.equals(((MethodInsnNode) instruction).owner)) {
                    modified = true; String hook = ((MethodInsnNode) instruction).name;
                    if ("turn".equals(hook)) turn++;
                    if ("cameraRayTrace".equals(hook)) ray++;
                    if ("perspective".equals(hook)) perspective++;
                }
            }
            if (modified) new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name, method);
        }
        if (name.endsWith("EntityRenderer") ? turn != 2 || ray != 1 : perspective != 2) throw new AssertionError("Wrong callback counts");
        if (transformer.transform(name, name, patched) != patched) throw new AssertionError("Duplicate transform");
        return patched;
    }
    static ClassNode parse(byte[] bytes) { ClassNode node = new ClassNode(Opcodes.ASM5); new ClassReader(bytes).accept(node, 0); return node; }
    private static List<String> shape(ClassNode node) {
        List<String> result = new ArrayList<>(); result.add(node.name + ":" + node.superName + ":" + node.interfaces);
        for (Object entry : node.fields) { FieldNode f = (FieldNode) entry; result.add("F:" + f.access + ":" + f.name + ":" + f.desc); }
        for (Object entry : node.methods) { MethodNode m = (MethodNode) entry; result.add("M:" + m.access + ":" + m.name + ":" + m.desc); }
        return result;
    }
}

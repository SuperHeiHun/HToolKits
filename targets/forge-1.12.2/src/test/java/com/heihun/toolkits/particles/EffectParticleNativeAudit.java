package com.heihun.toolkits.particles;

import com.heihun.toolkits.legacy.core.EffectParticleTransformer;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.jar.JarFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicVerifier;

/** Reads/rewrites byte arrays only, without loading Minecraft or creating a client. */
public final class EffectParticleNativeAudit {
    static final String TARGET = "net.minecraft.entity.EntityLivingBase";
    private EffectParticleNativeAudit() {}
    public static void main(String[] args) throws Exception {
        try (JarFile jar = new JarFile(args[0]); InputStream input = jar.getInputStream(jar.getJarEntry(TARGET.replace('.', '/') + ".class"))) {
            check(read(input));
        }
        System.out.println("PASS effect particle SRG hooks, structure, idempotence and BasicVerifier (archive only)");
    }
    public static byte[] read(InputStream input) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192]; int count;
        while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
        return output.toByteArray();
    }
    static ClassNode parse(byte[] bytes) { ClassNode node = new ClassNode(Opcodes.ASM5); new ClassReader(bytes).accept(node, 0); return node; }
    static void check(byte[] original) throws Exception {
        EffectParticleTransformer transformer = new EffectParticleTransformer();
        byte[] changed = transformer.transform(TARGET, TARGET, original);
        ClassNode before = parse(original), after = parse(changed);
        require(structure(before).equals(structure(after)), "class structure changed");
        require(Arrays.equals(changed, transformer.transform(TARGET, TARGET, changed)), "not idempotent");
        int colors = 0, ambient = 0;
        for (Object entry : after.methods) {
            MethodNode method = (MethodNode) entry;
            boolean modified = false;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (!(instruction instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (!call.owner.equals("com/heihun/toolkits/legacy/particles/LegacyEffectParticles")) continue;
                require(method.name.equals("updatePotionEffects") || method.name.equals("func_70679_bo"), "wrong method");
                require(call.desc.equals("(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"), "wrong descriptor");
                require(call.getPrevious() instanceof VarInsnNode && call.getPrevious().getOpcode() == Opcodes.ALOAD
                        && ((VarInsnNode) call.getPrevious()).var == 0, "missing entity receiver");
                if (call.name.equals("filterColor")) colors++;
                else if (call.name.equals("filterAmbient")) ambient++;
                else throw new AssertionError("unexpected hook");
                modified = true;
            }
            if (modified) new Analyzer(new BasicVerifier()).analyze(after.name, method);
        }
        require(colors == 1 && ambient == 1, "wrong hook count " + colors + "/" + ambient);
    }
    private static Set<String> structure(ClassNode node) {
        Set<String> result = new LinkedHashSet<>();
        result.add(node.name + ":" + node.superName + ":" + node.interfaces);
        for (Object value : node.fields) { FieldNode field = (FieldNode) value; result.add("F:" + field.access + ":" + field.name + field.desc); }
        for (Object value : node.methods) { MethodNode method = (MethodNode) value; result.add("M:" + method.access + ":" + method.name + method.desc); }
        return result;
    }
    private static void require(boolean value, String message) { if (!value) throw new AssertionError(message); }
}

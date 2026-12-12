package com.heihun.toolkits.legacy.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/** Client-only, MCP/SRG hook on the two metadata reads; never alters effect ticking or writes metadata. */
public final class EffectParticleTransformer implements IClassTransformer {
    private static final String TARGET = "net.minecraft.entity.EntityLivingBase";
    private static final String HOOK = "com/heihun/toolkits/legacy/particles/LegacyEffectParticles";
    private static final String DESCRIPTOR = "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;";

    @Override public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || (!TARGET.equals(name) && !TARGET.equals(transformedName))) return bytes;
        ClassNode node = new ClassNode(Opcodes.ASM5);
        new ClassReader(bytes).accept(node, 0);
        MethodNode target = null;
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            if ((method.name.equals("updatePotionEffects") || method.name.equals("func_70679_bo")) && method.desc.equals("()V"))
                target = method;
        }
        if (target == null) throw new IllegalStateException("HToolKits effect particles: missing potion tick method");
        int existing = 0;
        for (AbstractInsnNode instruction : target.instructions.toArray()) {
            if (instruction instanceof MethodInsnNode && HOOK.equals(((MethodInsnNode) instruction).owner)) existing++;
        }
        if (existing == 2) return bytes;
        if (existing != 0) throw new IllegalStateException("HToolKits effect particles: incomplete existing hooks");
        int colors = 0, ambient = 0;
        for (AbstractInsnNode instruction : target.instructions.toArray()) {
            if (!(instruction instanceof MethodInsnNode)) continue;
            MethodInsnNode call = (MethodInsnNode) instruction;
            if (call.getOpcode() != Opcodes.INVOKEVIRTUAL || !call.owner.equals("net/minecraft/network/datasync/EntityDataManager")
                    || !(call.name.equals("get") || call.name.equals("func_187225_a"))
                    || !call.desc.equals("(Lnet/minecraft/network/datasync/DataParameter;)Ljava/lang/Object;")) continue;
            AbstractInsnNode previous = call.getPrevious();
            while (previous != null && previous.getOpcode() < 0) previous = previous.getPrevious();
            if (!(previous instanceof FieldInsnNode) || previous.getOpcode() != Opcodes.GETSTATIC) continue;
            FieldInsnNode field = (FieldInsnNode) previous;
            if (!field.owner.equals(node.name)) continue;
            String callback;
            if (field.name.equals("POTION_EFFECTS") || field.name.equals("field_184633_f")) { callback = "filterColor"; colors++; }
            else if (field.name.equals("HIDE_PARTICLES") || field.name.equals("field_184634_g")) { callback = "filterAmbient"; ambient++; }
            else continue;
            InsnList hook = new InsnList();
            hook.add(new VarInsnNode(Opcodes.ALOAD, 0));
            hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, callback, DESCRIPTOR, false));
            target.instructions.insert(call, hook);
        }
        if (colors != 1 || ambient != 1)
            throw new IllegalStateException("HToolKits effect particles: unexpected metadata reads " + colors + "/" + ambient);
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }
}

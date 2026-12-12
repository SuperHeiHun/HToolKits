package com.heihun.toolkits.legacy.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/** No Unicode integration. Registered only on clients, after Forge deobfuscation (sorting index 1001). */
public final class LanguageManagerTransformer implements IClassTransformer {
    private static final String TARGET = "net.minecraft.client.resources.LanguageManager";
    private static final String HOOK = "com/heihun/toolkits/legacy/core/UnicodePolicy";
    private static final String HOOK_METHOD = "filterAutomaticUnicode";
    private static final String HOOK_DESCRIPTOR = "(ZLjava/lang/String;)Z";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || (!TARGET.equals(transformedName) && !TARGET.equals(name))) return basicClass;

        ClassNode node = new ClassNode(Opcodes.ASM5);
        new ClassReader(basicClass).accept(node, 0);

        MethodNode target = null;
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            if ("()Z".equals(method.desc)
                    && (method.access & (Opcodes.ACC_STATIC | Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) == 0
                    && ("isCurrentLocaleUnicode".equals(method.name) || "func_135042_a".equals(method.name))) {
                target = method;
                break;
            }
        }
        if (target == null) throw new IllegalStateException("HToolKits No Unicode: cannot locate LanguageManager's Unicode check");

        // Be idempotent if Forge invokes the transformer more than once.
        for (AbstractInsnNode instruction : target.instructions.toArray()) {
            if (instruction instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (HOOK.equals(call.owner) && HOOK_METHOD.equals(call.name) && HOOK_DESCRIPTOR.equals(call.desc))
                    return basicClass;
            }
        }

        String languageField = null;
        for (Object entry : node.fields) {
            FieldNode field = (FieldNode) entry;
            if ("Ljava/lang/String;".equals(field.desc) && (field.access & Opcodes.ACC_STATIC) == 0
                    && ("currentLanguage".equals(field.name) || "field_135048_c".equals(field.name))) {
                languageField = field.name;
                break;
            }
        }
        if (languageField == null) throw new IllegalStateException("HToolKits No Unicode: cannot locate LanguageManager's language code");

        int returns = 0;
        for (AbstractInsnNode instruction : target.instructions.toArray()) {
            if (instruction.getOpcode() == Opcodes.IRETURN) {
                // The original boolean stays on the stack. Straight-line code preserves branches and frames.
                InsnList hook = new InsnList();
                hook.add(new VarInsnNode(Opcodes.ALOAD, 0));
                hook.add(new FieldInsnNode(Opcodes.GETFIELD, node.name, languageField, "Ljava/lang/String;"));
                hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, HOOK_METHOD, HOOK_DESCRIPTOR, false));
                target.instructions.insertBefore(instruction, hook);
                returns++;
            }
        }
        if (returns == 0) throw new IllegalStateException("HToolKits No Unicode: Unicode check has no boolean return");

        // COMPUTE_FRAMES could prematurely resolve Minecraft's hierarchy during coremod discovery.
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }
}

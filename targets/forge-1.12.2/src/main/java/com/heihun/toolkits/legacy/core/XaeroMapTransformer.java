package com.heihun.toolkits.legacy.core;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.logging.Logger;

/** Optional 1.12.2 equivalent of the modern pseudo mixin. Never loads a Xaero class. */
public final class XaeroMapTransformer {
    private XaeroMapTransformer() {}

    public static byte[] transform(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        final int[] hooks = {0};
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                MethodVisitor delegate = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (!"mapClicked".equals(name) || !"(III)V".equals(descriptor) || (access & Opcodes.ACC_STATIC) != 0) return delegate;
                hooks[0]++;
                return new MethodVisitor(Opcodes.ASM5, delegate) {
                    @Override public void visitCode() {
                        super.visitCode();
                        super.visitVarInsn(Opcodes.ALOAD, 0);
                        super.visitVarInsn(Opcodes.ILOAD, 1);
                        super.visitVarInsn(Opcodes.ILOAD, 2);
                        super.visitVarInsn(Opcodes.ILOAD, 3);
                        super.visitMethodInsn(Opcodes.INVOKESTATIC, "com/heihun/toolkits/compat/xaero/XaeroMapClicks",
                                "mapClicked", "(Ljava/lang/Object;III)V", false);
                    }
                };
            }
        }, 0);
        if (hooks[0] != 1) {
            Logger.getLogger("HToolKits.Xaero").warning("Xaero World Map click hook not found; double-click teleport is unavailable for this version");
            return bytes;
        }
        return writer.toByteArray();
    }
}

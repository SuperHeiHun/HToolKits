package com.heihun.toolkits.legacy.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

/** Client-only, method-body-only FreeLook adapter. No Minecraft class is loaded during transformation. */
public final class FreeLookTransformer implements IClassTransformer {
    private static final String RENDERER = "net.minecraft.client.renderer.EntityRenderer";
    private static final String MINECRAFT = "net.minecraft.client.Minecraft";
    private static final String HOOK = "com/heihun/toolkits/legacy/freelook/LegacyFreeLook";

    @Override public byte[] transform(String name, String transformedName, byte[] bytes) {
        boolean renderer = RENDERER.equals(name) || RENDERER.equals(transformedName);
        if (bytes == null || (!renderer && !MINECRAFT.equals(name) && !MINECRAFT.equals(transformedName))) return bytes;
        ClassNode node = new ClassNode(Opcodes.ASM5);
        new ClassReader(bytes).accept(node, 0);
        for (Object entry : node.methods) for (AbstractInsnNode instruction : ((MethodNode) entry).instructions.toArray())
            if (instruction instanceof MethodInsnNode && HOOK.equals(((MethodInsnNode) instruction).owner)) return bytes;
        if (renderer) patchRenderer(node); else patchPerspective(node);
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer); return writer.toByteArray();
    }

    private static void patchRenderer(ClassNode node) {
        int mouse = 0, angles = 0, distance = 0, rays = 0;
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            boolean orient = named(method.name, "orientCamera", "func_78467_g") && "(F)V".equals(method.desc);
            boolean input = named(method.name, "updateCameraAndRender", "func_181560_a") && "(FJ)V".equals(method.desc);
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (input && instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (call.getOpcode() == Opcodes.INVOKEVIRTUAL && named(call.name, "turn", "func_70082_c") && "(FF)V".equals(call.desc)) {
                        method.instructions.set(call, hook("turn", "(Ljava/lang/Object;FF)V")); mouse++;
                    }
                }
                if (!orient) continue;
                if (instruction instanceof FieldInsnNode && instruction.getOpcode() == Opcodes.GETFIELD) {
                    FieldInsnNode field = (FieldInsnNode) instruction;
                    if (!"F".equals(field.desc)) continue;
                    String callback = null;
                    if (named(field.name, "rotationYaw", "field_70177_z")) { callback = "yaw"; angles |= 1; }
                    if (named(field.name, "prevRotationYaw", "field_70126_B")) { callback = "yaw"; angles |= 2; }
                    if (named(field.name, "rotationPitch", "field_70125_A")) { callback = "pitch"; angles |= 4; }
                    if (named(field.name, "prevRotationPitch", "field_70127_C")) { callback = "pitch"; angles |= 8; }
                    if (named(field.name, "thirdPersonDistancePrev", "field_78491_C")) { callback = "distance"; distance++; }
                    if (callback != null) method.instructions.insert(field, hook(callback, "(F)F"));
                } else if (instruction instanceof LdcInsnNode && Float.valueOf(4F).equals(((LdcInsnNode) instruction).cst)) {
                    method.instructions.insert(instruction, hook("distance", "(F)F")); distance++;
                } else if (instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (call.getOpcode() == Opcodes.INVOKEVIRTUAL && named(call.name, "rayTraceBlocks", "func_72933_a")
                            && "(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/RayTraceResult;".equals(call.desc)) {
                        MethodInsnNode replacement = hook("cameraRayTrace", "(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");
                        method.instructions.set(call, replacement);
                        method.instructions.insert(replacement, new TypeInsnNode(Opcodes.CHECKCAST, Type.getReturnType(call.desc).getInternalName()));
                        rays++;
                    }
                }
            }
        }
        if (mouse != 2 || angles != 15 || distance != 3 || rays != 1)
            throw new IllegalStateException("HToolKits FreeLook: unsupported EntityRenderer layout: mouse=" + mouse
                    + ", angles=" + angles + ", distance=" + distance + ", rays=" + rays);
    }

    private static void patchPerspective(ClassNode node) {
        int writes = 0;
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof FieldInsnNode && instruction.getOpcode() == Opcodes.PUTFIELD) {
                    FieldInsnNode field = (FieldInsnNode) instruction;
                    if ("I".equals(field.desc) && named(field.name, "thirdPersonView", "field_74320_O")) {
                        method.instructions.insertBefore(field, hook("perspective", "(I)I")); writes++;
                    }
                }
            }
        }
        if (writes != 2) throw new IllegalStateException("HToolKits FreeLook: unsupported Minecraft perspective writes: " + writes);
    }
    private static boolean named(String value, String mcp, String srg) { return mcp.equals(value) || srg.equals(value); }
    private static MethodInsnNode hook(String name, String descriptor) { return new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, name, descriptor, false); }
}

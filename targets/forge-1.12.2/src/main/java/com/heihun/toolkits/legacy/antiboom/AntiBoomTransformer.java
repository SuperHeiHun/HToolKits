package com.heihun.toolkits.legacy.antiboom;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Server-compatible 1.12.2 equivalent of the AntiBoom Bukkit listeners. Adds
 * three method-body-only hooks into {@code net.minecraft.world.Explosion}:
 * a cancellable head probe on doExplosionA, an entity-list filter after the
 * affected-entity scan, and a head probe on doExplosionB. Both MCP (dev) and
 * SRG (runtime) names are matched; the actual input names are reused so the
 * emitted field refs always resolve. Never touches other classes.
 */
public final class AntiBoomTransformer implements IClassTransformer {
    public static final String HOOK = "com/heihun/toolkits/legacy/antiboom/AntiBoomHook";
    private static final String EXPLOSION = "net.minecraft.world.Explosion";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || (!EXPLOSION.equals(name) && !EXPLOSION.equals(transformedName))) return bytes;
        ClassNode node = new ClassNode(Opcodes.ASM5);
        new ClassReader(bytes).accept(node, 0);
        for (Object method : node.methods) {
            for (AbstractInsnNode instruction : ((MethodNode) method).instructions.toArray()) {
                if (instruction instanceof MethodInsnNode && HOOK.equals(((MethodInsnNode) instruction).owner)) return bytes;
            }
        }
        String world = fieldName(node, "world", "field_77287_j");
        String x = fieldName(node, "x", "field_77284_b");
        String y = fieldName(node, "y", "field_77285_c");
        String z = fieldName(node, "z", "field_77282_d");
        String exploder = fieldName(node, "exploder", "field_77283_e");
        MethodNode explodeA = method(node, "doExplosionA", "func_77278_a", "()V");
        MethodNode explodeB = method(node, "doExplosionB", "func_77279_a", "(Z)V");
        int filtered = insertEntityFilter(explodeA);
        insertHeadProbe(explodeA, "preExplosionA", "(Ljava/lang/Object;Ljava/lang/Object;DDDLjava/lang/Object;)Z", true,
                world, x, y, z, exploder);
        insertHeadProbe(explodeB, "preExplosionB", "(Ljava/lang/Object;Ljava/lang/Object;DDDLjava/lang/Object;)V", false,
                world, x, y, z, exploder);
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }

    /** ALOAD 0, fields..., INVOKESTATIC hook, and (optionally) RETURN when it reports true. */
    private static void insertHeadProbe(MethodNode method, String hookName, String descriptor, boolean conditionalReturn,
                                        String world, String x, String y, String z, String exploder) {
        InsnList patch = new InsnList();
        // Hook signature is (explosion, world, x, y, z, exploder): the leading
        // ALOAD 0 stays on the stack as the first argument, and every field
        // load needs its own ALOAD 0.
        patch.add(new VarInsnNode(Opcodes.ALOAD, 0));
        patch.add(new VarInsnNode(Opcodes.ALOAD, 0));
        patch.add(field(world, "Lnet/minecraft/world/World;"));
        patch.add(new VarInsnNode(Opcodes.ALOAD, 0));
        patch.add(field(x, "D"));
        patch.add(new VarInsnNode(Opcodes.ALOAD, 0));
        patch.add(field(y, "D"));
        patch.add(new VarInsnNode(Opcodes.ALOAD, 0));
        patch.add(field(z, "D"));
        patch.add(new VarInsnNode(Opcodes.ALOAD, 0));
        patch.add(field(exploder, "Lnet/minecraft/entity/Entity;"));
        patch.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, hookName, descriptor, false));
        if (conditionalReturn) {
            LabelNode proceed = new LabelNode();
            patch.add(new JumpInsnNode(Opcodes.IFEQ, proceed));
            patch.add(new InsnNode(Opcodes.RETURN));
            patch.add(proceed);
        }
        method.instructions.insertBefore(method.instructions.getFirst(), patch);
    }

    private static FieldInsnNode field(String name, String descriptor) {
        return new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/world/Explosion", name, descriptor);
    }

    /** ALOAD list, INVOKESTATIC filterEntities right after the affected-entity scan result is stored. */
    private static int insertEntityFilter(MethodNode method) {
        for (AbstractInsnNode instruction : method.instructions.toArray()) {
            if (!(instruction instanceof MethodInsnNode)) continue;
            MethodInsnNode call = (MethodInsnNode) instruction;
            if (!isWorldCall(call)) continue;
            AbstractInsnNode next = call.getNext();
            while (next != null && !(next instanceof VarInsnNode)) next = next.getNext();
            if (!(next instanceof VarInsnNode) || ((VarInsnNode) next).getOpcode() != Opcodes.ASTORE) {
                throw new IllegalStateException("HToolKits AntiBoom: unexpected entity scan layout in doExplosionA");
            }
            int slot = ((VarInsnNode) next).var;
            InsnList patch = new InsnList();
            patch.add(new VarInsnNode(Opcodes.ALOAD, slot));
            patch.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, "filterEntities", "(Ljava/util/List;)V", false));
            method.instructions.insert(next, patch);
            return 1;
        }
        throw new IllegalStateException("HToolKits AntiBoom: affected-entity scan not found in doExplosionA");
    }

    private static boolean isWorldCall(MethodInsnNode call) {
        boolean owner = "net/minecraft/world/World".equals(call.owner);
        boolean named = "getEntitiesWithinAABBExcludingEntity".equals(call.name) || "func_72839_b".equals(call.name);
        boolean descriptor = "(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/AxisAlignedBB;)Ljava/util/List;".equals(call.desc);
        return call.getOpcode() == Opcodes.INVOKEVIRTUAL && owner && named && descriptor;
    }

    private static MethodNode method(ClassNode node, String mcp, String srg, String descriptor) {
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            boolean named = mcp.equals(method.name) || srg.equals(method.name);
            if (named && descriptor.equals(method.desc)) return method;
        }
        throw new IllegalStateException("HToolKits AntiBoom: " + node.name + "." + mcp + descriptor + " not found");
    }

    private static String fieldName(ClassNode node, String mcp, String srg) {
        for (Object entry : node.fields) {
            org.objectweb.asm.tree.FieldNode field = (org.objectweb.asm.tree.FieldNode) entry;
            if (mcp.equals(field.name) || srg.equals(field.name)) return field.name;
        }
        throw new IllegalStateException("HToolKits AntiBoom: field " + mcp + " not found on " + node.name);
    }
}

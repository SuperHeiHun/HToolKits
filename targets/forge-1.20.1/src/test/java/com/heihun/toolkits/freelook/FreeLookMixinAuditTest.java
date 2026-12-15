package com.heihun.toolkits.freelook;

import java.io.InputStream;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

/** Static link audit only. Does not create a Minecraft instance or bootstrap a Mixin/game runtime. */
class FreeLookMixinAuditTest {
    private static ClassNode read(String type) throws Exception {
        String entry = type.replace('.', '/') + ".class";
        try (InputStream input = FreeLookMixinAuditTest.class.getClassLoader().getResourceAsStream(entry)) {
            if (input != null) { ClassNode node = new ClassNode(); new ClassReader(input).accept(node, 0); return node; }
        }
        // ModDevGradle intentionally does not place game classes on its ordinary test runtime.
        // Read the generated native archive explicitly, without adding/initializing Minecraft classes.
        String nativeJar = System.getProperty("htoolkits.freelook.nativeJar");
        assertNotNull(nativeJar, type);
        try (java.util.jar.JarFile jar = new java.util.jar.JarFile(nativeJar)) {
            assertNotNull(jar.getJarEntry(entry), type);
            try (InputStream input = jar.getInputStream(jar.getJarEntry(entry))) {
                ClassNode node = new ClassNode(); new ClassReader(input).accept(node, 0); return node;
            }
        }
    }
    private static MethodNode method(ClassNode node, String name, String descriptor) {
        for (MethodNode method : node.methods) if (method.name.equals(name) && method.desc.equals(descriptor)) return method;
        fail(node.name + "." + name + descriptor); return null;
    }
    @Test void cameraSetupAndProtectedShadowTargetsExist() throws Exception {
        ClassNode camera = read("net.minecraft.client.Camera");
        method(camera, "setup", "(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V");
        assertTrue((method(camera, "setRotation", "(FF)V").access & Opcodes.ACC_PROTECTED) != 0);
        assertTrue((method(camera, "setPosition", "(Lnet/minecraft/world/phys/Vec3;)V").access & Opcodes.ACC_PROTECTED) != 0);
        ClassNode mixin = read("com.heihun.toolkits.mixin.client.FreeLookCameraMixin");
        method(mixin, "setRotation", "(FF)V"); method(mixin, "setPosition", "(Lnet/minecraft/world/phys/Vec3;)V");
    }
    @Test void nativeMouseHasOneLocalPlayerTurnAndStillDrainsDeltas() throws Exception {
        ClassNode mouse = read("net.minecraft.client.MouseHandler"); int turns = 0, drains = 0;
        for (MethodNode method : mouse.methods) if (method.name.equals("turnPlayer") || method.name.equals("handleAccumulatedMovement")) {
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (call.owner.equals("net/minecraft/client/player/LocalPlayer") && call.name.equals("turn") && call.desc.equals("(DD)V")) turns++;
                }
                if (instruction instanceof FieldInsnNode && instruction.getOpcode() == Opcodes.PUTFIELD
                        && ((FieldInsnNode) instruction).name.startsWith("accumulatedD")) {
                    AbstractInsnNode value = instruction.getPrevious();
                    while (value != null && value.getOpcode() < 0) value = value.getPrevious();
                    if (value != null && value.getOpcode() == Opcodes.DCONST_0) drains++;
                }
            }
        }
        assertEquals(1, turns, "one vanilla LocalPlayer.turn target");
        assertTrue(drains >= 2, "vanilla clears DX/DY (inside turnPlayer on 1.20.1, its caller on 1.21.1)");
    }
    @Test void freeLookDoesNotCompeteForMouseRedirect() throws Exception {
        method(read("net.minecraft.world.entity.Entity"), "turn", "(DD)V");
        ClassNode mixin = read("com.heihun.toolkits.mixin.client.FreeLookMouseMixin");
        boolean captures = false;
        for (MethodNode handler : mixin.methods) {
            if (handler.visibleAnnotations != null) for (AnnotationNode annotation : handler.visibleAnnotations)
                assertNotEquals("Lorg/spongepowered/asm/mixin/injection/Redirect;", annotation.desc);
            for (AbstractInsnNode insn : handler.instructions.toArray()) {
                if (insn instanceof MethodInsnNode call) {
                    assertNotEquals("turn", call.name, "avoid recursive rotation");
                    if (call.name.equals("captureMouse")) captures = true;
                }
            }
        }
        assertTrue(captures);
    }

    @Test void perspectiveGuardTargetExistsAndNewMixinsDoNotWritePlayerAngles() throws Exception {
        method(read("net.minecraft.client.Options"), "setCameraType", "(Lnet/minecraft/client/CameraType;)V");
        for (String type : new String[]{"FreeLookCameraMixin", "FreeLookMouseMixin", "FreeLookPerspectiveMixin"}) {
            ClassNode mixin = read("com.heihun.toolkits.mixin.client." + type);
            for (MethodNode method : mixin.methods) for (AbstractInsnNode instruction : method.instructions.toArray())
                assertFalse(instruction instanceof FieldInsnNode && instruction.getOpcode() == Opcodes.PUTFIELD
                        && ((FieldInsnNode) instruction).owner.startsWith("net/minecraft/"));
        }
    }
}

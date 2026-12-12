package com.heihun.toolkits.client;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Reads compiled hooks without starting Minecraft, Iris/Oculus, a renderer or OpenGL. */
class IrisNightVisionWiringTest {
    private static final String MIXIN = "com/heihun/toolkits/mixin/client/IrisNightVisionMixin";

    @Test
    void bothIrisPackageGenerationsAreOptionalUnmappedStringTargets() throws Exception {
        ClassNode node = mixin();
        List<AnnotationNode> annotations = annotations(node.visibleAnnotations, node.invisibleAnnotations);
        assertTrue(annotations.stream().anyMatch(annotation -> annotation.desc.equals("Lorg/spongepowered/asm/mixin/Pseudo;")));
        AnnotationNode target = annotations.stream().filter(annotation -> annotation.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")).findFirst().orElseThrow();
        assertEquals(List.of("net.irisshaders.iris.uniforms.CommonUniforms", "net.coderbot.iris.uniforms.CommonUniforms"), value(target, "targets"));
        assertEquals(false, value(target, "remap"));
        assertNull(value(target, "value"), "No Iris class literal may be linked.");
        ClassLoader loader = getClass().getClassLoader();
        assertNull(loader.getResource("net/irisshaders/iris/uniforms/CommonUniforms.class"));
        assertNull(loader.getResource("net/coderbot/iris/uniforms/CommonUniforms.class"));
        assertNotNull(Class.forName(MIXIN.replace('/', '.'), false, loader));
    }

    @Test
    void optionalCancellableHeadHookBypassesOnlyTheExactNightVisionSupplier() throws Exception {
        MethodNode hook = hook();
        assertTrue((hook.access & Opcodes.ACC_STATIC) != 0);
        assertEquals("(Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;)V", hook.desc);
        AnnotationNode inject = annotations(hook.visibleAnnotations, hook.invisibleAnnotations).stream()
                .filter(annotation -> annotation.desc.equals("Lorg/spongepowered/asm/mixin/injection/Inject;")).findFirst().orElseThrow();
        assertEquals(List.of("getNightVision()F"), value(inject, "method"));
        assertEquals(true, value(inject, "cancellable"));
        assertEquals(false, value(inject, "remap"));
        assertEquals(0, value(inject, "require"));
        @SuppressWarnings("unchecked")
        List<AnnotationNode> points = (List<AnnotationNode>) value(inject, "at");
        assertEquals(1, points.size());
        assertEquals("HEAD", value(points.get(0), "value"));
    }

    @Test
    void hookOnlyReadsTheExistingToggleAndCameraAndWritesTheReturnCallback() throws Exception {
        Set<String> allowedCalls = Set.of("com/heihun/toolkits/client/ClientState.isNightVisionRuntimeEnabled",
                "com/heihun/toolkits/integration/IntegrationRuntime.status", "java/lang/String.equals",
                "net/minecraft/client/Minecraft.getInstance", "net/minecraft/client/Minecraft.getCameraEntity",
                "com/heihun/toolkits/client/ShaderNightVision.shouldOverride", "java/lang/Float.valueOf",
                "org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable.setReturnValue");
        Set<String> actual = new java.util.HashSet<>();
        for (var instruction : hook().instructions) {
            if (instruction instanceof MethodInsnNode call) {
                String name = call.owner + "." + call.name;
                assertTrue(allowedCalls.contains(name), name + " must not mutate effects, gamma or other uniforms.");
                actual.add(name);
            }
            if (instruction instanceof FieldInsnNode field) {
                assertNotEquals(Opcodes.PUTFIELD, field.getOpcode());
                assertNotEquals(Opcodes.PUTSTATIC, field.getOpcode());
            }
        }
        assertEquals(allowedCalls, actual);
        assertTrue(mixin().fields.isEmpty(), "No cached shader, effect or connection state.");
    }

    @Test
    void disabledHookDoesNotCancelOrChangeNativePotionOrConduitStrength() throws Exception {
        Field enabled = ClientState.class.getDeclaredField("nightVisionEnabled");
        enabled.setAccessible(true);
        boolean previous = enabled.getBoolean(null);
        try {
            enabled.setBoolean(null, false);
            Class<?> type = Class.forName(MIXIN.replace('/', '.'));
            Method handler = type.getDeclaredMethod("htoolkits$shaderNightVision", CallbackInfoReturnable.class);
            handler.setAccessible(true);
            for (float nativeValue : new float[]{0, 0.2F, 0.75F, 1.0F}) {
                CallbackInfoReturnable<Float> callback = new CallbackInfoReturnable<>("getNightVision", true, nativeValue);
                handler.invoke(null, callback); // Exits before touching Minecraft.getInstance().
                assertFalse(callback.isCancelled());
                assertEquals(nativeValue, callback.getReturnValueF());
            }
        } finally {
            enabled.setBoolean(null, previous);
        }
    }

    @Test
    void compatibilityIsClientOnlyAndDoesNotMakeOculusAMandatoryDependency() throws Exception {
        var config = JsonParser.parseString(text("htoolkits.mixins.json")).getAsJsonObject();
        assertTrue(config.getAsJsonArray("client").asList().stream().anyMatch(name -> name.getAsString().equals("IrisNightVisionMixin")));
        assertFalse(config.has("mixins") || config.has("server"));
        String dependency = java.util.Arrays.stream(text("META-INF/mods.toml").split("\\[\\[dependencies.htoolkits]]"))
                .filter(section -> section.contains("modId=\"oculus\"")).findFirst().orElseThrow();
        assertTrue(dependency.contains("mandatory=false"));
        assertTrue(dependency.contains("side=\"CLIENT\""));
        assertTrue(dependency.contains("ordering=\"AFTER\""));
        for (String name : new String[]{"com/heihun/toolkits/GammaMod", "com/heihun/toolkits/tabtps/ForgeTelemetry"}) {
            String constants = new String(resource(name + ".class"), StandardCharsets.ISO_8859_1);
            assertFalse(constants.contains("IrisNightVisionMixin") || constants.contains("ShaderNightVision"));
        }
    }

    private static ClassNode mixin() throws Exception {
        ClassNode node = new ClassNode();
        new ClassReader(resource(MIXIN + ".class")).accept(node, 0);
        return node;
    }

    private static MethodNode hook() throws Exception {
        return mixin().methods.stream().filter(method -> method.name.equals("htoolkits$shaderNightVision")).findFirst().orElseThrow();
    }

    private static Object value(AnnotationNode annotation, String key) {
        if (annotation.values == null) return null;
        for (int i = 0; i < annotation.values.size(); i += 2) {
            if (key.equals(annotation.values.get(i))) return annotation.values.get(i + 1);
        }
        return null;
    }

    private static List<AnnotationNode> annotations(List<AnnotationNode> visible, List<AnnotationNode> invisible) {
        List<AnnotationNode> result = new ArrayList<>();
        if (visible != null) result.addAll(visible);
        if (invisible != null) result.addAll(invisible);
        return result;
    }

    private static String text(String name) throws Exception { return new String(resource(name), StandardCharsets.UTF_8); }
    private static byte[] resource(String name) throws Exception {
        try (InputStream input = IrisNightVisionWiringTest.class.getClassLoader().getResourceAsStream(name)) {
            assertNotNull(input, name);
            return input.readAllBytes();
        }
    }
}

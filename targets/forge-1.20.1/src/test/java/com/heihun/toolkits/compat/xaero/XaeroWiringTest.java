package com.heihun.toolkits.compat.xaero;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Handle;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class XaeroWiringTest {
    @Test
    void optionalMixinUsesAnUnmappedStringTargetAndAnOptionalInjector() throws Exception {
        ClassNode mixin = readClass("mixin/client/XaeroMapMixin");
        List<AnnotationNode> annotations = annotations(mixin.visibleAnnotations, mixin.invisibleAnnotations);
        assertTrue(annotations.stream().anyMatch(annotation -> annotation.desc.equals("Lorg/spongepowered/asm/mixin/Pseudo;")));
        AnnotationNode target = annotations.stream().filter(annotation -> annotation.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")).findFirst().orElseThrow();
        assertEquals(List.of("xaero.map.gui.GuiMap"), value(target, "targets"));
        assertEquals(false, value(target, "remap"));
        MethodNode hook = mixin.methods.stream().filter(method -> method.name.equals("htoolkits$mapClick")).findFirst().orElseThrow();
        AnnotationNode inject = annotations(hook.visibleAnnotations, hook.invisibleAnnotations).stream()
                .filter(annotation -> annotation.desc.equals("Lorg/spongepowered/asm/mixin/injection/Inject;")).findFirst().orElseThrow();
        assertEquals(List.of("mapClicked(III)V"), value(inject, "method"));
        assertEquals(false, value(inject, "remap"));
        assertEquals(0, value(inject, "require"));
    }

    @Test
    void compatibilityCodeHasNoHardXaeroOrMinecraftLinksAndXaeroIsAbsentInTheTestClasspath() throws Exception {
        assertNull(getClass().getClassLoader().getResource("xaero/map/gui/GuiMap.class"));
        for (String name : new String[]{"compat/xaero/DoubleClickTracker", "compat/xaero/XaeroMapAccess", "compat/xaero/XaeroMapClicks"}) {
            try (InputStream input = resource(name)) {
                String constants = new String(input.readAllBytes(), StandardCharsets.ISO_8859_1);
                assertFalse(constants.contains("Lxaero/") || constants.contains("xaero/map/"), name);
                assertFalse(constants.contains("net/minecraft/"), name);
            }
        }
    }

    @Test
    void clientTickClearsClicksAfterScreenChanges() throws Exception {
        ClassNode events = readClass("client/ClientGameEvents");
        boolean hook = false;
        for (MethodNode method : events.methods) {
            if (!method.name.equals("clientTick")) continue;
            for (var instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.owner.equals("com/heihun/toolkits/compat/xaero/XaeroMapClicks")
                        && call.name.equals("screenChanged") && call.desc.equals("(Ljava/lang/Object;)V")) hook = true;
            }
        }
        assertTrue(hook);
    }

    @Test
    void clientSetupInstallsTheCallbacksWithoutLinkingXaeroClasses() throws Exception {
        ClassNode events = readClass("client/ClientModEvents");
        boolean init = false;
        for (MethodNode method : events.methods) {
            if (!method.name.equals("clientSetup")) continue;
            for (var instruction : method.instructions) {
                if (instruction instanceof InvokeDynamicInsnNode dynamic) {
                    for (Object argument : dynamic.bsmArgs) {
                        if (argument instanceof Handle handle && handle.getOwner().equals("com/heihun/toolkits/client/XaeroMapClient")
                                && handle.getName().equals("init")) init = true;
                    }
                }
            }
        }
        assertTrue(init);
        ClassNode client = readClass("client/XaeroMapClient");
        assertTrue(client.methods.stream().anyMatch(method -> {
            for (var instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.owner.equals("com/heihun/toolkits/compat/xaero/XaeroMapClicks")
                        && call.name.equals("configure")) return true;
            }
            return false;
        }));
    }

    @Test
    void modernFailureSoundIsALocalDidgeridooUiNoteWithoutNetworkOrWorldBroadcasts() throws Exception {
        ClassNode client = readClass("client/XaeroMapClient");
        boolean didgeridoo = false, uiSound = false, play = false;
        for (MethodNode method : client.methods) {
            for (var instruction : method.instructions) {
                if (instruction instanceof FieldInsnNode field && field.owner.equals("net/minecraft/sounds/SoundEvents")
                        && field.name.equals("NOTE_BLOCK_DIDGERIDOO")) didgeridoo = true;
                if (instruction instanceof MethodInsnNode call) {
                    if (call.owner.equals("net/minecraft/client/resources/sounds/SimpleSoundInstance") && call.name.equals("forUI")) uiSound = true;
                    if (call.owner.equals("net/minecraft/client/sounds/SoundManager") && call.name.equals("play")) play = true;
                    assertFalse(call.name.startsWith("send"), "Failure feedback must not send a packet or command");
                    assertFalse(call.owner.contains("/world/level/"), "Failure feedback must not broadcast a world sound");
                }
            }
        }
        assertTrue(didgeridoo && uiSound && play);
    }

    private static Object value(AnnotationNode annotation, String key) {
        for (int i = 0; i < annotation.values.size(); i += 2) {
            if (key.equals(annotation.values.get(i))) return annotation.values.get(i + 1);
        }
        return null;
    }

    private static List<AnnotationNode> annotations(List<AnnotationNode> visible, List<AnnotationNode> invisible) {
        List<AnnotationNode> annotations = new ArrayList<>();
        if (visible != null) annotations.addAll(visible);
        if (invisible != null) annotations.addAll(invisible);
        return annotations;
    }

    private static ClassNode readClass(String name) throws Exception {
        try (InputStream input = resource(name)) {
            ClassNode node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        }
    }

    private static InputStream resource(String name) {
        InputStream input = XaeroWiringTest.class.getClassLoader().getResourceAsStream("com/heihun/toolkits/" + name + ".class");
        assertNotNull(input, name);
        return input;
    }
}

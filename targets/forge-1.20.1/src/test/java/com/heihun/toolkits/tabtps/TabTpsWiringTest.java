package com.heihun.toolkits.tabtps;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/** Reads bytecode only: no Minecraft client/server, window or networking is started. */
class TabTpsWiringTest {
    @Test
    void timePacketHookMatchesTheMappedVanillaMethod() throws Exception {
        ClassNode listener = readClass("net/minecraft/client/multiplayer/ClientPacketListener");
        assertTrue(listener.methods.stream().anyMatch(method -> method.name.equals("handleSetTime")
                && method.desc.equals("(Lnet/minecraft/network/protocol/game/ClientboundSetTimePacket;)V")));
    }

    @Test
    void tabFooterIsReadDuringVanillaRenderWithoutChangingItsStorage() throws Exception {
        ClassNode overlay = readClass("net/minecraft/client/gui/components/PlayerTabOverlay");
        assertTrue(overlay.fields.stream().anyMatch(field -> field.name.equals("footer")
                && field.desc.equals("Lnet/minecraft/network/chat/Component;")));
        int reads = 0;
        for (MethodNode method : overlay.methods) {
            if (!method.name.equals("render")) continue;
            for (AbstractInsnNode instruction : method.instructions) {
                if (instruction instanceof FieldInsnNode) {
                    FieldInsnNode field = (FieldInsnNode) instruction;
                    if (field.getOpcode() == Opcodes.GETFIELD && field.name.equals("footer")
                            && field.owner.equals(overlay.name)) reads++;
                }
            }
        }
        assertTrue(reads >= 2, "Both the nullable check and text rendering must use the decorated footer.");
    }

    @Test
    void commonTelemetryAndServerCommandsContainNoClientOnlyClassReferences() throws Exception {
        for (String name : new String[]{"tabtps/ForgeTelemetry", "tabtps/ServerMetrics", "tabtps/ServerTpsSettings",
                "tabtps/TelemetryInbox", "server/tabtps/ServerTpsCommands", "text/MinecraftText"}) {
            try (InputStream input = resource("com/heihun/toolkits/" + name)) {
                String constants = new String(input.readAllBytes(), StandardCharsets.ISO_8859_1);
                assertFalse(constants.contains("net/minecraft/client/"), name + " must be usable on a dedicated server.");
                assertFalse(constants.contains("com/heihun/toolkits/client/"), name + " must not load our client frontend.");
            }
        }
    }

    private static ClassNode readClass(String name) throws Exception {
        try (InputStream input = resource(name)) {
            ClassNode node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        }
    }

    private static InputStream resource(String name) {
        InputStream input = TabTpsWiringTest.class.getClassLoader().getResourceAsStream(name + ".class");
        assertNotNull(input, name);
        return input;
    }
}

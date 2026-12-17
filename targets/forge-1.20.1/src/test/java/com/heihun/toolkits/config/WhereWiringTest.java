package com.heihun.toolkits.config;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;
import static org.junit.jupiter.api.Assertions.*;

/** 静态接线检查，不初始化游戏或注册表。 */
class WhereWiringTest {
    @Test void statisticsSearchDoesNotWriteStatisticsOrSendPackets() throws Exception {
        var node = read("mixin/client/StatsSearchMixin");
        assertTrue(node.methods.stream().anyMatch(method -> method.name.equals("htk$filter")));
        for (var method : node.methods) for (var insn : method.instructions) {
            if (insn instanceof MethodInsnNode call) {
                assertFalse(call.owner.startsWith("net/minecraft/stats/"));
                assertFalse(call.owner.startsWith("net/minecraft/client/multiplayer/"));
            }
        }
    }
    private ClassNode read(String name) throws Exception {
        try (var input = getClass().getClassLoader().getResourceAsStream("com/heihun/toolkits/" + name + ".class")) {
            assertNotNull(input);
            var node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        }
    }

    @Test void serverQueryUsesRegistryAndNeverLinksClientClasses() throws Exception {
        var node = read("server/WhereCommand");
        boolean registry = false;
        for (var method : node.methods) for (var insn : method.instructions) {
            if (insn instanceof MethodInsnNode call) {
                assertFalse(call.owner.startsWith("net/minecraft/client/"));
                if (call.name.equals("getAllStructuresAt")) registry = true;
            }
            if (insn instanceof LdcInsnNode constant && constant.cst instanceof String value)
                assertFalse(value.startsWith("minecraft:"), "no hardcoded structure IDs");
        }
        assertTrue(registry);
    }

    @Test void clientRelayDoesNotInvokeItsOwnAlias() throws Exception {
        var node = read("client/WhereClient");
        boolean relay = false;
        for (var method : node.methods) for (var insn : method.instructions) {
            if (insn instanceof LdcInsnNode constant && constant.cst instanceof String value) {
                assertNotEquals("htkwhere", value);
                if (value.equals("htoolkits:htkwhere")) relay = true;
            }
        }
        assertTrue(relay);
    }

    @Test void copyHookOnlyReadsSlotsAndClipboard() throws Exception {
        var node = read("mixin/client/ContainerCopyMixin");
        boolean clipboard = false;
        for (var method : node.methods) for (var insn : method.instructions) {
            if (insn instanceof MethodInsnNode call) {
                assertNotEquals("slotClicked", call.name);
                if (call.name.equals("setClipboard")) clipboard = true;
            }
        }
        assertTrue(clipboard);
    }

    @Test void chatPrefixUsesExplicitSendSitesAndPortalInventoryHooksAreRegistered() throws Exception {
        var chatPrefix = read("text/ChatPrefix");
        assertTrue(chatPrefix.methods.stream().anyMatch(method -> method.name.equals("decorate")));
        try (var input = getClass().getClassLoader().getResourceAsStream("htoolkits.mixins.json")) {
            assertNotNull(input);
            String json = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            assertFalse(json.contains("ChatPrefixDisplayMixin"));
        }
        var portal = read("mixin/client/PortalInventoryMixin");
        assertTrue(portal.methods.stream().anyMatch(method -> method.name.equals("htk$keepInventoryDuringPortal")));
        try (var input = getClass().getClassLoader().getResourceAsStream("htoolkits.mixins.json")) {
            assertNotNull(input);
            String json = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            assertTrue(json.contains("PortalInventoryMixin"));
        }
    }
}

package com.heihun.toolkits.extension;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

/** Static audit for normal Loader event ownership and extension shutdown cleanup. */
public final class ExtensionBootstrapAudit {
    private ExtensionBootstrapAudit() { }

    public static void modern(ClassLoader loader, String eventBusOwner, String eventOwner) throws Exception {
        ClassNode bootstrap = read(loader, "com/heihun/toolkits/extension/ExtensionBootstrap");
        ClassNode mod = read(loader, "com/heihun/toolkits/GammaMod");
        check(calls(bootstrap, eventBusOwner, "addListener"), "Extension shutdown is not registered on the Loader event bus");
        check(calls(bootstrap, eventOwner, "shutdown"), "Loader shutdown event does not delegate to ExtensionRuntime");
        check(calls(mod, "com/heihun/toolkits/extension/ExtensionBootstrap", "registerShutdownHook"),
                "Main Mod entrypoint does not register the shutdown lifecycle hook");
        String bytes = new String(bytes(loader, "com/heihun/toolkits/extension/ExtensionBootstrap"), StandardCharsets.ISO_8859_1);
        check(bytes.contains("GameShuttingDownEvent"), "Extension bootstrap has no Loader shutdown event boundary");
    }

    private static boolean calls(ClassNode node, String owner, String name) {
        for (Object methodObject : node.methods) {
            org.objectweb.asm.tree.MethodNode method = (org.objectweb.asm.tree.MethodNode) methodObject;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (call.owner.equals(owner) && call.name.equals(name)) return true;
                }
            }
        }
        return false;
    }

    private static ClassNode read(ClassLoader loader, String name) throws Exception {
        ClassNode node = new ClassNode();
        new ClassReader(bytes(loader, name)).accept(node, 0);
        return node;
    }

    private static byte[] bytes(ClassLoader loader, String name) throws Exception {
        try (InputStream input = loader.getResourceAsStream(name + ".class")) {
            check(input != null, "Missing class " + name);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) >= 0) output.write(buffer, 0, count);
            return output.toByteArray();
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

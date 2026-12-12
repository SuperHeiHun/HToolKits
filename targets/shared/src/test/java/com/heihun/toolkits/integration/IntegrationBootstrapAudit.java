package com.heihun.toolkits.integration;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

/** Verifies loader-owned discovery without loading Minecraft or optional Mod APIs. */
public final class IntegrationBootstrapAudit {
    private IntegrationBootstrapAudit() { }

    public static void modern(ClassLoader loader, String loaderModListOwner) throws Exception {
        ClassNode bootstrap = read(loader, "com/heihun/toolkits/client/IntegrationBootstrap");
        ClassNode probe = read(loader, "com/heihun/toolkits/client/IntegrationBootstrap$ModListProbe");
        check(calls(probe, loaderModListOwner, "isLoaded"), "ModList presence probe is missing");
        check(calls(probe, loaderModListOwner, "getModContainerById"), "ModList version probe is missing");
        check(calls(bootstrap, "com/heihun/toolkits/integration/IntegrationRuntime", "install"),
                "IntegrationRuntime is not installed");
        String bytes = new String(bytes(loader, "com/heihun/toolkits/client/IntegrationBootstrap"), StandardCharsets.ISO_8859_1)
                + new String(bytes(loader, "com/heihun/toolkits/client/IntegrationBootstrap$ModListProbe"), StandardCharsets.ISO_8859_1);
        check(!bytes.contains("net/irisshaders/") && !bytes.contains("net/coderbot/iris/"),
                "Integration bootstrap must not link Iris API classes");
        check(!bytes.contains("xaero/map/") && !bytes.contains("dev/isxander/yacl3/"),
                "Integration bootstrap must not link optional API classes");
    }

    public static void legacy(ClassLoader loader) throws Exception {
        ClassNode bootstrap = read(loader, "com/heihun/toolkits/legacy/IntegrationBootstrap");
        ClassNode probe = read(loader, "com/heihun/toolkits/legacy/IntegrationBootstrap$LoaderProbe");
        check(calls(probe, "net/minecraftforge/fml/common/Loader", "isModLoaded"),
                "Legacy Loader presence probe is missing");
        check(calls(bootstrap, "com/heihun/toolkits/integration/IntegrationRuntime", "install"),
                "Legacy IntegrationRuntime is not installed");
        String bytes = new String(bytes(loader, "com/heihun/toolkits/legacy/IntegrationBootstrap"), StandardCharsets.ISO_8859_1)
                + new String(bytes(loader, "com/heihun/toolkits/legacy/IntegrationBootstrap$LoaderProbe"), StandardCharsets.ISO_8859_1);
        check(!bytes.contains("yet_another_config_lib_v3") && !bytes.contains("net/irisshaders/"),
                "Legacy bootstrap must not introduce unsupported optional integrations");
    }

    private static boolean calls(ClassNode node, String owner, String name) {
        for (Object entry : node.methods) {
            for (AbstractInsnNode instruction : ((org.objectweb.asm.tree.MethodNode) entry).instructions.toArray()) {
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

package com.heihun.toolkits.integration;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Verifies loader-owned discovery without loading Minecraft or optional Mod APIs. */
public final class IntegrationBootstrapAudit {
    private IntegrationBootstrapAudit() { }

    public static void modern(ClassLoader loader, String loaderModListOwner) throws Exception {
        ClassNode bootstrap = read(loader, "com/heihun/toolkits/client/IntegrationBootstrap");
        ClassNode probe = read(loader, "com/heihun/toolkits/client/IntegrationBootstrap$ModListProbe");
        ClassNode manager = read(loader, "com/heihun/toolkits/integration/IntegrationManager");
        check(calls(probe, loaderModListOwner, "isLoaded"), "ModList presence probe is missing");
        check(calls(probe, loaderModListOwner, "getModContainerById"), "ModList version probe is missing");
        check(calls(bootstrap, "com/heihun/toolkits/integration/IntegrationRuntime", "install"),
                "IntegrationRuntime is not installed");
        check(calls(bootstrap, "com/heihun/toolkits/integration/IntegrationCatalog", "forLoader"),
                "Target-specific optional Mod catalog is not selected");
        check(calls(manager, "com/heihun/toolkits/integration/IntegrationVersionRange", "includes"),
                "Detected integration version is not checked against its supported range");
        ClassNode descriptor = read(loader, "com/heihun/toolkits/integration/IntegrationDescriptor");
        check(calls(descriptor, "com/heihun/toolkits/integration/IntegrationVersionRange", "parse"),
                "Integration descriptor does not parse its supported version range");
        String catalogBytes = new String(bytes(loader, "com/heihun/toolkits/integration/IntegrationCatalog"), StandardCharsets.ISO_8859_1);
        check(catalogBytes.contains("[3.6.6,4)") && catalogBytes.contains("[1.0,)"),
                "Built-in integrations do not declare explicit supported version ranges");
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
        check(calls(bootstrap, "com/heihun/toolkits/integration/IntegrationCatalog", "forLoader"),
                "Legacy target must select supported optional integrations from the catalog");
        String bytes = new String(bytes(loader, "com/heihun/toolkits/legacy/IntegrationBootstrap"), StandardCharsets.ISO_8859_1)
                + new String(bytes(loader, "com/heihun/toolkits/legacy/IntegrationBootstrap$LoaderProbe"), StandardCharsets.ISO_8859_1);
        check(!bytes.contains("yet_another_config_lib_v3") && !bytes.contains("net/irisshaders/"),
                "Legacy bootstrap must not introduce unsupported optional integrations");
    }

    public static void yaclScreenGate(ClassLoader loader) throws Exception {
        ClassNode registration = read(loader, "com/heihun/toolkits/client/ConfigScreenRegistration");
        MethodNode method = null;
        for (Object entry : registration.methods) {
            MethodNode candidate = (MethodNode) entry;
            if (candidate.name.equals("register")) method = candidate;
        }
        check(method != null, "Missing YACL registration method");
        int managerStatus = -1;
        int loaderPresence = -1;
        boolean extensionPoint = calls(registration, "net/minecraftforge/fml/ModContainer", "registerExtensionPoint")
                || calls(registration, "net/neoforged/fml/ModContainer", "registerExtensionPoint");
        int index = 0;
        for (AbstractInsnNode instruction : method.instructions.toArray()) {
            if (instruction instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (call.owner.equals("com/heihun/toolkits/integration/IntegrationRuntime")
                        && call.name.equals("status")) managerStatus = index;
                if (call.owner.endsWith("/ModList") && call.name.equals("isLoaded")) loaderPresence = index;
            }
            index++;
        }
        check(managerStatus >= 0 && loaderPresence > managerStatus && extensionPoint,
                "YACL screen registration must follow compatible-version and Loader presence gates");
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

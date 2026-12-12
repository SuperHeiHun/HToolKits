package com.heihun.toolkits.module;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/** Reads compiled ownership and lambda targets, never loads a game/Loader class. */
public final class XaeroBootstrapAudit {
    private static final String ROOT = "com/heihun/toolkits/";
    private XaeroBootstrapAudit() { }

    public static void modern(ClassLoader loader) throws Exception {
        String client = ROOT + "client/";
        ClassNode events = read(loader, client + "ClientModEvents");
        MethodNode setup = method(events, "clientSetup");
        check(countCalls(setup, "enqueueWork", "(Ljava/lang/Runnable;)Ljava/util/concurrent/CompletableFuture;") == 1,
                "Client setup must enqueue one main-thread callback");
        List<Handle> queued = lambdaTargets(setup);
        check(queued.size() == 1 && events.name.equals(queued.get(0).getOwner()), "Follow the enqueued client callback");
        Handle target = queued.get(0);
        MethodNode work = method(events, target.getName(), target.getDesc());
        check(calls(work, client + "BuiltinModuleBootstrap", "initialize", "(Ljava/lang/Runnable;)V") == 1,
                "The queued work must initialize the module manager");
        List<Handle> initialization = lambdaTargets(work);
        check(initialization.size() == 1 && initialization.get(0).getOwner().equals(client + "XaeroMapClient")
                && initialization.get(0).getName().equals("init") && initialization.get(0).getDesc().equals("()V"),
                "The actual Xaero init must run inside module initialization, not another queued callback");
        check(calls(read(loader, client + "XaeroMapClient"), ROOT + "integration/IntegrationRuntime", "status", "(Ljava/lang/String;)Ljava/lang/String;") >= 1,
                "Modern Xaero callbacks must be gated by the compatible Loader probe");
        moduleRegistration(loader, client, 0);
    }

    public static void legacy(ClassLoader loader) throws Exception {
        String legacy = ROOT + "legacy/";
        ClassNode events = read(loader, legacy + "LegacyClientEvents");
        check(calls(method(events, "configureXaero"), ROOT + "compat/xaero/XaeroMapClicks", "configure",
                "(Ljava/util/function/BooleanSupplier;Ljava/util/function/BooleanSupplier;Ljava/util/function/BooleanSupplier;Ljava/lang/Runnable;)V") == 1,
                "Legacy callback configures the existing bridge once");
        check(calls(method(events, "register"), ROOT + "compat/xaero/XaeroMapClicks", "configure", null) == 0,
                "Legacy key/command registration must not configure Xaero again");
        check(calls(events, ROOT + "integration/IntegrationRuntime", "status", "(Ljava/lang/String;)Ljava/lang/String;") >= 1,
                "Legacy Xaero callbacks must be gated by the compatible Loader probe");
        check(calls(method(events, "configureXaero"), ROOT + "legacy/IntegrationBootstrap", "initialize", "()V") == 1,
                "Legacy integration status must be initialized before the callback gate is used");
        MethodNode bootstrap = method(read(loader, legacy + "BuiltinModuleBootstrap"), "initialize");
        int callbackCount = 0;
        for (Handle handle : lambdaTargets(bootstrap)) {
            if (handle.getOwner().equals(events.name) && handle.getName().equals("configureXaero")
                    && handle.getDesc().equals("()V")) callbackCount++;
        }
        check(callbackCount == 1, "Legacy bootstrap supplies one Xaero configuration callback");
        moduleRegistration(loader, legacy, -1);
    }

    private static void moduleRegistration(ClassLoader loader, String prefix, int callbackLocal) throws Exception {
        String module = prefix + "XaeroLifecycleModule";
        MethodNode bootstrap = method(read(loader, prefix + "BuiltinModuleBootstrap"), "initialize");
        check(calls(bootstrap, module, "<init>", "(Ljava/lang/Runnable;)V") == 1, "Register the real Xaero adapter once");
        for (int index = 0; index < bootstrap.instructions.size(); index++) {
            AbstractInsnNode instruction = bootstrap.instructions.get(index);
            if (!(instruction instanceof MethodInsnNode)) continue;
            MethodInsnNode call = (MethodInsnNode) instruction;
            if (!call.owner.equals(module) || !call.name.equals("<init>")) continue;
            AbstractInsnNode next = executable(call.getNext(), true);
            check(next instanceof MethodInsnNode && ((MethodInsnNode) next).owner.equals(ROOT + "module/ModuleRegistry")
                    && ((MethodInsnNode) next).name.equals("register"), "The adapter must be registered, not discarded");
            if (callbackLocal >= 0) {
                AbstractInsnNode previous = executable(call.getPrevious(), false);
                check(previous instanceof VarInsnNode && previous.getOpcode() == Opcodes.ALOAD
                        && ((VarInsnNode) previous).var == callbackLocal, "Pass through the client setup callback");
            }
        }
        MethodNode initialize = method(read(loader, module), "initialize");
        check(calls(initialize, "java/lang/Runnable", "run", "()V") == 1, "Module initialization must execute the callback");
        boolean field = false;
        for (int index = 0; index < initialize.instructions.size(); index++) {
            AbstractInsnNode instruction = initialize.instructions.get(index);
            if (instruction instanceof FieldInsnNode) {
                FieldInsnNode access = (FieldInsnNode) instruction;
                if (access.getOpcode() == Opcodes.GETFIELD && access.owner.equals(module)
                        && access.desc.equals("Ljava/lang/Runnable;")) field = true;
            }
        }
        check(field, "Execute the callback owned by this module instance");
    }

    private static AbstractInsnNode executable(AbstractInsnNode node, boolean forward) {
        while (node != null && node.getOpcode() < 0) node = forward ? node.getNext() : node.getPrevious();
        return node;
    }

    private static List<Handle> lambdaTargets(MethodNode method) {
        List<Handle> targets = new ArrayList<Handle>();
        for (int index = 0; index < method.instructions.size(); index++) {
            AbstractInsnNode instruction = method.instructions.get(index);
            if (!(instruction instanceof InvokeDynamicInsnNode)) continue;
            InvokeDynamicInsnNode dynamic = (InvokeDynamicInsnNode) instruction;
            if (!dynamic.bsm.getOwner().equals("java/lang/invoke/LambdaMetafactory")) continue;
            for (Object argument : dynamic.bsmArgs) if (argument instanceof Handle) targets.add((Handle) argument);
        }
        return targets;
    }

    private static int countCalls(MethodNode method, String name, String descriptor) {
        return calls(method, null, name, descriptor);
    }

    private static int calls(MethodNode method, String owner, String name, String descriptor) {
        int count = 0;
        for (int index = 0; index < method.instructions.size(); index++) {
            AbstractInsnNode instruction = method.instructions.get(index);
            if (!(instruction instanceof MethodInsnNode)) continue;
            MethodInsnNode call = (MethodInsnNode) instruction;
            if ((owner == null || call.owner.equals(owner)) && call.name.equals(name)
                    && (descriptor == null || call.desc.equals(descriptor))) count++;
        }
        return count;
    }

    private static int calls(ClassNode node, String owner, String name, String descriptor) {
        int count = 0;
        for (MethodNode method : node.methods) count += calls(method, owner, name, descriptor);
        return count;
    }

    private static MethodNode method(ClassNode node, String name) {
        return method(node, name, null);
    }

    private static MethodNode method(ClassNode node, String name, String descriptor) {
        for (MethodNode method : node.methods)
            if (method.name.equals(name) && (descriptor == null || method.desc.equals(descriptor))) return method;
        throw new AssertionError("Missing method " + node.name + "." + name);
    }

    private static ClassNode read(ClassLoader loader, String name) throws Exception {
        try (InputStream input = loader.getResourceAsStream(name + ".class")) {
            check(input != null, "Missing bytecode " + name);
            ClassNode node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}

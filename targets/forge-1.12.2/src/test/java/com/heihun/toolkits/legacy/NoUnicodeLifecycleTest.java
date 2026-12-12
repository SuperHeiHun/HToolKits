package com.heihun.toolkits.legacy;

import com.heihun.toolkits.module.ModuleLifecycle;
import com.heihun.toolkits.module.ModuleManager;
import com.heihun.toolkits.module.ModuleRegistry;
import com.heihun.toolkits.module.ModuleRuntimeSide;
import com.heihun.toolkits.module.ModuleSide;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.InputStream;
import java.util.Collections;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.Assert.*;

/** Static ownership audit; it does not initialize Minecraft or the core transformer. */
public class NoUnicodeLifecycleTest {
    @Test public void descriptorIsLegacyClientStartupOnly() {
        NoUnicodeLifecycleModule module = new NoUnicodeLifecycleModule();
        assertEquals("htk:no_unicode", module.descriptor().id());
        assertEquals(ModuleSide.CLIENT, module.descriptor().side());
        assertEquals(ModuleLifecycle.STARTUP_ONLY, module.descriptor().lifecycle());
    }

    @Test public void bootstrapRegistersTheExistingTransformerOwner() throws Exception {
        ClassNode node = read("com/heihun/toolkits/legacy/BuiltinModuleBootstrap");
        boolean registered = false;
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            if (!method.name.equals("initialize")) continue;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (call.owner.equals("com/heihun/toolkits/legacy/NoUnicodeLifecycleModule")
                            && call.name.equals("<init>")) registered = true;
                }
            }
        }
        assertTrue(registered);
    }

    @Test public void cannotPretendToUnloadTheCoreTransformer() {
        ModuleRegistry registry = new ModuleRegistry();
        registry.register(new NoUnicodeLifecycleModule());
        Logger logger = Logger.getLogger("HToolKits.NoUnicodeTest." + System.nanoTime());
        logger.setLevel(Level.OFF);
        ModuleManager manager = new ModuleManager(registry, ModuleRuntimeSide.CLIENT, logger,
                Collections.<Class<?>, Object>emptyMap());
        manager.initialize();
        ModuleManager.ModuleActionResult result = manager.setEnabled("htk:no_unicode", false);
        assertFalse(result.applied());
        assertTrue(result.restartRequired());
    }

    private static ClassNode read(String name) throws Exception {
        try (InputStream input = NoUnicodeLifecycleTest.class.getClassLoader()
                .getResourceAsStream(name + ".class")) {
            assertNotNull(input);
            ClassNode node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        }
    }
}

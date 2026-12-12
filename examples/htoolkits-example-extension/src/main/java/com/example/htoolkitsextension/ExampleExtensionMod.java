package com.example.htoolkitsextension;

import com.heihun.toolkits.extension.ExtensionContext;
import com.heihun.toolkits.extension.ExtensionDescriptor;
import com.heihun.toolkits.extension.ExtensionLifecycle;
import com.heihun.toolkits.extension.ExtensionRuntime;
import com.heihun.toolkits.extension.ExtensionSide;
import com.heihun.toolkits.extension.HtkExtension;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;

/** A normal Forge Mod entrypoint; it does not load a JAR or bypass Forge discovery. */
@Mod(ExampleExtensionMod.MOD_ID)
public final class ExampleExtensionMod {
    public static final String MOD_ID = "htkexample";

    public ExampleExtensionMod() {
        ExtensionRuntime.register(new ExampleExtension());
    }

    private static final class ExampleExtension implements HtkExtension {
        private static final ExtensionDescriptor DESCRIPTOR = new ExtensionDescriptor(
                "htkext:example", "Example Extension", "Experimental HToolKits extension example",
                "0.1.0", "1.0.2", ExtensionSide.COMMON, ExtensionLifecycle.RUNTIME,
                Collections.emptyList());

        @Override public ExtensionDescriptor descriptor() { return DESCRIPTOR; }

        @Override public void initialize(ExtensionContext context) {
            context.logger().info("HToolKits example extension initialized on " + context.runtimeSide());
        }

        @Override public void shutdown(ExtensionContext context) {
            context.logger().info("HToolKits example extension stopped");
        }
    }
}

package com.example.htoolkitsextension;

import com.heihun.toolkits.extension.ExtensionContext;
import com.heihun.toolkits.extension.ExtensionCommand;
import com.heihun.toolkits.extension.ExtensionConfig;
import com.heihun.toolkits.extension.ExtensionDescriptor;
import com.heihun.toolkits.extension.ExtensionEvent;
import com.heihun.toolkits.extension.ExtensionLifecycle;
import com.heihun.toolkits.extension.ExtensionModule;
import com.heihun.toolkits.extension.ExtensionRuntime;
import com.heihun.toolkits.extension.ExtensionSide;
import com.heihun.toolkits.extension.HtkExtension;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;
import java.util.Map;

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
            context.registerModule(new ExtensionModule() {
                @Override public String id() { return "example_module"; }
                @Override public void initialize(ExtensionContext extensionContext) {
                    extensionContext.logger().info("Example module initialized");
                }
                @Override public void shutdown(ExtensionContext extensionContext) {
                    extensionContext.logger().info("Example module stopped");
                }
            });
            context.registerConfig(new ExtensionConfig() {
                @Override public String id() { return "example_config"; }
                @Override public Map<String, String> defaults() {
                    return Collections.singletonMap("enabled", "true");
                }
            });
            context.registerEvent(new ExtensionEvent() {
                @Override public String id() { return "example_event"; }
                @Override public Class<?> eventType() { return Object.class; }
                @Override public void handle(Object event) {
                    context.logger().fine("Example event received: " + event.getClass().getName());
                }
            });
            context.registerCommand(new ExtensionCommand() {
                @Override public String id() { return "example_command"; }
                @Override public String usage() { return "/htkexample"; }
                @Override public String execute(String[] arguments) { return "HToolKits example extension is active"; }
            });
        }

        @Override public void shutdown(ExtensionContext context) {
            context.logger().info("HToolKits example extension stopped");
        }
    }
}

package com.heihun.toolkits.compat.xaero;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.jar.JarFile;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.ClassReader;

/** Explicit archive-only audit. Reads native Xaero bytecode; never loads its classes or starts Minecraft. */
public final class XaeroWaypointNativeAudit {
    private XaeroWaypointNativeAudit() {}

    public static void main(String[] args) throws Exception {
        if (args.length == 0) throw new IllegalArgumentException("Pass actual Xaero World Map JAR paths");
        for (String argument : args) audit(Path.of(argument));
        System.out.println("PASS " + args.length + " native Xaero archives: hover result, native interaction boxes, waypoint validity and menu teleport permissions");
    }

    private static void audit(Path path) throws Exception {
        try (JarFile jar = new JarFile(path.toFile())) {
            ClassNode gui = read(jar, "xaero/map/gui/GuiMap");
            require(gui.fields.stream().anyMatch(f -> f.name.equals("viewed") && f.desc.equals("Lxaero/map/element/HoveredMapElementHolder;")), "GuiMap.viewed");
            MethodNode render = gui.methods.stream().filter(m -> Arrays.stream(m.instructions.toArray())
                    .anyMatch(i -> i instanceof MethodInsnNode call && call.owner.equals("xaero/map/element/MapElementRenderHandler") && call.name.equals("render")))
                    .findFirst().orElseThrow(() -> new AssertionError("Native hover render pipeline missing"));
            require(Arrays.stream(render.instructions.toArray()).anyMatch(i -> i instanceof FieldInsnNode field
                    && field.getOpcode() == Opcodes.PUTFIELD && field.owner.equals(gui.name) && field.name.equals("viewed")), "renderer stores the native hovered result");

            ClassNode holder = read(jar, "xaero/map/element/HoveredMapElementHolder");
            method(holder, "getElement", "()Ljava/lang/Object;");
            require(calls(method(holder, "getRightClickOptions", "()Ljava/util/ArrayList;"), "getRightClickOptions"), "holder delegates native menu construction");
            require(calls(method(holder, "isRightClickValid", "()Z"), "isRightClickValid"), "holder delegates validity");
            ClassNode reader = read(jar, "xaero/map/mods/gui/WaypointReader");
            String waypoint = "Lxaero/map/mods/gui/Waypoint;";
            method(read(jar, "xaero/map/mods/SupportXaeroMinimap"), "waypointExists", "(" + waypoint + ")Z");
            require(read(jar, "xaero/map/mods/SupportMods").fields.stream().anyMatch(f -> f.name.equals("xaeroMinimap")
                    && f.desc.equals("Lxaero/map/mods/SupportXaeroMinimap;") && (f.access & Opcodes.ACC_STATIC) != 0), "native minimap support field");

            MethodNode mapClick = method(gui, "mapClicked", "(III)V");
            require(calls(mapClick, "isRightClickValid") && calls(mapClick, "waypointExists"), "native right-click validity/existence routing");
            MethodNode menu = method(reader, "getRightClickOptions", "(" + waypoint + "Lxaero/map/gui/IRightClickableElement;)Ljava/util/ArrayList;");
            require(Arrays.stream(menu.instructions.toArray()).anyMatch(i -> i instanceof LdcInsnNode value
                    && "gui.xaero_right_click_waypoint_teleport".equals(value.cst)), "native waypoint teleport option key");
            require(calls(method(reader, "isRightClickValid", "(" + waypoint + ")Z"), "waypointExists"), "waypoint validity uses live existence");
            ClassNode teleport = read(jar, "xaero/map/mods/gui/WaypointReader$4");
            require(calls(method(teleport, "isActive", "()Z"), "canTeleport"), "native waypoint world permission gate");
            require(teleport.methods.stream().filter(m -> m.name.equals("onAction")).anyMatch(m -> calls(m, "teleportToWaypoint")), "native waypoint teleport dispatch");
            ClassNode option = read(jar, "xaero/map/gui/dropdown/rightclick/RightClickOption");
            require(option.fields.stream().anyMatch(f -> f.name.equals("name") && f.desc.equals("Ljava/lang/String;")), "native option name");
            MethodNode selected = option.methods.stream().filter(m -> m.name.equals("onSelected")).findFirst().orElseThrow();
            require(calls(selected, "isActive") && calls(selected, "isRightClickValid") && calls(selected, "onAction"), "native guarded onSelected");

            // The range is not a fixed block radius: retain native boxes, icon sizing, optional scale and map zoom.
            MethodNode hover = read(jar, "xaero/map/element/render/ElementReader").methods.stream()
                    .filter(m -> m.name.equals("isHoveredOnMap")).findFirst().orElseThrow();
            for (String name : new String[]{"getBoxScale", "getInteractionBoxLeft", "getInteractionBoxRight", "getInteractionBoxTop", "getInteractionBoxBottom", "getRenderX", "getRenderZ"})
                require(calls(hover, name), "native hover calculation: " + name);
            for (String name : new String[]{"getInteractionBoxLeft", "getInteractionBoxRight", "getInteractionBoxTop", "getInteractionBoxBottom"})
                require(reader.methods.stream().anyMatch(m -> m.name.equals(name)), "native waypoint interaction box: " + name);
            ClassNode handler = read(jar, "xaero/map/element/MapElementRenderHandler");
            require(handler.methods.stream().anyMatch(m -> calls(m, "isHoveredOnMap")), "native hover result is based on reader interaction test");
        }
        System.out.println("PASS " + path.getFileName());
    }
    private static ClassNode read(JarFile jar, String name) throws Exception {
        require(jar.getJarEntry(name + ".class") != null, "Native class missing: " + name);
        try (InputStream input = jar.getInputStream(jar.getJarEntry(name + ".class"))) {
            ClassNode node = new ClassNode(); new ClassReader(input).accept(node, 0); return node;
        }
    }
    private static MethodNode method(ClassNode owner, String name, String desc) {
        return owner.methods.stream().filter(m -> m.name.equals(name) && m.desc.equals(desc)).findFirst()
                .orElseThrow(() -> new AssertionError(owner.name + "." + name + desc));
    }
    private static boolean calls(MethodNode method, String name) {
        return Arrays.stream(method.instructions.toArray()).anyMatch(i -> i instanceof MethodInsnNode call && call.name.equals(name));
    }
    private static void require(boolean condition, String description) { if (!condition) throw new AssertionError(description); }
}

package com.heihun.toolkits.compat.xaero;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Objects;

/** Lazy, reflection-only bridge: no Xaero or Minecraft classes are linked when this mod loads. */
final class XaeroMapAccess {
    private static final String TELEPORT_OPTION = "gui.xaero_right_click_map_teleport";
    private static final String WAYPOINT_TELEPORT_OPTION = "gui.xaero_right_click_waypoint_teleport";
    private static final String WAYPOINT_TYPE = "xaero.map.mods.gui.Waypoint";
    private static final String[] MOUSE = {"mouseBlockPosX", "mouseBlockPosY", "mouseBlockPosZ", "mouseBlockDim", "mouseBlockCoordinateScale"};
    private static final String[] RIGHT_CLICK = {"rightClickX", "rightClickY", "rightClickZ", "rightClickDim", "rightClickCoordinateScale"};
    private final Field[] mouse = new Field[MOUSE.length];
    private final Field[] rightClick = new Field[RIGHT_CLICK.length];
    private final Field[] blocked;
    private final Field[] view;
    private final Field viewed;
    private final Method options;
    private final Method processor;
    private final Method usingTextField;

    XaeroMapAccess(Class<?> type) throws ReflectiveOperationException {
        for (int i = 0; i < mouse.length; i++) {
            mouse[i] = field(type, MOUSE[i]);
            rightClick[i] = field(type, RIGHT_CLICK[i]);
            if (mouse[i].getType() != rightClick[i].getType()) throw new NoSuchFieldException(RIGHT_CLICK[i]);
        }
        blocked = fields(type, "overWaypointsMenu", "overPlayersMenu", "rightClickMenu", "openDropdown", "mapTileSelection");
        view = fields(type, "cameraX", "cameraZ", "scale", "screenScale", "lastViewedMultiworldId");
        viewed = field(type, "viewed");
        options = method(type, "getRightClickOptions", 0);
        processor = method(type, "getMapProcessor", 0);
        usingTextField = method(type, "isUsingTextField", 0);
    }

    Object context(Object screen) throws ReflectiveOperationException {
        for (Field field : blocked) {
            Object value = field.get(screen);
            if (field.getType() == boolean.class ? Boolean.TRUE.equals(value) : value != null) return null;
        }
        if (Boolean.TRUE.equals(usingTextField.invoke(screen))) return null;
        Object mapProcessor = processor.invoke(screen);
        if (mapProcessor == null) return null;
        Object world = method(mapProcessor.getClass(), "getMapWorld", 0).invoke(mapProcessor);
        if (world == null) return null;
        Object[] values = new Object[view.length + 1];
        for (int i = 0; i < view.length; i++) values[i] = view[i].get(screen);
        values[view.length] = mouse[3].get(screen);
        if (values[view.length] == null) return null;
        return new Context(world, values, waypoint(viewed.get(screen)));
    }

    boolean teleport(Object screen, boolean safeMode, boolean nativeSafetyRequired) throws ReflectiveOperationException {
        // Xaero's renderer already resolved the exact interaction box, zoom, visibility and overlap order.
        // viewedOnMousePress is a RIGHT-button snapshot and can be stale during a left double-click.
        Object hovered = viewed.get(screen);
        Object waypoint = waypoint(hovered);
        if (waypoint != null && Boolean.TRUE.equals(invoke(hovered, "isRightClickValid"))) {
            Class<?> support = Class.forName("xaero.map.mods.SupportMods", false, screen.getClass().getClassLoader());
            Object minimap = field(support, "xaeroMinimap").get(null);
            // Match Xaero's right-click routing: stale/removed waypoints fall back to the terrain target.
            if (minimap != null && Boolean.TRUE.equals(invoke(minimap, "waypointExists", waypoint))) {
                return teleportToWaypoint(screen, hovered);
            }
        }
        Object[] previous = new Object[rightClick.length];
        Object[] target = new Object[mouse.length];
        for (int i = 0; i < previous.length; i++) {
            previous[i] = rightClick[i].get(screen);
            target[i] = mouse[i].get(screen);
        }
        try {
            for (int i = 0; i < target.length; i++) rightClick[i].set(screen, target[i]);
            Object entries = options.invoke(screen);
            if (!(entries instanceof Iterable<?>)) throw new IllegalStateException("Unsupported Xaero map menu API");
            for (Object option : (Iterable<?>) entries) {
                if (option != null && TELEPORT_OPTION.equals(field(option.getClass(), "name").get(option))) {
                    // Reuse Xaero's known-height / map-connection rules, not a custom block scan.
                    // Safe mode also applies these safeguards when creative mode would skip them.
                    boolean available = !(safeMode || nativeSafetyRequired) || nativeTargetAvailable(screen, target);
                    if (safeMode && !available) return false;
                    // Use the native selection path, including active/target checks and command/dimension handling.
                    boolean selected = Boolean.TRUE.equals(method(option.getClass(), "onSelected", 1).invoke(option, screen));
                    return selected && available;
                }
            }
            return false; // Xaero did not offer teleport (disabled, missing terrain data, etc.).
        } finally {
            for (int i = 0; i < previous.length; i++) rightClick[i].set(screen, previous[i]);
        }
    }

    private static Object waypoint(Object hovered) throws ReflectiveOperationException {
        if (hovered == null) return null;
        Object element = invoke(hovered, "getElement");
        for (Class<?> type = element == null ? null : element.getClass(); type != null; type = type.getSuperclass()) {
            if (WAYPOINT_TYPE.equals(type.getName())) return element;
        }
        return null; // Do not turn players, claims or other hovered elements into waypoint teleports.
    }

    private static boolean teleportToWaypoint(Object screen, Object hovered) throws ReflectiveOperationException {
        Object entries = invoke(hovered, "getRightClickOptions");
        if (entries == null) return false;
        if (!(entries instanceof Iterable<?>)) throw new IllegalStateException("Unsupported Xaero waypoint menu API");
        for (Object option : (Iterable<?>) entries) {
            if (option != null && WAYPOINT_TELEPORT_OPTION.equals(field(option.getClass(), "name").get(option))) {
                // Menu construction can refresh/remove a waypoint. Native onSelected returns isActive even
                // when its target is no longer valid, so don't report that skipped action as a success.
                if (!Boolean.TRUE.equals(invoke(hovered, "isRightClickValid"))) return false;
                // Native onSelected owns isActive/canTeleport, validity, waypoint world, stored Y/rotation and command handling.
                // Never substitute terrain height/coordinates or fall back to a map teleport after a waypoint refusal.
                return Boolean.TRUE.equals(method(option.getClass(), "onSelected", 1).invoke(option, screen));
            }
        }
        return false;
    }

    private boolean nativeTargetAvailable(Object screen, Object[] target) throws ReflectiveOperationException {
        // 1.12 uses -1 for unknown Y. Modern Minecraft permits negative Y and Xaero uses 32767.
        int unknownY = target[3] instanceof Integer ? -1 : 32767;
        if (target[3] == null || ((Number) target[1]).intValue() == unknownY) return false;
        Object mapProcessor = processor.invoke(screen);
        if (mapProcessor == null) return false;
        Object world = method(mapProcessor.getClass(), "getMapWorld", 0).invoke(mapProcessor);
        if (world == null) return false;
        Object dimension = invoke(world, "getDimension", target[3]);
        if (dimension == null) return false;
        Object playerMap = invoke(world, "getPlayerMapKey");
        if (playerMap == null) return false;
        Object selectedMap = invoke(dimension, "getSelectedMapKeyUnsynced");
        Object connections = invoke(world, "getMapConnections");
        return connections != null && Boolean.TRUE.equals(invoke(connections, "isConnected", playerMap, selectedMap));
    }

    private static Object invoke(Object receiver, String name, Object... arguments) throws ReflectiveOperationException {
        for (Class<?> owner = receiver.getClass(); owner != null; owner = owner.getSuperclass()) {
            for (Method candidate : owner.getDeclaredMethods()) {
                Class<?>[] types = candidate.getParameterTypes();
                if (!candidate.getName().equals(name) || types.length != arguments.length) continue;
                boolean matches = true;
                for (int i = 0; i < types.length; i++) {
                    Class<?> type = types[i] == int.class ? Integer.class : types[i];
                    if (arguments[i] == null ? types[i].isPrimitive() : !type.isInstance(arguments[i])) matches = false;
                }
                if (!matches) continue;
                candidate.setAccessible(true);
                return candidate.invoke(receiver, arguments);
            }
        }
        throw new NoSuchMethodException(receiver.getClass().getName() + "." + name);
    }

    private static Field[] fields(Class<?> type, String... names) throws ReflectiveOperationException {
        Field[] fields = new Field[names.length];
        for (int i = 0; i < names.length; i++) fields[i] = field(type, names[i]);
        return fields;
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> owner = type; owner != null; owner = owner.getSuperclass()) {
            try {
                Field field = owner.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(type.getName() + "." + name);
    }

    private static Method method(Class<?> type, String name, int parameters) throws NoSuchMethodException {
        for (Class<?> owner = type; owner != null; owner = owner.getSuperclass()) {
            for (Method method : owner.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterTypes().length == parameters) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    private static final class Context {
        private final Object world;
        private final Object[] values;
        private final Object waypoint;
        private Context(Object world, Object[] values, Object waypoint) { this.world = world; this.values = values; this.waypoint = waypoint; }
        @Override public boolean equals(Object other) {
            if (!(other instanceof Context)) return false;
            Context context = (Context) other;
            return world == context.world && waypoint == context.waypoint && Arrays.equals(values, context.values);
        }
        @Override public int hashCode() { return Objects.hash(System.identityHashCode(world), System.identityHashCode(waypoint), Arrays.hashCode(values)); }
    }
}

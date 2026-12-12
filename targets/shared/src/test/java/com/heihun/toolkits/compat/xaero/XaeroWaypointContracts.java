package com.heihun.toolkits.compat.xaero;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import xaero.map.mods.gui.Waypoint;

/** Same pure-Java fake API contracts on Java 8, 17 and 21. No actual Xaero/Minecraft classes are loaded. */
public final class XaeroWaypointContracts {
    private XaeroWaypointContracts() {}
    private static void check(boolean value) { if (!value) throw new AssertionError("Xaero waypoint contract failed"); }
    private static boolean pair(XaeroMapClicks clicks, MapScreen map) {
        check(!clicks.click(map, 0, 100, 100, 0));
        return clicks.click(map, 0, 100, 100, 100_000_000L);
    }
    private static void untouched(MapScreen map) {
        check(Arrays.equals(new Object[]{1, 2, 3, "old", 1D}, map.rightClickContext()));
    }
    private static MapScreen waypointMap() { MapScreen map = new MapScreen(); map.viewed = new Hover(new Waypoint()); return map; }

    public static void nativeHoverPrefersWaypointAndLeavesTerrainContextUntouched() {
        MapScreen map = waypointMap(); Hover hovered = map.viewed;
        check(pair(new XaeroMapClicks(), map));
        check(map.waypointActions == 1 && map.groundActions == 0 && map.groundMenus == 0);
        check(map.selected == hovered.element && hovered.menus == 1); untouched(map);
    }
    public static void usesNativeSelectionWithoutAnyIndependentCoordinateRadius() {
        MapScreen map = waypointMap(); map.mouseBlockPosX = 30_000_000; map.mouseBlockPosZ = -30_000_000;
        map.scale = 0.125; map.screenScale = 4;
        check(pair(new XaeroMapClicks(), map)); check(map.selected == map.viewed.element); untouched(map);
    }
    public static void outsideNativeHoverFallsBackToOriginalTerrainRoute() {
        MapScreen map = new MapScreen(); check(pair(new XaeroMapClicks(), map));
        check(map.waypointActions == 0 && map.groundActions == 1 && map.groundMenus == 1); untouched(map);
    }
    public static void currentHoverWinsOverStaleRightButtonSnapshot() {
        MapScreen map = waypointMap(); map.viewedOnMousePress = new Hover(new Waypoint());
        check(pair(new XaeroMapClicks(), map)); check(map.selected == map.viewed.element);
        check(map.viewedOnMousePress.menus == 0); untouched(map);
    }
    public static void staleRightButtonSnapshotAloneDoesNotSnapToOldWaypoint() {
        MapScreen map = new MapScreen(); map.viewedOnMousePress = new Hover(new Waypoint());
        check(pair(new XaeroMapClicks(), map)); check(map.groundActions == 1 && map.waypointActions == 0);
        check(map.viewedOnMousePress.menus == 0); untouched(map);
    }
    public static void invalidOrDeletedNativeWaypointsFollowNativeTerrainFallback() {
        for (boolean deleted : new boolean[]{false, true}) {
            MapScreen map = waypointMap();
            if (deleted) ((Waypoint) map.viewed.element).exists = false; else map.viewed.valid = false;
            check(pair(new XaeroMapClicks(), map)); check(map.groundActions == 1 && map.waypointActions == 0);
            check(map.viewed.menus == 0); untouched(map);
        }
    }
    public static void rejectedWaypointDoesNotFallThroughToGroundAndPlaysOneFailure() {
        MapScreen map = waypointMap(); map.viewed.active = false; AtomicInteger failures = new AtomicInteger();
        XaeroMapClicks clicks = new XaeroMapClicks(() -> true, () -> true, failures::incrementAndGet);
        check(!pair(clicks, map)); check(failures.get() == 1);
        check(map.groundMenus == 0 && map.groundActions == 0 && map.waypointActions == 0); untouched(map);
        check(!clicks.click(map, 0, 100, 100, 200_000_000L)); check(failures.get() == 1);
    }
    public static void unsupportedWaypointOptionsNeverInvokeAnyOtherTeleport() {
        for (String name : new String[]{"gui.xaero_right_click_map_teleport", "other_teleport", "", "gui.xaero_right_click_waypoint_cant_teleport"}) {
            MapScreen map = waypointMap(); map.viewed.option = name;
            check(!pair(new XaeroMapClicks(), map));
            check(map.groundActions == 0 && map.waypointActions == 0 && map.groundMenus == 0); untouched(map);
        }
    }
    public static void waypointUsesItsNativeDataNotUnknownTerrainHeightOrMapSelection() {
        for (int unknown : new int[]{-1, 32767}) {
            MapScreen map = waypointMap(); map.mouseBlockPosY = unknown;
            if (unknown == -1) map.mouseBlockDim = Integer.valueOf(-1);
            map.processor.world.connections.connected = false; // Terrain data is not the waypoint's native world/data.
            check(pair(new XaeroMapClicks(), map)); check(map.waypointActions == 1 && map.groundActions == 0); untouched(map);
        }
    }
    public static void changingHoveredWaypointStartsANewDoubleClickPair() {
        MapScreen map = waypointMap(); XaeroMapClicks clicks = new XaeroMapClicks();
        check(!clicks.click(map, 0, 100, 100, 0)); map.viewed = new Hover(new Waypoint());
        check(!clicks.click(map, 0, 100, 100, 100_000_000L)); check(map.waypointActions == 0);
        check(clicks.click(map, 0, 100, 100, 200_000_000L)); check(map.selected == map.viewed.element);
    }
    public static void nativeHolderCanBeRecreatedWithoutLosingTheWaypointPair() {
        MapScreen map = waypointMap(); XaeroMapClicks clicks = new XaeroMapClicks(); Object point = map.viewed.element;
        check(!clicks.click(map, 0, 100, 100, 0)); map.viewed = new Hover(point);
        check(clicks.click(map, 0, 100, 100, 100_000_000L)); check(map.selected == point);
    }
    public static void playersClaimsAndOtherHoveredElementsAreNotWaypoints() {
        MapScreen map = new MapScreen(); map.viewed = new Hover(new Object());
        check(pair(new XaeroMapClicks(), map)); check(map.groundActions == 1 && map.waypointActions == 0);
        check(map.viewed.menus == 0); untouched(map);
    }
    public static void menusAndInputAreStillExcludedBeforeWaypointSelection() {
        for (int block = 0; block < 3; block++) {
            MapScreen map = waypointMap(); if (block == 0) map.overWaypointsMenu = true;
            if (block == 1) map.rightClickMenu = new Object(); if (block == 2) map.text = true;
            check(!pair(new XaeroMapClicks(), map)); check(map.groundMenus == 0 && map.viewed.menus == 0); untouched(map);
        }
    }
    public static void waypointExceptionPreservesContextAndDisablesOnlyTheOptionalBridge() {
        MapScreen map = waypointMap(); map.viewed.fail = true; AtomicInteger failures = new AtomicInteger();
        XaeroMapClicks clicks = new XaeroMapClicks(() -> true, () -> true, failures::incrementAndGet);
        check(!pair(clicks, map)); check(failures.get() == 1); check(map.groundMenus == 0); untouched(map);
        int builds = map.viewed.menus; map.viewed.fail = false;
        check(!clicks.click(map, 0, 100, 100, 200_000_000L)); check(!clicks.click(map, 0, 100, 100, 250_000_000L));
        check(map.viewed.menus == builds && failures.get() == 2); untouched(map);
    }
    public static void invalidationDuringNativeMenuBuildFailsWithoutTerrainFallback() {
        MapScreen map = waypointMap(); map.viewed.invalidateOnBuild = true;
        AtomicInteger failures = new AtomicInteger();
        check(!pair(new XaeroMapClicks(() -> true, () -> true, failures::incrementAndGet), map));
        check(failures.get() == 1 && map.groundMenus == 0 && map.groundActions == 0 && map.waypointActions == 0);
        untouched(map);
    }

    public static void incompatibleOptionalIntegrationDoesNotInspectOrInvokeNativeMapApi() {
        MapScreen map = waypointMap();
        AtomicInteger availabilityChecks = new AtomicInteger();
        XaeroMapClicks clicks = new XaeroMapClicks(() -> {
            availabilityChecks.incrementAndGet();
            return false;
        }, () -> true, () -> true, () -> { throw new AssertionError("Unavailable Xaero must not play an interaction failure sound"); });
        check(!clicks.click(map, 0, 100, 100, 0));
        check(!clicks.click(map, 0, 100, 100, 100_000_000L));
        check(availabilityChecks.get() == 2);
        check(map.viewed.menus == 0 && map.groundMenus == 0 && map.waypointActions == 0);
        untouched(map);
    }

    private static final class MapScreen {
        private int mouseBlockPosX = 100, mouseBlockPosY = 64, mouseBlockPosZ = 100;
        private Object mouseBlockDim = "overworld";
        private double mouseBlockCoordinateScale = 1;
        private int rightClickX = 1, rightClickY = 2, rightClickZ = 3;
        private Object rightClickDim = "old";
        private double rightClickCoordinateScale = 1;
        private double cameraX, cameraZ, scale = 1, screenScale = 2;
        private String lastViewedMultiworldId = "map";
        private boolean overWaypointsMenu, overPlayersMenu, text;
        private Object rightClickMenu, openDropdown, mapTileSelection;
        private Hover viewed, viewedOnMousePress;
        private final Processor processor = new Processor();
        private int groundMenus, groundActions, waypointActions;
        private Object selected;
        public Processor getMapProcessor() { return processor; }
        public boolean isUsingTextField() { return text; }
        public List<GroundOption> getRightClickOptions() { groundMenus++; return Collections.singletonList(new GroundOption()); }
        Object[] rightClickContext() { return new Object[]{rightClickX, rightClickY, rightClickZ, rightClickDim, rightClickCoordinateScale}; }
    }
    private static final class Hover {
        private final Object element;
        private boolean valid = true, active = true, fail, invalidateOnBuild;
        private int menus;
        private String option = "gui.xaero_right_click_waypoint_teleport";
        Hover(Object element) { this.element = element; }
        public Object getElement() { return element; }
        public boolean isRightClickValid() { return valid; }
        public List<WaypointOption> getRightClickOptions() {
            menus++;
            if (invalidateOnBuild) valid = false;
            return option.isEmpty() ? Collections.<WaypointOption>emptyList() : Collections.singletonList(new WaypointOption(this));
        }
    }
    private static final class WaypointOption {
        private final String name;
        private final Hover target;
        WaypointOption(Hover target) { this.target = target; name = target.option; }
        public boolean onSelected(Object screen) {
            if (!target.active) return false;
            if (!target.valid) return true; // Matches native onSelected: true does not necessarily mean onAction ran.
            if (target.fail) throw new IllegalStateException("Fake native waypoint failure");
            MapScreen map = (MapScreen) screen; map.selected = target.element; map.waypointActions++; return true;
        }
    }
    private static final class GroundOption {
        private final String name = "gui.xaero_right_click_map_teleport";
        public boolean onSelected(Object screen) { ((MapScreen) screen).groundActions++; return true; }
    }
    private static final class Processor {
        private final World world = new World();
        public World getMapWorld() { return world; }
    }
    private static final class World {
        private final Connections connections = new Connections();
        public Object getPlayerMapKey() { return this; }
        public Dimension getDimension(String dimension) { return new Dimension(); }
        public Dimension getDimension(int dimension) { return new Dimension(); }
        public Connections getMapConnections() { return connections; }
    }
    private static final class Dimension { public Object getSelectedMapKeyUnsynced() { return this; } }
    private static final class Connections { private boolean connected = true; public boolean isConnected(Object a, Object b) { return connected; } }
}

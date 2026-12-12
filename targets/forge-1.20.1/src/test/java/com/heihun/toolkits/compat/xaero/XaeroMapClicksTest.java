package com.heihun.toolkits.compat.xaero;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

/** Fake map API only: neither Xaero nor Minecraft is present or started by these tests. */
class XaeroMapClicksTest {
    @Test
    void doubleClickUsesNativeSelectionAndRestoresTheRightClickContext() {
        FakeMap map = new FakeMap();
        XaeroMapClicks clicks = new XaeroMapClicks();
        assertFalse(clicks.click(map, 0, 100, 100, 0));
        assertEquals(0, map.menuBuilds);
        assertTrue(clicks.click(map, 0, 100, 100, 100_000_000));
        assertEquals(1, map.actions);
        assertEquals(1, map.menuBuilds);
        assertArrayEquals(new Object[]{-150, 72, 230, "the_nether", 8.0D}, map.selected);
        assertOriginalContext(map);
        assertFalse(clicks.click(map, 0, 100, 100, 200_000_000));
        assertEquals(1, map.actions);
    }

    @Test
    void incompatibleIntegrationVersionShortCircuitsBeforeOptionalReflection() {
        FakeMap map = new FakeMap();
        AtomicInteger checks = new AtomicInteger();
        XaeroMapClicks clicks = new XaeroMapClicks(() -> { checks.incrementAndGet(); return false; },
                () -> true, () -> true, () -> { throw new AssertionError("No failure sound when integration is disabled"); });
        assertFalse(clicks.click(map, 0, 100, 100, 0));
        assertFalse(clicks.click(map, 0, 100, 100, 100_000_000));
        assertEquals(2, checks.get());
        assertEquals(0, map.menuBuilds);
        assertEquals(0, map.actions);
        assertOriginalContext(map);
    }

    @Test
    void safeModeRejectsXaerosUnknownHeightSentinelForEachGameGeneration() {
        for (int unknownY : new int[]{-1, 32767}) {
            FakeMap map = new FakeMap();
            map.mouseBlockPosY = unknownY;
            if (unknownY == -1) map.mouseBlockDim = Integer.valueOf(-1);
            AtomicInteger sounds = new AtomicInteger();
            assertFalse(doubleClick(new XaeroMapClicks(() -> true, () -> false, sounds::incrementAndGet), map));
            assertEquals(0, map.actions);
            assertEquals(0, map.selections);
            assertEquals(1, sounds.get());
            assertOriginalContext(map);
        }
    }

    @Test
    void modernNegativeHeightsIncludingMinusOneAreNotMistakenForLegacyUnknownY() {
        for (int y : new int[]{-64, -1, 0, 72}) {
            FakeMap map = new FakeMap();
            map.mouseBlockPosY = y;
            assertTrue(doubleClick(new XaeroMapClicks(), map));
            assertEquals(y, map.selected[1]);
            assertOriginalContext(map);
        }
    }

    @Test
    void disablingSafeModeRestoresCreativeNativeUnknownHeightHandling() {
        for (int unknownY : new int[]{-1, 32767}) {
            FakeMap map = new FakeMap();
            map.mouseBlockPosY = unknownY;
            if (unknownY == -1) map.mouseBlockDim = Integer.valueOf(0);
            AtomicInteger sounds = new AtomicInteger();
            assertTrue(doubleClick(new XaeroMapClicks(() -> false, () -> false, sounds::incrementAndGet), map));
            assertEquals(unknownY, map.selected[1]);
            assertEquals(0, sounds.get());
            assertOriginalContext(map);
        }
    }

    @Test
    void safeModeUsesNativeTargetDimensionAndMapConnectionWithoutBlockOrDistanceRestrictions() {
        FakeMap map = new FakeMap();
        map.mouseBlockPosX = 2_000_000;
        map.mouseBlockPosZ = -3_000_000;
        map.mouseBlockDim = Integer.valueOf(-1);
        assertTrue(doubleClick(new XaeroMapClicks(), map));
        assertEquals(Integer.valueOf(-1), map.processor.world.requestedDimension);
        assertArrayEquals(new Object[]{2_000_000, 72, -3_000_000, Integer.valueOf(-1), 8.0D}, map.selected);
        assertOriginalContext(map);
    }

    @Test
    void safeModeRejectsMissingOrUnconnectedNativeMapKeysEvenInCreative() {
        List<Consumer<FakeMap>> unavailable = Arrays.asList(map -> map.processor.world.dimension = null,
                map -> map.processor.world.playerMap = null, map -> map.processor.world.dimension.selectedMap = null,
                map -> map.processor.world.connections.connected = false, map -> map.processor.world.connections = null);
        for (Consumer<FakeMap> invalidate : unavailable) {
            FakeMap map = new FakeMap();
            invalidate.accept(map);
            AtomicInteger sounds = new AtomicInteger();
            assertFalse(doubleClick(new XaeroMapClicks(() -> true, () -> false, sounds::incrementAndGet), map));
            assertEquals(0, map.actions);
            assertEquals(0, map.selections);
            assertEquals(1, sounds.get());
            assertOriginalContext(map);
        }
    }

    @Test
    void safeModeOffDoesNotBypassNativeSurvivalRejectionAndStillPlaysFailureSound() {
        FakeMap map = new FakeMap();
        map.processor.world.connections.connected = false;
        map.nativeReject = true; // Native onAction can return without teleporting while onSelected returns true.
        AtomicInteger sounds = new AtomicInteger();
        assertFalse(doubleClick(new XaeroMapClicks(() -> false, () -> true, sounds::incrementAndGet), map));
        assertEquals(1, map.selections, "With safemode off the original native action still runs");
        assertEquals(0, map.actions);
        assertEquals(1, sounds.get());
        assertOriginalContext(map);
    }

    @Test
    void safeModeSupplierIsReadOnEachAttemptInsteadOfBeingCapturedAtSetup() {
        FakeMap map = new FakeMap();
        map.mouseBlockPosY = 32767;
        boolean[] safeMode = {true};
        AtomicInteger sounds = new AtomicInteger();
        XaeroMapClicks clicks = new XaeroMapClicks(() -> safeMode[0], () -> false, sounds::incrementAndGet);
        assertFalse(doubleClick(clicks, map));
        safeMode[0] = false;
        assertFalse(clicks.click(map, 0, 100, 100, 200_000_000L));
        assertTrue(clicks.click(map, 0, 100, 100, 250_000_000L));
        assertEquals(1, map.actions);
        assertEquals(1, sounds.get());
    }

    @Test
    void failedDoubleClickPlaysOnceButSingleClickTripleClickAndNativeSuccessDoNot() {
        FakeMap map = new FakeMap();
        map.optionName = "gui.xaero_right_click_map_cant_teleport";
        AtomicInteger sounds = new AtomicInteger();
        XaeroMapClicks clicks = new XaeroMapClicks(() -> true, () -> true, sounds::incrementAndGet);
        assertFalse(clicks.click(map, 0, 100, 100, 0));
        assertEquals(0, sounds.get());
        assertFalse(clicks.click(map, 0, 100, 100, 100_000_000L));
        assertEquals(1, sounds.get());
        assertFalse(clicks.click(map, 0, 100, 100, 200_000_000L));
        assertEquals(1, sounds.get());
        map.optionName = "gui.xaero_right_click_map_teleport";
        assertTrue(clicks.click(map, 0, 100, 100, 250_000_000L));
        assertEquals(1, sounds.get());
        assertEquals(1, map.actions);
    }

    @Test
    void brokenSoundCallbackCannotDisableOrCrashNativeTeleport() {
        FakeMap map = new FakeMap();
        map.active = false;
        AtomicInteger sounds = new AtomicInteger();
        XaeroMapClicks clicks = new XaeroMapClicks(() -> true, () -> true, () -> {
            sounds.incrementAndGet();
            throw new IllegalStateException("Test audio failure");
        });
        assertFalse(doubleClick(clicks, map));
        assertFalse(clicks.click(map, 0, 100, 100, 200_000_000L));
        assertFalse(clicks.click(map, 0, 100, 100, 250_000_000L));
        assertEquals(1, sounds.get());
        map.active = true;
        assertFalse(clicks.click(map, 0, 100, 100, 300_000_000L));
        assertTrue(clicks.click(map, 0, 100, 100, 350_000_000L));
    }

    @Test
    void disabledOrUnavailableTeleportOptionsNeverSendAnAction() {
        for (String option : new String[]{"gui.xaero_right_click_map_cant_teleport",
                "gui.xaero_wm_right_click_map_teleport_not_allowed", "other_teleport", ""}) {
            FakeMap map = new FakeMap();
            map.optionName = option;
            AtomicInteger sounds = new AtomicInteger();
            assertFalse(doubleClick(new XaeroMapClicks(() -> false, () -> false, sounds::incrementAndGet), map));
            assertEquals(0, map.actions);
            assertEquals(1, sounds.get());
            assertOriginalContext(map);
        }
    }

    @Test
    void nativeInactiveOptionIsNotForcedActive() {
        FakeMap map = new FakeMap();
        map.active = false;
        AtomicInteger sounds = new AtomicInteger();
        assertFalse(doubleClick(new XaeroMapClicks(() -> true, () -> true, sounds::incrementAndGet), map));
        assertEquals(0, map.actions);
        assertEquals(1, sounds.get());
        assertOriginalContext(map);
    }

    @Test
    void menusDropdownsSelectionsAndTextInputCancelPendingClicks() {
        List<Consumer<FakeMap>> blockers = Arrays.asList(map -> map.overWaypointsMenu = true,
                map -> map.overPlayersMenu = true, map -> map.rightClickMenu = new Object(),
                map -> map.openDropdown = new Object(), map -> map.mapTileSelection = new Object(),
                map -> map.textField = true);
        for (Consumer<FakeMap> block : blockers) {
            FakeMap map = new FakeMap();
            AtomicInteger sounds = new AtomicInteger();
            XaeroMapClicks clicks = new XaeroMapClicks(() -> true, () -> true, sounds::incrementAndGet);
            assertFalse(clicks.click(map, 0, 100, 100, 0));
            block.accept(map);
            assertFalse(clicks.click(map, 0, 100, 100, 1));
            map.clearMenus();
            assertFalse(clicks.click(map, 0, 100, 100, 2));
            assertTrue(clicks.click(map, 0, 100, 100, 3));
            assertEquals(1, map.actions);
            assertEquals(0, sounds.get());
        }
    }

    @Test
    void panningZoomingDimensionAndWorldChangesStartANewPair() {
        List<Consumer<FakeMap>> changes = Arrays.asList(map -> map.cameraX++, map -> map.cameraZ++,
                map -> map.scale *= 2, map -> map.screenScale *= 2, map -> map.mouseBlockDim = "overworld",
                map -> map.lastViewedMultiworldId = "other", map -> map.processor.world = new World());
        for (Consumer<FakeMap> change : changes) {
            FakeMap map = new FakeMap();
            XaeroMapClicks clicks = new XaeroMapClicks();
            assertFalse(clicks.click(map, 0, 100, 100, 0));
            change.accept(map);
            assertFalse(clicks.click(map, 0, 100, 100, 1));
            assertTrue(clicks.click(map, 0, 100, 100, 2));
            assertEquals(1, map.actions);
        }
    }

    @Test
    void unloadedMapOrMissingDimensionCancelsThePairWithoutDisablingFutureClicks() {
        for (boolean missingWorld : new boolean[]{false, true}) {
            FakeMap map = new FakeMap();
            XaeroMapClicks clicks = new XaeroMapClicks();
            assertFalse(clicks.click(map, 0, 100, 100, 0));
            World world = map.processor.world;
            if (missingWorld) map.processor.world = null;
            else map.mouseBlockDim = null;
            assertFalse(clicks.click(map, 0, 100, 100, 1));
            map.processor.world = world;
            map.mouseBlockDim = "the_nether";
            assertFalse(clicks.click(map, 0, 100, 100, 2));
            assertTrue(clicks.click(map, 0, 100, 100, 3));
        }
    }

    @Test
    void rightClickResetsThePairAndDoesNotBuildNativeOptions() {
        FakeMap map = new FakeMap();
        XaeroMapClicks clicks = new XaeroMapClicks();
        assertFalse(clicks.click(map, 0, 100, 100, 0));
        assertFalse(clicks.click(map, 1, 100, 100, 1));
        assertFalse(clicks.click(map, 0, 100, 100, 2));
        assertEquals(0, map.menuBuilds);
        assertEquals(0, map.actions);
        assertOriginalContext(map);
    }

    @Test
    void nativeFailureRestoresFieldsAndDisablesOnlyTheCompatibilityBridge() {
        FakeMap map = new FakeMap();
        map.fail = true;
        AtomicInteger sounds = new AtomicInteger();
        XaeroMapClicks clicks = new XaeroMapClicks(() -> true, () -> true, sounds::incrementAndGet);
        assertFalse(doubleClick(clicks, map));
        assertEquals(1, sounds.get());
        assertOriginalContext(map);
        int builds = map.menuBuilds;
        map.fail = false;
        assertFalse(clicks.click(map, 0, 100, 100, 200_000_000));
        assertFalse(clicks.click(map, 0, 100, 100, 250_000_000));
        assertEquals(builds, map.menuBuilds);
        assertEquals(2, sounds.get());
    }

    @Test
    void missingOrUnsupportedXaeroClassesAreNotRequired() {
        XaeroMapClicks clicks = new XaeroMapClicks();
        assertFalse(clicks.click(null, 0, 100, 100, 0));
        Object unsupportedScreen = new Object();
        assertFalse(clicks.click(unsupportedScreen, 0, 100, 100, 1));
        assertFalse(clicks.click(unsupportedScreen, 0, 100, 100, 2));
        assertTrue(doubleClick(clicks, new FakeMap()));
    }

    private static boolean doubleClick(XaeroMapClicks clicks, FakeMap map) {
        assertFalse(clicks.click(map, 0, 100, 100, 0));
        return clicks.click(map, 0, 100, 100, 100_000_000);
    }

    private static void assertOriginalContext(FakeMap map) {
        assertArrayEquals(new Object[]{1, 2, 3, "old_dimension", 1.0D}, map.rightClickContext());
    }

    private static class BaseScreen { Object openDropdown; }

    private static final class FakeMap extends BaseScreen {
        private int mouseBlockPosX = -150, mouseBlockPosY = 72, mouseBlockPosZ = 230;
        private Object mouseBlockDim = "the_nether";
        private double mouseBlockCoordinateScale = 8;
        private int rightClickX = 1, rightClickY = 2, rightClickZ = 3;
        private Object rightClickDim = "old_dimension";
        private double rightClickCoordinateScale = 1;
        private double cameraX, cameraZ, scale = 1, screenScale = 2;
        private String lastViewedMultiworldId = "world";
        private boolean overWaypointsMenu, overPlayersMenu, textField;
        private Object rightClickMenu, mapTileSelection;
        private Object viewed;
        private final Processor processor = new Processor();
        private int actions, menuBuilds, selections;
        private Object[] selected;
        private boolean active = true, fail, nativeReject;
        private String optionName = "gui.xaero_right_click_map_teleport";

        public Processor getMapProcessor() { return processor; }
        private boolean isUsingTextField() { return textField; }
        public List<Option> getRightClickOptions() {
            menuBuilds++;
            return optionName.isEmpty() ? Collections.emptyList() : Collections.singletonList(new Option(this));
        }
        private Object[] rightClickContext() {
            return new Object[]{rightClickX, rightClickY, rightClickZ, rightClickDim, rightClickCoordinateScale};
        }
        private void clearMenus() {
            overWaypointsMenu = overPlayersMenu = textField = false;
            rightClickMenu = openDropdown = mapTileSelection = null;
        }
    }

    private static final class Processor {
        private World world = new World();
        public Object getMapWorld() { return world; }
    }

    private static final class World {
        private Object playerMap = new Object();
        private Dimension dimension = new Dimension();
        private Connections connections = new Connections();
        private Object requestedDimension;
        public Dimension getDimension(String key) { requestedDimension = key; return dimension; }
        public Dimension getDimension(int key) { requestedDimension = key; return dimension; }
        public Object getPlayerMapKey() { return playerMap; }
        public Connections getMapConnections() { return connections; }
    }

    private static final class Dimension {
        private Object selectedMap = new Object();
        public Object getSelectedMapKeyUnsynced() { return selectedMap; }
    }

    private static final class Connections {
        private boolean connected = true;
        public boolean isConnected(Object player, Object target) { return connected && player != null && target != null; }
    }

    private static final class Option {
        private final String name;
        private final FakeMap map;
        private Option(FakeMap map) { this.map = map; name = map.optionName; }
        public boolean onSelected(Object screen) {
            assertSame(map, screen);
            if (!map.active) return false;
            map.selections++;
            if (map.fail) throw new IllegalStateException("Test native API failure");
            if (map.nativeReject) return true;
            map.selected = map.rightClickContext();
            map.actions++;
            return true;
        }
    }
}

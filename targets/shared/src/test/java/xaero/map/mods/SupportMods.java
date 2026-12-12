package xaero.map.mods;

import xaero.map.mods.gui.Waypoint;

/** Test-only native-name fixture. Must never be included in a distribution JAR. */
public final class SupportMods {
    public static final Minimap xaeroMinimap = new Minimap();
    private SupportMods() {}

    public static final class Minimap {
        public boolean waypointExists(Waypoint waypoint) { return waypoint.exists; }
    }
}

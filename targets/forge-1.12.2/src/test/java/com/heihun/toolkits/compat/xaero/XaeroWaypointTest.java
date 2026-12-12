package com.heihun.toolkits.compat.xaero;

import org.junit.Test;

public class XaeroWaypointTest {
    @Test public void nativePriority() { XaeroWaypointContracts.nativeHoverPrefersWaypointAndLeavesTerrainContextUntouched(); }
    @Test public void nativeRadius() { XaeroWaypointContracts.usesNativeSelectionWithoutAnyIndependentCoordinateRadius(); }
    @Test public void outsideHover() { XaeroWaypointContracts.outsideNativeHoverFallsBackToOriginalTerrainRoute(); }
    @Test public void currentHover() { XaeroWaypointContracts.currentHoverWinsOverStaleRightButtonSnapshot(); }
    @Test public void staleRightClick() { XaeroWaypointContracts.staleRightButtonSnapshotAloneDoesNotSnapToOldWaypoint(); }
    @Test public void invalidWaypoint() { XaeroWaypointContracts.invalidOrDeletedNativeWaypointsFollowNativeTerrainFallback(); }
    @Test public void deniedWaypoint() { XaeroWaypointContracts.rejectedWaypointDoesNotFallThroughToGroundAndPlaysOneFailure(); }
    @Test public void unsupportedOption() { XaeroWaypointContracts.unsupportedWaypointOptionsNeverInvokeAnyOtherTeleport(); }
    @Test public void waypointData() { XaeroWaypointContracts.waypointUsesItsNativeDataNotUnknownTerrainHeightOrMapSelection(); }
    @Test public void changingWaypoint() { XaeroWaypointContracts.changingHoveredWaypointStartsANewDoubleClickPair(); }
    @Test public void sameWaypoint() { XaeroWaypointContracts.nativeHolderCanBeRecreatedWithoutLosingTheWaypointPair(); }
    @Test public void otherElements() { XaeroWaypointContracts.playersClaimsAndOtherHoveredElementsAreNotWaypoints(); }
    @Test public void excludedContexts() { XaeroWaypointContracts.menusAndInputAreStillExcludedBeforeWaypointSelection(); }
    @Test public void nativeFailure() { XaeroWaypointContracts.waypointExceptionPreservesContextAndDisablesOnlyTheOptionalBridge(); }
    @Test public void invalidatedDuringMenuBuild() { XaeroWaypointContracts.invalidationDuringNativeMenuBuildFailsWithoutTerrainFallback(); }
    @Test public void incompatibleIntegration() { XaeroWaypointContracts.incompatibleOptionalIntegrationDoesNotInspectOrInvokeNativeMapApi(); }
}

package com.heihun.toolkits.compat.xaero;

import org.junit.jupiter.api.Test;

class XaeroWaypointTest {
    @Test void nativePriority() { XaeroWaypointContracts.nativeHoverPrefersWaypointAndLeavesTerrainContextUntouched(); }
    @Test void nativeRadius() { XaeroWaypointContracts.usesNativeSelectionWithoutAnyIndependentCoordinateRadius(); }
    @Test void outsideHover() { XaeroWaypointContracts.outsideNativeHoverFallsBackToOriginalTerrainRoute(); }
    @Test void currentHover() { XaeroWaypointContracts.currentHoverWinsOverStaleRightButtonSnapshot(); }
    @Test void staleRightClick() { XaeroWaypointContracts.staleRightButtonSnapshotAloneDoesNotSnapToOldWaypoint(); }
    @Test void invalidWaypoint() { XaeroWaypointContracts.invalidOrDeletedNativeWaypointsFollowNativeTerrainFallback(); }
    @Test void deniedWaypoint() { XaeroWaypointContracts.rejectedWaypointDoesNotFallThroughToGroundAndPlaysOneFailure(); }
    @Test void unsupportedOption() { XaeroWaypointContracts.unsupportedWaypointOptionsNeverInvokeAnyOtherTeleport(); }
    @Test void waypointData() { XaeroWaypointContracts.waypointUsesItsNativeDataNotUnknownTerrainHeightOrMapSelection(); }
    @Test void changingWaypoint() { XaeroWaypointContracts.changingHoveredWaypointStartsANewDoubleClickPair(); }
    @Test void sameWaypoint() { XaeroWaypointContracts.nativeHolderCanBeRecreatedWithoutLosingTheWaypointPair(); }
    @Test void otherElements() { XaeroWaypointContracts.playersClaimsAndOtherHoveredElementsAreNotWaypoints(); }
    @Test void excludedContexts() { XaeroWaypointContracts.menusAndInputAreStillExcludedBeforeWaypointSelection(); }
    @Test void nativeFailure() { XaeroWaypointContracts.waypointExceptionPreservesContextAndDisablesOnlyTheOptionalBridge(); }
    @Test void invalidatedDuringMenuBuild() { XaeroWaypointContracts.invalidationDuringNativeMenuBuildFailsWithoutTerrainFallback(); }
}

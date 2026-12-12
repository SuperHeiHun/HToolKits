package com.heihun.toolkits.freelook;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

public class FreeLookTest {
    @Rule public TemporaryFolder directory = new TemporaryFolder();
    @Test public void inactive() { FreeLookContracts.startsInactiveAndDoesNotConsumeAngles(); }
    @Test public void perspectives() { FreeLookContracts.remembersEveryOriginalPerspectiveWithoutReplacingAnActiveSnapshot(); }
    @Test public void contextReset() { FreeLookContracts.bindsToWorldPlayerAndEligibility(); }
    @Test public void invalidStarts() { FreeLookContracts.rejectsInvalidStarts(); }
    @Test public void sensitivity() { FreeLookContracts.appliesVanillaTurnFactorAndExtraSensitivity(); }
    @Test public void limits() { FreeLookContracts.clampsPitchAndWrapsYaw(); }
    @Test public void invalidMouse() { FreeLookContracts.ignoresNonFiniteInputWithoutCorruptingCamera(); }
    @Test public void firstMouseDelta() { FreeLookContracts.keepsTheFirstMouseDeltaAfterEnable(); }
    @Test public void positioning() { FreeLookContracts.cameraOffsetsMatchMinecraftAxesAndDistance(); }
    @Test public void keyLatch() { FreeLookContracts.keyLatchPreventsHoldRepeatMenuCarryAndAllowsQuickTaps(); }
    @Test public void defaultsAndPersistence() throws Exception { FreeLookContracts.defaultsPersistAndRoundTrip(directory.getRoot().toPath()); }
    @Test public void unknownKeys() throws Exception { FreeLookContracts.preservesUnknownProperties(directory.getRoot().toPath()); }
    @Test public void malformedConfig() throws Exception { FreeLookContracts.invalidReloadPreservesFileAndLiveValues(directory.getRoot().toPath()); }
    @Test public void validation() throws Exception { FreeLookContracts.validatesBoundariesAndNonFiniteValues(); }
    @Test public void drafts() throws Exception { FreeLookContracts.editorDraftsDoNotMutateOrSaveUntilApplied(directory.getRoot().toPath()); }
    @Test public void failedSave() throws Exception { FreeLookContracts.failedSaveDoesNotChangeLiveStateOrLeakTemporaryFiles(directory.getRoot().toPath()); }
}

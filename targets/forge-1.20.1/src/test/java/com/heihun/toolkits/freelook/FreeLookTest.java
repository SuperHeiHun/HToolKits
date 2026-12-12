package com.heihun.toolkits.freelook;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FreeLookTest {
    @TempDir Path directory;
    @Test void inactive() { FreeLookContracts.startsInactiveAndDoesNotConsumeAngles(); }
    @Test void perspectives() { FreeLookContracts.remembersEveryOriginalPerspectiveWithoutReplacingAnActiveSnapshot(); }
    @Test void contextReset() { FreeLookContracts.bindsToWorldPlayerAndEligibility(); }
    @Test void invalidStarts() { FreeLookContracts.rejectsInvalidStarts(); }
    @Test void sensitivity() { FreeLookContracts.appliesVanillaTurnFactorAndExtraSensitivity(); }
    @Test void limits() { FreeLookContracts.clampsPitchAndWrapsYaw(); }
    @Test void invalidMouse() { FreeLookContracts.ignoresNonFiniteInputWithoutCorruptingCamera(); }
    @Test void firstMouseDelta() { FreeLookContracts.keepsTheFirstMouseDeltaAfterEnable(); }
    @Test void positioning() { FreeLookContracts.cameraOffsetsMatchMinecraftAxesAndDistance(); }
    @Test void keyLatch() { FreeLookContracts.keyLatchPreventsHoldRepeatMenuCarryAndAllowsQuickTaps(); }
    @Test void defaultsAndPersistence() throws Exception { FreeLookContracts.defaultsPersistAndRoundTrip(directory); }
    @Test void unknownKeys() throws Exception { FreeLookContracts.preservesUnknownProperties(directory); }
    @Test void malformedConfig() throws Exception { FreeLookContracts.invalidReloadPreservesFileAndLiveValues(directory); }
    @Test void validation() throws Exception { FreeLookContracts.validatesBoundariesAndNonFiniteValues(); }
    @Test void drafts() throws Exception { FreeLookContracts.editorDraftsDoNotMutateOrSaveUntilApplied(directory); }
    @Test void failedSave() throws Exception { FreeLookContracts.failedSaveDoesNotChangeLiveStateOrLeakTemporaryFiles(directory); }
}

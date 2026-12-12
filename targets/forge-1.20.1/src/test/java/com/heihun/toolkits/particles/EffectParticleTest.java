package com.heihun.toolkits.particles;

import org.junit.jupiter.api.Test;

class EffectParticleTest {
    @Test void defaults() { EffectParticleContracts.defaultsAreNoOp(); }
    @Test void ids() { EffectParticleContracts.idsAreValidatedNormalizedAndCopied(); }
    @Test void draft() { EffectParticleContracts.draftsDoNotApplyAndKeepUnavailableModIds(); }
    @Test void filter() { EffectParticleContracts.filtersOnlyChosenVisibleIdsAndPreservesIdentity(); }
    @Test void noOp() { EffectParticleContracts.disablingOrMissingSelectionsPreservesNativeMetadata(); }
    @Test void roundTrip() throws Exception { EffectParticleContracts.settingsRoundTripAndPreserveUnknownProperties(); }
    @Test void badFiles() throws Exception { EffectParticleContracts.badFilesAreNotOverwrittenAndKeepPreviousSnapshot(); }
    @Test void failedSave() throws Exception { EffectParticleContracts.failedSaveDoesNotApplyTheDraft(); }
    @Test void commands() { EffectParticleContracts.commandRequiresARealRegistryEntryAndStrictBoolean(); }
}

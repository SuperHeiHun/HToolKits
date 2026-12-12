package com.heihun.toolkits.particles;

import org.junit.Test;

public class EffectParticleTest {
    @Test public void defaults() { EffectParticleContracts.defaultsAreNoOp(); }
    @Test public void ids() { EffectParticleContracts.idsAreValidatedNormalizedAndCopied(); }
    @Test public void draft() { EffectParticleContracts.draftsDoNotApplyAndKeepUnavailableModIds(); }
    @Test public void filter() { EffectParticleContracts.filtersOnlyChosenVisibleIdsAndPreservesIdentity(); }
    @Test public void noOp() { EffectParticleContracts.disablingOrMissingSelectionsPreservesNativeMetadata(); }
    @Test public void roundTrip() throws Exception { EffectParticleContracts.settingsRoundTripAndPreserveUnknownProperties(); }
    @Test public void badFiles() throws Exception { EffectParticleContracts.badFilesAreNotOverwrittenAndKeepPreviousSnapshot(); }
    @Test public void failedSave() throws Exception { EffectParticleContracts.failedSaveDoesNotApplyTheDraft(); }
    @Test public void commands() { EffectParticleContracts.commandRequiresARealRegistryEntryAndStrictBoolean(); }
}

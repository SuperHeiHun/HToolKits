package com.heihun.toolkits.config.core;

import org.junit.Test;

public class ConfigCoreTest {
    @Test public void keysAndSchema() { ConfigCoreContracts.validatesTypedKeysAndImmutableSchema(); }
    @Test public void detachedCommit() throws Exception { ConfigCoreContracts.defaultsAndDetachedDraftDoNotWriteUntilCommit(); }
    @Test public void validation() throws Exception { ConfigCoreContracts.rejectsInvalidValuesBeforeAnyBackendWrite(); }
    @Test public void unknownBackendValues() throws Exception { ConfigCoreContracts.preservesBackendUnknownValuesOnCommit(); }
    @Test public void backendFailure() throws Exception { ConfigCoreContracts.failedBackendWriteDoesNotSwapLiveSnapshot(); }
    @Test public void tpsBackendFailure() throws Exception { ConfigCoreContracts.failedTabTpsPersistenceDoesNotSwapLiveSnapshot(); }
    @Test public void foreignDraft() throws Exception { ConfigCoreContracts.rejectsDraftsFromAnotherSchema(); }
}

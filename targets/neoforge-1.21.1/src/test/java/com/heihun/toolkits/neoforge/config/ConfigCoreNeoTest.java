package com.heihun.toolkits.neoforge.config;

import com.heihun.toolkits.config.core.ConfigCoreContracts;
import org.junit.jupiter.api.Test;

class ConfigCoreNeoTest {
    @Test void keysAndSchema() { ConfigCoreContracts.validatesTypedKeysAndImmutableSchema(); }
    @Test void detachedCommit() throws Exception { ConfigCoreContracts.defaultsAndDetachedDraftDoNotWriteUntilCommit(); }
    @Test void validation() throws Exception { ConfigCoreContracts.rejectsInvalidValuesBeforeAnyBackendWrite(); }
    @Test void unknownBackendValues() throws Exception { ConfigCoreContracts.preservesBackendUnknownValuesOnCommit(); }
    @Test void backendFailure() throws Exception { ConfigCoreContracts.failedBackendWriteDoesNotSwapLiveSnapshot(); }
    @Test void tpsBackendFailure() throws Exception { ConfigCoreContracts.failedTabTpsPersistenceDoesNotSwapLiveSnapshot(); }
    @Test void foreignDraft() throws Exception { ConfigCoreContracts.rejectsDraftsFromAnotherSchema(); }
}

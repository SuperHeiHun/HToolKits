package com.heihun.toolkits.neoforge.integration;

import com.heihun.toolkits.integration.IntegrationManagerContracts;
import org.junit.jupiter.api.Test;

class IntegrationManagerNeoTest {
    @Test void catalog() { IntegrationManagerContracts.validatesCatalogAndIdentity(); }
    @Test void duplicateRegistration() { IntegrationManagerContracts.rejectsDuplicatesAndFreezesRegistrationAfterResolve(); }
    @Test void absentOptional() { IntegrationManagerContracts.keepsAbsentOptionalDependenciesIsolated(); }
    @Test void sideAndVersion() { IntegrationManagerContracts.sideAndVersionProbeResultsAreExposed(); }
    @Test void failuresAreIsolated() { IntegrationManagerContracts.failedProbeAndInitializationDoNotAbortOtherIntegrations(); }
}

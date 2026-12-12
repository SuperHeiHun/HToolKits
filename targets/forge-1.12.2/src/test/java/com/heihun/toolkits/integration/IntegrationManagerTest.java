package com.heihun.toolkits.integration;

import org.junit.Test;

public class IntegrationManagerTest {
    @Test public void catalog() { IntegrationManagerContracts.validatesCatalogAndIdentity(); }
    @Test public void versionRanges() { IntegrationManagerContracts.versionRangesRespectInclusiveAndExclusiveBounds(); }
    @Test public void duplicateRegistration() { IntegrationManagerContracts.rejectsDuplicatesAndFreezesRegistrationAfterResolve(); }
    @Test public void absentOptional() { IntegrationManagerContracts.keepsAbsentOptionalDependenciesIsolated(); }
    @Test public void sideAndVersion() { IntegrationManagerContracts.sideAndVersionProbeResultsAreExposed(); }
    @Test public void incompatibleVersions() { IntegrationManagerContracts.incompatibleAvailableVersionIsNotInitialized(); }
    @Test public void unknownVersions() { IntegrationManagerContracts.unknownVersionsAreIncompatibleWithoutInitializing(); }
    @Test public void failuresAreIsolated() { IntegrationManagerContracts.failedProbeAndInitializationDoNotAbortOtherIntegrations(); }
}

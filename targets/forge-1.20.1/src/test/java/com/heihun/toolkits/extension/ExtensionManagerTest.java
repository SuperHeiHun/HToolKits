package com.heihun.toolkits.extension;

import org.junit.jupiter.api.Test;

class ExtensionManagerTest {
    @Test void identityAndFreeze() { ExtensionManagerContracts.validatesIdentityAndRegistryFreeze(); }
    @Test void dependenciesAndHost() { ExtensionManagerContracts.resolvesDependenciesAndHostVersion(); }
    @Test void sideAndMissingDependency() { ExtensionManagerContracts.sideAndMissingDependencyAreIsolated(); }
    @Test void cycles() { ExtensionManagerContracts.cyclesAreRejectedWithoutStoppingIndependentRoots(); }
    @Test void failureAndCleanup() { ExtensionManagerContracts.initializationFailureIsolatedAndResourcesClosed(); }
    @Test void dependencyFailure() { ExtensionManagerContracts.failedDependencyPreventsConsumerInitialization(); }
    @Test void pendingDiscovery() { ExtensionManagerContracts.runtimeDiscoveryUsesPendingRegistrations(); }
}

package com.heihun.toolkits.extension;

import org.junit.Test;

public class ExtensionManagerLegacyTest {
    @Test public void identityAndFreeze() { ExtensionManagerContracts.validatesIdentityAndRegistryFreeze(); }
    @Test public void dependenciesAndHost() { ExtensionManagerContracts.resolvesDependenciesAndHostVersion(); }
    @Test public void sideAndMissingDependency() { ExtensionManagerContracts.sideAndMissingDependencyAreIsolated(); }
    @Test public void cycles() { ExtensionManagerContracts.cyclesAreRejectedWithoutStoppingIndependentRoots(); }
    @Test public void failureAndCleanup() { ExtensionManagerContracts.initializationFailureIsolatedAndResourcesClosed(); }
    @Test public void dependencyFailure() { ExtensionManagerContracts.failedDependencyPreventsConsumerInitialization(); }
    @Test public void pendingDiscovery() { ExtensionManagerContracts.runtimeDiscoveryUsesPendingRegistrations(); }
}

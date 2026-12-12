package com.heihun.toolkits.extension;

import org.junit.Test;

public class ExtensionManagerLegacyTest {
    @Test public void identityAndFreeze() { ExtensionManagerContracts.validatesIdentityAndRegistryFreeze(); }
    @Test public void dependenciesAndHost() { ExtensionManagerContracts.resolvesDependenciesAndHostVersion(); }
    @Test public void sideAndMissingDependency() { ExtensionManagerContracts.sideAndMissingDependencyAreIsolated(); }
    @Test public void cycles() { ExtensionManagerContracts.cyclesAreRejectedWithoutStoppingIndependentRoots(); }
    @Test public void failureAndCleanup() { ExtensionManagerContracts.initializationFailureIsolatedAndResourcesClosed(); }
    @Test public void dependencyFailure() { ExtensionManagerContracts.failedDependencyPreventsConsumerInitialization(); }
    @Test public void contributionRegistrationAndCleanup() { ExtensionManagerContracts.contributionRegistrationAndLifecycleCleanup(); }
    @Test public void shutdownFailureContinuesCleanup() { ExtensionManagerContracts.shutdownFailureStillContinuesAndClosesAllResources(); }
    @Test public void partialModuleStartIsCleaned() { ExtensionManagerContracts.partiallyInitializedModuleGetsShutdownAndContextCannotRegisterAfterClose(); }
    @Test public void duplicateConstructorRegistrationIsIsolated() { ExtensionManagerContracts.extensionFailureDoesNotEscapeNormalModConstructorRegistration(); }
    @Test public void pendingDiscovery() { ExtensionManagerContracts.runtimeDiscoveryUsesPendingRegistrations(); }
}

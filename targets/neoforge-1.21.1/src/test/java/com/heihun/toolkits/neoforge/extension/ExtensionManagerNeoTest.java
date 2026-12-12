package com.heihun.toolkits.neoforge.extension;

import com.heihun.toolkits.extension.ExtensionManagerContracts;
import org.junit.jupiter.api.Test;

class ExtensionManagerNeoTest {
    @Test void identityAndFreeze() { ExtensionManagerContracts.validatesIdentityAndRegistryFreeze(); }
    @Test void dependenciesAndHost() { ExtensionManagerContracts.resolvesDependenciesAndHostVersion(); }
    @Test void sideAndMissingDependency() { ExtensionManagerContracts.sideAndMissingDependencyAreIsolated(); }
    @Test void cycles() { ExtensionManagerContracts.cyclesAreRejectedWithoutStoppingIndependentRoots(); }
    @Test void failureAndCleanup() { ExtensionManagerContracts.initializationFailureIsolatedAndResourcesClosed(); }
    @Test void dependencyFailure() { ExtensionManagerContracts.failedDependencyPreventsConsumerInitialization(); }
    @Test void contributionRegistrationAndCleanup() { ExtensionManagerContracts.contributionRegistrationAndLifecycleCleanup(); }
    @Test void shutdownFailureContinuesCleanup() { ExtensionManagerContracts.shutdownFailureStillContinuesAndClosesAllResources(); }
    @Test void partialModuleStartIsCleaned() { ExtensionManagerContracts.partiallyInitializedModuleGetsShutdownAndContextCannotRegisterAfterClose(); }
    @Test void duplicateConstructorRegistrationIsIsolated() { ExtensionManagerContracts.extensionFailureDoesNotEscapeNormalModConstructorRegistration(); }
    @Test void pendingDiscovery() { ExtensionManagerContracts.runtimeDiscoveryUsesPendingRegistrations(); }
}

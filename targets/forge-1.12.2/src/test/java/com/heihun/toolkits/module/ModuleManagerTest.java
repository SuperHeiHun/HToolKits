package com.heihun.toolkits.module;

import org.junit.Test;

public class ModuleManagerTest {
    @Test public void validatesIdentityAndVersions() { ModuleManagerContracts.validatesIdsVersionsAndDuplicateDependencies(); }
    @Test public void legacyCatalog() { ModuleManagerContracts.keepsLegacyOnlyModulesOutOfModernCatalogs(); }
    @Test public void duplicateIdsFreezeRegistry() { ModuleManagerContracts.rejectsDuplicateModuleIdsAndFreezesAfterManagerCreation(); }
    @Test public void dependencyOrderAndServices() { ModuleManagerContracts.resolvesDependenciesBeforeConsumersAndProvidesTypedServices(); }
    @Test public void dependencyValidation() { ModuleManagerContracts.rejectsMissingAndIncompatibleRequiredDependencies(); }
    @Test public void dependencyFailurePropagation() { ModuleManagerContracts.propagatesUnresolvableRequiredDependenciesBeforeInitialization(); }
    @Test public void cycles() { ModuleManagerContracts.detectsRequiredDependencyCyclesBeforeInitialization(); }
    @Test public void runtimeSide() { ModuleManagerContracts.filtersSideAndDoesNotPermitCrossSideActivation(); }
    @Test public void isolatedFailure() { ModuleManagerContracts.isolatesNormalInitializationFailureAndCleansPartialResources(); }
    @Test public void protectionFailure() { ModuleManagerContracts.protectionCriticalInitializationFailureFailsFast(); }
    @Test public void runtimeLifecycle() { ModuleManagerContracts.runtimeEnableDisableOwnsResourcesAndProtectsDependencies(); }
    @Test public void startupLifecycle() { ModuleManagerContracts.startupOnlyModulesReportRestartInsteadOfPretendingToUnload(); }
    @Test public void reloadAndShutdown() { ModuleManagerContracts.reloadAndShutdownFollowOwnershipOrder(); }
    @Test public void resourceCleanup() { ModuleManagerContracts.closesOwnedResourcesInReverseOrderExactlyOnce(); }
    @Test public void runtimeFacadeGate() { ModuleManagerContracts.runtimeFacadeGatesAndRestoresModuleBehavior(); }
}

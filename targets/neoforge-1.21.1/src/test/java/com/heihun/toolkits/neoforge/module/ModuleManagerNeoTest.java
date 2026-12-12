package com.heihun.toolkits.neoforge.module;

import com.heihun.toolkits.module.ModuleManagerContracts;
import org.junit.jupiter.api.Test;

class ModuleManagerNeoTest {
    @Test void validatesIdentityAndVersions() { ModuleManagerContracts.validatesIdsVersionsAndDuplicateDependencies(); }
    @Test void legacyCatalog() { ModuleManagerContracts.keepsLegacyOnlyModulesOutOfModernCatalogs(); }
    @Test void duplicateIdsFreezeRegistry() { ModuleManagerContracts.rejectsDuplicateModuleIdsAndFreezesAfterManagerCreation(); }
    @Test void dependencyOrderAndServices() { ModuleManagerContracts.resolvesDependenciesBeforeConsumersAndProvidesTypedServices(); }
    @Test void dependencyValidation() { ModuleManagerContracts.rejectsMissingAndIncompatibleRequiredDependencies(); }
    @Test void dependencyFailurePropagation() { ModuleManagerContracts.propagatesUnresolvableRequiredDependenciesBeforeInitialization(); }
    @Test void cycles() { ModuleManagerContracts.detectsRequiredDependencyCyclesBeforeInitialization(); }
    @Test void runtimeSide() { ModuleManagerContracts.filtersSideAndDoesNotPermitCrossSideActivation(); }
    @Test void isolatedFailure() { ModuleManagerContracts.isolatesNormalInitializationFailureAndCleansPartialResources(); }
    @Test void protectionFailure() { ModuleManagerContracts.protectionCriticalInitializationFailureFailsFast(); }
    @Test void runtimeLifecycle() { ModuleManagerContracts.runtimeEnableDisableOwnsResourcesAndProtectsDependencies(); }
    @Test void startupLifecycle() { ModuleManagerContracts.startupOnlyModulesReportRestartInsteadOfPretendingToUnload(); }
    @Test void reloadAndShutdown() { ModuleManagerContracts.reloadAndShutdownFollowOwnershipOrder(); }
    @Test void resourceCleanup() { ModuleManagerContracts.closesOwnedResourcesInReverseOrderExactlyOnce(); }
    @Test void runtimeFacadeGate() { ModuleManagerContracts.runtimeFacadeGatesAndRestoresModuleBehavior(); }
}

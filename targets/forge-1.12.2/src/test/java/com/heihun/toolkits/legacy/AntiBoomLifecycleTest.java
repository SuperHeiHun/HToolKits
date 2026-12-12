package com.heihun.toolkits.legacy;

import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ProtectionLifecycleContracts;
import org.junit.Test;

public class AntiBoomLifecycleTest {
    @Test public void descriptorAndOneTimeInitialization() { ProtectionLifecycleContracts.descriptorAndOneTimeInitialization(LegacyCommonModuleBootstrap.AntiBoomLifecycleModule::new); }
    @Test public void startupOnly() { ProtectionLifecycleContracts.startupOnlyCannotBeDisabled(LegacyCommonModuleBootstrap.AntiBoomLifecycleModule::new); }
    @Test public void exceptionFailsFast() { ProtectionLifecycleContracts.initializationFailureFailsFast(LegacyCommonModuleBootstrap.AntiBoomLifecycleModule::new); }
    @Test public void linkageFailureFailsFast() { ProtectionLifecycleContracts.linkageFailureFailsFast(LegacyCommonModuleBootstrap.AntiBoomLifecycleModule::new); }
}

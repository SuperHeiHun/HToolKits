package com.heihun.toolkits.client;

import com.heihun.toolkits.module.XaeroLifecycleContracts;
import org.junit.jupiter.api.Test;

class XaeroLifecycleModuleTest {
    @Test void initializeAndReload() { XaeroLifecycleContracts.initializesOnceAndDoesNotRegisterAgainOnReload(XaeroLifecycleModule::new); }
    @Test void startupOnly() { XaeroLifecycleContracts.refusesRuntimeUnload(XaeroLifecycleModule::new); }
    @Test void isolatedException() { XaeroLifecycleContracts.isolatesFailure(XaeroLifecycleModule::new, new IllegalStateException("callback failed")); }
    @Test void isolatedLinkageFailure() { XaeroLifecycleContracts.isolatesFailure(XaeroLifecycleModule::new, new NoClassDefFoundError("optional API")); }
    @Test void clientOnly() { XaeroLifecycleContracts.neverRunsOnServer(XaeroLifecycleModule::new); }
    @Test void requiresCallback() { XaeroLifecycleContracts.rejectsMissingCallback(XaeroLifecycleModule::new); }
}

package com.heihun.toolkits.legacy;

import com.heihun.toolkits.module.XaeroBootstrapAudit;
import com.heihun.toolkits.module.XaeroLifecycleContracts;
import org.junit.Test;

public class XaeroLifecycleModuleTest {
    @Test public void initializeAndReload() { XaeroLifecycleContracts.initializesOnceAndDoesNotRegisterAgainOnReload(XaeroLifecycleModule::new); }
    @Test public void startupOnly() { XaeroLifecycleContracts.refusesRuntimeUnload(XaeroLifecycleModule::new); }
    @Test public void isolatedException() { XaeroLifecycleContracts.isolatesFailure(XaeroLifecycleModule::new, new IllegalStateException("callback failed")); }
    @Test public void isolatedLinkageFailure() { XaeroLifecycleContracts.isolatesFailure(XaeroLifecycleModule::new, new NoClassDefFoundError("optional API")); }
    @Test public void clientOnly() { XaeroLifecycleContracts.neverRunsOnServer(XaeroLifecycleModule::new); }
    @Test public void requiresCallback() { XaeroLifecycleContracts.rejectsMissingCallback(XaeroLifecycleModule::new); }
    @Test public void callbackOwnership() throws Exception { XaeroBootstrapAudit.legacy(getClass().getClassLoader()); }
}

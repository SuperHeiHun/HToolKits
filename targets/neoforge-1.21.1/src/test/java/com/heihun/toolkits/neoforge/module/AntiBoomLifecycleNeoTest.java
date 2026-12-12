package com.heihun.toolkits.neoforge.module;

import com.heihun.toolkits.module.HtkModule;
import com.heihun.toolkits.module.ProtectionLifecycleContracts;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.util.function.Function;

class AntiBoomLifecycleNeoTest {
    @Test void descriptorAndOneTimeInitialization() { ProtectionLifecycleContracts.descriptorAndOneTimeInitialization(factory()); }
    @Test void startupOnly() { ProtectionLifecycleContracts.startupOnlyCannotBeDisabled(factory()); }
    @Test void exceptionFailsFast() { ProtectionLifecycleContracts.initializationFailureFailsFast(factory()); }
    @Test void linkageFailureFailsFast() { ProtectionLifecycleContracts.linkageFailureFailsFast(factory()); }

    private static Function<Runnable, HtkModule> factory() {
        return callback -> {
            try {
                Class<?> type = Class.forName("com.heihun.toolkits.CommonModuleBootstrap$AntiBoomLifecycleModule");
                Constructor<?> constructor = type.getDeclaredConstructor(Runnable.class);
                constructor.setAccessible(true);
                return (HtkModule) constructor.newInstance(callback);
            } catch (ReflectiveOperationException error) {
                throw new AssertionError(error);
            }
        };
    }
}

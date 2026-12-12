package com.heihun.toolkits.antiboom;

import com.heihun.toolkits.module.ProtectionLifecycleContracts;
import com.heihun.toolkits.module.HtkModule;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.function.Function;

class AntiBoomLifecycleModuleTest {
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

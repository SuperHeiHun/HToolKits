package com.heihun.toolkits.client;

import com.heihun.toolkits.integration.IntegrationCatalog;
import com.heihun.toolkits.integration.IntegrationDescriptor;
import com.heihun.toolkits.integration.IntegrationManager;
import com.heihun.toolkits.integration.IntegrationLoader;
import com.heihun.toolkits.integration.IntegrationProbe;
import com.heihun.toolkits.integration.IntegrationRuntime;
import com.heihun.toolkits.integration.IntegrationSide;
import com.heihun.toolkits.integration.ProbeResult;
import net.neoforged.fml.ModList;

import java.util.logging.Logger;

/** NeoForge-owned optional integration discovery; never links a third-party API class. */
public final class IntegrationBootstrap {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Integrations.NeoForge");
    private static IntegrationManager manager;

    private IntegrationBootstrap() { }

    public static synchronized void initialize() {
        if (manager != null) return;
        manager = new IntegrationManager(IntegrationSide.CLIENT, LOGGER);
        for (IntegrationDescriptor descriptor : IntegrationCatalog.forLoader(IntegrationLoader.NEOFORGE_1_21_1))
            manager.register(descriptor, new ModListProbe());
        manager.resolve();
        IntegrationRuntime.install(manager);
    }

    static IntegrationManager managerForTests() { return manager; }

    private static final class ModListProbe implements IntegrationProbe {
        @Override public ProbeResult probe(IntegrationDescriptor descriptor) {
            if (!ModList.get().isLoaded(descriptor.optionalModId())) return ProbeResult.absent("Not installed");
            String version = ModList.get().getModContainerById(descriptor.optionalModId())
                    .map(container -> container.getModInfo().getVersion().toString()).orElse("");
            return ProbeResult.available(version);
        }

        @Override public void initialize(IntegrationDescriptor descriptor) {
            // Actual hooks retain their existing Mixin/reflection/config boundaries.
        }
    }
}

package com.heihun.toolkits.legacy;

import com.heihun.toolkits.integration.IntegrationDescriptor;
import com.heihun.toolkits.integration.IntegrationManager;
import com.heihun.toolkits.integration.IntegrationLoader;
import com.heihun.toolkits.integration.IntegrationProbe;
import com.heihun.toolkits.integration.IntegrationRuntime;
import com.heihun.toolkits.integration.IntegrationSide;
import com.heihun.toolkits.integration.ProbeResult;
import net.minecraftforge.fml.common.Loader;

import java.util.logging.Logger;

/** Legacy optional integration discovery; 1.12.2 exposes only its existing Xaero bridge. */
public final class IntegrationBootstrap {
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Integrations.Legacy");
    private static IntegrationManager manager;

    private IntegrationBootstrap() { }

    public static synchronized void initialize() {
        if (manager != null) return;
        manager = new IntegrationManager(IntegrationSide.CLIENT, LOGGER);
        for (IntegrationDescriptor descriptor : com.heihun.toolkits.integration.IntegrationCatalog
                .forLoader(IntegrationLoader.FORGE_1_12_2))
            manager.register(descriptor, new LoaderProbe());
        manager.resolve();
        IntegrationRuntime.install(manager);
    }

    static IntegrationManager managerForTests() { return manager; }

    private static final class LoaderProbe implements IntegrationProbe {
        @Override public ProbeResult probe(IntegrationDescriptor descriptor) {
            if (!Loader.isModLoaded(descriptor.optionalModId())) return ProbeResult.absent("Not installed");
            net.minecraftforge.fml.common.ModContainer container = Loader.instance().getIndexedModList()
                    .get(descriptor.optionalModId());
            return ProbeResult.available(container == null ? "" : container.getVersion());
        }

        @Override public void initialize(IntegrationDescriptor descriptor) {
            // The existing reflection bridge and startup-only lifecycle own actual setup.
        }
    }
}

package com.heihun.toolkits.legacy.core;

import net.minecraftforge.fml.relauncher.Side;
import org.junit.Test;
import static org.junit.Assert.*;

/** Checks registration without launching Forge, Minecraft or a dedicated server. */
public class LegacyLoadingPluginTest {
    @Test
    public void clientAddsFontTransformerWithoutReplacingExistingHooks() {
        assertArrayEquals(new String[]{"com.heihun.toolkits.legacy.core.LegacyTransformer",
                "com.heihun.toolkits.legacy.core.LanguageManagerTransformer",
                "com.heihun.toolkits.legacy.core.FreeLookTransformer",
                "com.heihun.toolkits.legacy.core.EffectParticleTransformer",
                "com.heihun.toolkits.legacy.antiboom.AntiBoomTransformer"}, LegacyLoadingPlugin.transformersFor(Side.CLIENT));
    }

    @Test
    public void serverAndUnknownSideKeepOriginalRegistrationPlusAntiBoom() {
        for (Side side : new Side[]{Side.SERVER, null})
            assertArrayEquals(new String[]{"com.heihun.toolkits.legacy.core.LegacyTransformer",
                    "com.heihun.toolkits.legacy.antiboom.AntiBoomTransformer"}, LegacyLoadingPlugin.transformersFor(side));
    }
}

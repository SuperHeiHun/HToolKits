package com.heihun.toolkits.legacy.core;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.MCVersion;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.SortingIndex;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.TransformerExclusions;

import java.util.Map;

@MCVersion("1.12.2")
@SortingIndex(1001)
@TransformerExclusions({"com.heihun.toolkits.legacy."})
public final class LegacyLoadingPlugin implements IFMLLoadingPlugin {
    @Override
    public String[] getASMTransformerClass() {
        return transformersFor(FMLLaunchHandler.side());
    }

    static String[] transformersFor(Side side) {
        // AntiBoom protection is a server-side feature, so its transformer is
        // registered on both sides; the font patch stays client-only.
        if (side == Side.CLIENT) {
            return new String[]{"com.heihun.toolkits.legacy.core.LegacyTransformer",
                    "com.heihun.toolkits.legacy.core.LanguageManagerTransformer",
                    "com.heihun.toolkits.legacy.core.FreeLookTransformer",
                    "com.heihun.toolkits.legacy.core.EffectParticleTransformer",
                    "com.heihun.toolkits.legacy.antiboom.AntiBoomTransformer"};
        }
        return new String[]{"com.heihun.toolkits.legacy.core.LegacyTransformer",
                "com.heihun.toolkits.legacy.antiboom.AntiBoomTransformer"};
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}

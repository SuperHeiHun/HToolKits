package com.heihun.toolkits.client.particles;

import com.heihun.toolkits.particles.EffectParticleFilter;
import com.heihun.toolkits.particles.EffectParticleSettings;
import com.heihun.toolkits.module.BuiltinModuleRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Modern frontend. Only the local player's particle metadata reads are filtered, never written. */
public final class EffectParticlesClient {
    private static EffectParticleSettings settings;
    private EffectParticlesClient() {}

    public static EffectParticleSettings settings() {
        if (settings == null) {
            settings = new EffectParticleSettings(Minecraft.getInstance().gameDirectory.toPath()
                    .resolve("config").resolve(EffectParticleSettings.FILE_NAME));
            try { settings.load(); }
            catch (IOException | IllegalArgumentException error) {
                Logger.getLogger("HToolKits.EffectParticles").log(Level.WARNING,
                        "Could not load effect particle settings; preserving file, using defaults", error);
            }
        }
        return settings;
    }

    public static void configure(EffectParticleSettings.Values values) {
        try { settings().apply(values); }
        catch (IOException error) { throw new UncheckedIOException("Could not save effect particle settings", error); }
    }

    public static List<MobEffectInstance> remaining(LivingEntity entity) {
        if (!BuiltinModuleRuntime.isEnabled("htk:particle_control")) return null;
        if (!entity.level().isClientSide || entity != Minecraft.getInstance().player) return null;
        return EffectParticleFilter.remaining(entity.getActiveEffects(), settings().values(),
                EffectRegistry::id, MobEffectInstance::isVisible);
    }
}

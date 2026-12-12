package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.particles.EffectParticlesClient;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.List;

/** Rebuild only the local particle read, retaining each surviving effect's native particle factory. */
@Mixin(LivingEntity.class)
public abstract class EffectParticlesMixin {
    @Shadow @Final private static EntityDataAccessor<List<ParticleOptions>> DATA_EFFECT_PARTICLES;
    @Shadow @Final private static EntityDataAccessor<Boolean> DATA_EFFECT_AMBIENCE_ID;

    @Redirect(method = "tickEffects", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/network/syncher/SynchedEntityData;get(Lnet/minecraft/network/syncher/EntityDataAccessor;)Ljava/lang/Object;"), require = 2, allow = 2)
    private Object htoolkits$particleMetadata(SynchedEntityData data, EntityDataAccessor<?> key) {
        Object original = data.get(key);
        if (key != DATA_EFFECT_PARTICLES && key != DATA_EFFECT_AMBIENCE_ID) return original;
        LivingEntity entity = (LivingEntity) (Object) this;
        List<MobEffectInstance> remaining = EffectParticlesClient.remaining(entity);
        if (remaining == null) return original;
        if (key == DATA_EFFECT_AMBIENCE_ID) return LivingEntity.areAllEffectsAmbient(remaining);
        List<ParticleOptions> particles = new ArrayList<>();
        for (MobEffectInstance effect : remaining) {
            // Do not re-post server-side modification events on the client. The instance delegates to the effect's factory.
            particles.add(effect.getParticleOptions());
        }
        return particles;
    }
}

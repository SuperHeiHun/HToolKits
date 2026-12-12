package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.particles.EffectParticlesClient;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/** Only change particle metadata reads in tickEffects. Effect ticking, icons and synced data are untouched. */
@Mixin(LivingEntity.class)
public abstract class EffectParticlesMixin {
    @Shadow @Final private static EntityDataAccessor<Integer> DATA_EFFECT_COLOR_ID;
    @Shadow @Final private static EntityDataAccessor<Boolean> DATA_EFFECT_AMBIENCE_ID;

    @Redirect(method = "tickEffects", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/network/syncher/SynchedEntityData;get(Lnet/minecraft/network/syncher/EntityDataAccessor;)Ljava/lang/Object;"), require = 2, allow = 2)
    private Object htoolkits$particleMetadata(SynchedEntityData data, EntityDataAccessor<?> key) {
        Object original = data.get(key);
        if (key != DATA_EFFECT_COLOR_ID && key != DATA_EFFECT_AMBIENCE_ID) return original;
        List<MobEffectInstance> remaining = EffectParticlesClient.remaining((LivingEntity) (Object) this);
        if (remaining == null) return original;
        if (key == DATA_EFFECT_COLOR_ID) return remaining.isEmpty() ? 0 : PotionUtils.getColor(remaining);
        return LivingEntity.areAllEffectsAmbient(remaining);
    }
}

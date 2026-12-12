package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.ClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = FogRenderer.class, remap = false)
public abstract class FogRendererMixin {
    @Redirect(method = "setupColor", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z"),
            require = 2, allow = 2)
    private static boolean gamma$visualNightVision(LivingEntity entity, Holder<MobEffect> effect) {
        return (entity == Minecraft.getInstance().player && effect == MobEffects.NIGHT_VISION
                && ClientState.isNightVisionRuntimeEnabled()) || entity.hasEffect(effect);
    }

    @Redirect(method = "setupColor", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"),
            require = 1, allow = 1)
    private static float gamma$steadyNightVision(LivingEntity entity, float partialTick) {
        return entity == Minecraft.getInstance().player && ClientState.isNightVisionRuntimeEnabled()
                ? 1.0F : GameRenderer.getNightVisionScale(entity, partialTick);
    }
}

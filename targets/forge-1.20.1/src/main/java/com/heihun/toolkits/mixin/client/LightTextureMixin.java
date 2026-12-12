package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.ClientState;
import com.heihun.toolkits.client.GammaValues;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    // 1.20.1 reads darknessEffectScale first and gamma second. Only intercept gamma.
    @Redirect(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 1),
            require = 1, allow = 1)
    private Object gamma$readGamma(OptionInstance<?> option) {
        return ClientState.isGammaRuntimeEnabled()
                && !ClientState.isEnhancedGammaEnabled()
                ? GammaValues.forRendering(ClientState.getGammaValue()) : option.get();
    }

    @Redirect(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z"),
            require = 2, allow = 2)
    private boolean gamma$visualNightVision(LocalPlayer player, MobEffect effect) {
        return (effect == MobEffects.NIGHT_VISION && ClientState.isNightVisionRuntimeEnabled())
                || player.hasEffect(effect);
    }

    @Redirect(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"),
            require = 1, allow = 1)
    private float gamma$steadyNightVision(LivingEntity entity, float partialTick) {
        // Bypass the vanilla function when there is no actual effect instance to inspect.
        return ClientState.isNightVisionRuntimeEnabled() ? 1.0F : GameRenderer.getNightVisionScale(entity, partialTick);
    }
}

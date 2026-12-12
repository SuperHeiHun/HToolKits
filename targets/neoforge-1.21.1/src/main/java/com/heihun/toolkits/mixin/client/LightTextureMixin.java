package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.ClientState;
import com.heihun.toolkits.client.GammaValues;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// NeoForge 1.21.1 uses Mojang names in production, so no SRG refmap is required.
@Mixin(value = LightTexture.class, remap = false)
public abstract class LightTextureMixin {
    // Darkness scale is the first OptionInstance read; gamma is the second.
    @Redirect(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 1),
            require = 1, allow = 1)
    private Object gamma$readGamma(OptionInstance<?> option) {
        return ClientState.isGammaRuntimeEnabled()
                && !ClientState.isEnhancedGammaEnabled()
                ? GammaValues.forRendering(ClientState.getGammaValue()) : option.get();
    }

    // 1.21.1 passes Holder<MobEffect>, not the 1.20.1 MobEffect instance.
    @Redirect(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z"),
            require = 2, allow = 2)
    private boolean gamma$visualNightVision(LocalPlayer player, Holder<MobEffect> effect) {
        return (effect == MobEffects.NIGHT_VISION && ClientState.isNightVisionRuntimeEnabled())
                || player.hasEffect(effect);
    }

    @Redirect(method = "updateLightTexture", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"),
            require = 1, allow = 1)
    private float gamma$steadyNightVision(LivingEntity entity, float partialTick) {
        return ClientState.isNightVisionRuntimeEnabled() ? 1.0F : GameRenderer.getNightVisionScale(entity, partialTick);
    }
}

package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.ClientState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class WeatherMixin {
    @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true)
    private void htk$hideWeather(CallbackInfo ci) {
        if (ClientState.isWeatherHidden()) ci.cancel();
    }

    // 保留 tickRain 的雨声逻辑；其他模组替换粒子调用时允许跳过此注入。
    @Redirect(method = "tickRain", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private void htk$rainParticle(ClientLevel level, ParticleOptions particle, double x, double y, double z,
                                  double vx, double vy, double vz) {
        if (!ClientState.isWeatherHidden()) level.addParticle(particle, x, y, z, vx, vy, vz);
    }
}

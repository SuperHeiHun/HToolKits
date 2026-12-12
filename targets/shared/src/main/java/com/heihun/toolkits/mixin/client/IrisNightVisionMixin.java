package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.ClientState;
import com.heihun.toolkits.client.ShaderNightVision;
import com.heihun.toolkits.integration.IntegrationRuntime;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Iris/Oculus compute this uniform independently from vanilla's lightmap and fog redirects. */
@Pseudo
@Mixin(targets = {"net.irisshaders.iris.uniforms.CommonUniforms", "net.coderbot.iris.uniforms.CommonUniforms"}, remap = false)
public abstract class IrisNightVisionMixin {
    // Both package generations use this unmapped ()F supplier for the per-frame nightVision uniform.
    // Missing render mods or a changed supplier must not prevent HToolKits from loading.
    @Inject(method = "getNightVision()F", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void htoolkits$shaderNightVision(CallbackInfoReturnable<Float> callback) {
        boolean compatibleRenderer = "AVAILABLE".equals(IntegrationRuntime.status("htk:iris"))
                || "AVAILABLE".equals(IntegrationRuntime.status("htk:oculus"));
        if (!compatibleRenderer) return;
        if (!ClientState.isNightVisionRuntimeEnabled()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (ShaderNightVision.shouldOverride(true, minecraft.level != null, minecraft.player, minecraft.getCameraEntity())) {
            // Avoid GameRenderer's real-effect lookup entirely: Iris safely returns zero when no potion exists.
            callback.setReturnValue(ShaderNightVision.FULL_STRENGTH);
        }
        // No cancellation when disabled/out of scope: preserve native potion, conduit and camera behavior.
    }
}

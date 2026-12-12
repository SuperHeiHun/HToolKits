package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.freelook.FreeLookClient;
import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class FreeLookPerspectiveMixin {
    @Inject(method = "setCameraType", at = @At("HEAD"), cancellable = true)
    private void htoolkits$freeLookPerspective(CameraType type, CallbackInfo ci) {
        if (FreeLookClient.blockPerspectiveChange()) ci.cancel();
    }
}

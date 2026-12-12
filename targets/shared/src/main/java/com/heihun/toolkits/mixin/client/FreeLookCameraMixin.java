package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.freelook.FreeLookClient;
import com.heihun.toolkits.freelook.FreeLookController;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class FreeLookCameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Shadow protected abstract void setPosition(Vec3 position);

    @Inject(method = "setup", at = @At("TAIL"))
    private void htoolkits$freeLookCamera(BlockGetter world, Entity focused, boolean detached, boolean mirror, float partialTick, CallbackInfo ci) {
        if (!FreeLookClient.active() || focused != net.minecraft.client.Minecraft.getInstance().player) return;
        FreeLookController camera = FreeLookClient.camera();
        FreeLookController.Offset offset = camera.offset(FreeLookClient.settings().values().distance);
        setRotation(camera.yaw(), camera.pitch());
        // Match the source mod: anchor to the interpolated eye, no wall-collision shortening.
        setPosition(focused.getEyePosition(partialTick).add(offset.x, offset.y, offset.z));
    }
}

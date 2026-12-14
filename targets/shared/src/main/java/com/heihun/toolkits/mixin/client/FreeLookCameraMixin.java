package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.freelook.FreeLookClient;
import com.heihun.toolkits.freelook.FreeLookController;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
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
        var settings = FreeLookClient.settings().values();
        FreeLookController.Offset offset = camera.offset(settings.distance);
        setRotation(camera.yaw(), camera.pitch());
        Vec3 eye = focused.getEyePosition(partialTick);
        Vec3 delta = new Vec3(offset.x, offset.y, offset.z);
        if (settings.collision) {
            // 从视点及镜头包围盒八角检测，避免贴墙旋转时近裁剪面越过墙体。
            double distance = settings.distance;
            for (int i = 0; i <= 8; i++) {
                Vec3 start = i == 8 ? eye : eye.add((i & 1) == 0 ? -.1 : .1,
                        (i & 2) == 0 ? -.1 : .1, (i & 4) == 0 ? -.1 : .1);
                var hit = world.clip(new ClipContext(start, start.add(delta), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, focused));
                if (hit.getType() != HitResult.Type.MISS)
                    distance = Math.min(distance, Math.max(0, start.distanceTo(hit.getLocation()) - .05));
            }
            delta = delta.scale(distance / settings.distance);
        }
        setPosition(eye.add(delta));
    }
}

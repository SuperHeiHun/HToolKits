package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.freelook.FreeLookClient;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class FreeLookMouseMixin {
    // 允许其他相机模组先分配鼠标输入，仅接收最终传给本地玩家的转向。
    @Inject(method = "turn(DD)V", at = @At("HEAD"), cancellable = true)
    private void htoolkits$freeLookTurn(double x, double y, CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer player && FreeLookClient.captureMouse(player, x, y)) ci.cancel();
    }
}

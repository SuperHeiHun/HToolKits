package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.freelook.FreeLookClient;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
public abstract class FreeLookMouseMixin {
    /** Keep vanilla delta draining, sensitivity, invert-Y and smoothing; replace only the player rotation. */
    @Redirect(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void htoolkits$freeLookTurn(LocalPlayer player, double x, double y) {
        if (!FreeLookClient.captureMouse(player, x, y)) player.turn(x, y);
    }
}

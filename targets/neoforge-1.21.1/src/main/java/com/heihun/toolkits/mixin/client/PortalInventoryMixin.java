package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.ClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Prevents vanilla's portal transition handler from closing an opted-in open inventory. */
@Mixin(LocalPlayer.class)
public abstract class PortalInventoryMixin {
    @Redirect(method = "handleConfusionTransitionEffect(Z)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;closeContainer()V"))
    private void htk$keepContainerDuringPortal(LocalPlayer player) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ClientState.isPortalInventoryEnabled() || !(minecraft.screen instanceof AbstractContainerScreen<?>)) {
            player.closeContainer();
        }
    }

    @Redirect(method = "handleConfusionTransitionEffect(Z)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private void htk$keepInventoryDuringPortal(Minecraft minecraft, Screen next) {
        if (!ClientState.isPortalInventoryEnabled() || next != null
                || !(minecraft.screen instanceof AbstractContainerScreen<?>)) minecraft.setScreen(next);
    }
}

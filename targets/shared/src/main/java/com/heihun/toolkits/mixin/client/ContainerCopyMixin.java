package com.heihun.toolkits.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class ContainerCopyMixin {
    @Shadow protected Slot hoveredSlot;

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void htk$copy(int key, int scan, int modifiers, CallbackInfoReturnable<Boolean> ci) {
        Screen screen = (Screen) (Object) this;
        if (key != 67 || (modifiers & 2) == 0 || (modifiers & 5) != 0
                || screen.getFocused() instanceof EditBox || hoveredSlot == null || !hoveredSlot.hasItem()) return;
        Minecraft.getInstance().keyboardHandler.setClipboard(BuiltInRegistries.ITEM.getKey(hoveredSlot.getItem().getItem()).toString());
        ci.setReturnValue(true);
    }
}

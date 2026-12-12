package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.compat.xaero.XaeroMapClicks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "xaero.map.gui.GuiMap", remap = false)
public abstract class XaeroMapMixin {
    // Xaero calls this only after a map button release passes its drag/widget checks.
    @Inject(method = "mapClicked(III)V", at = @At("HEAD"), remap = false, require = 0)
    private void htoolkits$mapClick(int button, int mouseX, int mouseY, CallbackInfo callback) {
        XaeroMapClicks.mapClicked(this, button, mouseX, mouseY);
    }
}

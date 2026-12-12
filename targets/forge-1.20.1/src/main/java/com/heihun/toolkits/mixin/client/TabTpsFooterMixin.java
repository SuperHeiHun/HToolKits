package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.tabtps.TabTpsClient;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.network.chat.Component;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerTabOverlay.class)
public abstract class TabTpsFooterMixin {
    @Shadow private Component footer;

    // Decorate reads only. The server's footer is never mutated or lost on disable.
    @Redirect(method = "render", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/gui/components/PlayerTabOverlay;footer:Lnet/minecraft/network/chat/Component;",
            opcode = Opcodes.GETFIELD))
    private Component toolkits$footer(PlayerTabOverlay overlay) {
        return TabTpsClient.appendFooter(footer);
    }
}

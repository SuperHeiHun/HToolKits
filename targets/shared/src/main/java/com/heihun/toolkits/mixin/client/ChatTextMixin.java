package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.ClientState;
import com.heihun.toolkits.config.core.TextFilters.Channel;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class ChatTextMixin {
    /* Filtering stays on the original message, before display decoration. */
    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD"), cancellable = true)
    private void htk$chat(Component text, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
        if (text != null && ClientState.getFilters().blocks(Channel.CHAT, text.getString())) ci.cancel();
    }
}

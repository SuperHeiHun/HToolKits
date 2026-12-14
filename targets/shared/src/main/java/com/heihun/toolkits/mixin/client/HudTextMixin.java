package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.ClientState;
import com.heihun.toolkits.config.core.TextFilters.Channel;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class HudTextMixin {
    @Inject(method = "setOverlayMessage", at = @At("HEAD"), cancellable = true)
    private void htk$overlay(Component text, boolean animate, CallbackInfo ci) {
        if (text != null && ClientState.getFilters().blocks(Channel.ACTIONBAR, text.getString())) ci.cancel();
    }

    // 主副标题共用计时器，清空命中的文字而保留另一个通道的显示时序。
    @ModifyVariable(method = "setTitle", at = @At("HEAD"), argsOnly = true, index = 1)
    private Component htk$title(Component text) {
        return text != null && ClientState.getFilters().blocks(Channel.TITLE, text.getString()) ? Component.empty() : text;
    }

    @ModifyVariable(method = "setSubtitle", at = @At("HEAD"), argsOnly = true, index = 1)
    private Component htk$subtitle(Component text) {
        return text != null && ClientState.getFilters().blocks(Channel.SUBTITLE, text.getString()) ? Component.empty() : text;
    }
}

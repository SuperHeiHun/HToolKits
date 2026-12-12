package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.tabtps.TabTpsClient;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientPacketListener.class, remap = false)
public abstract class TabTpsTimeMixin {
    @Inject(method = "handleSetTime", at = @At("TAIL"))
    private void toolkits$timePacket(ClientboundSetTimePacket packet, CallbackInfo ci) {
        TabTpsClient.timePacket(packet.getGameTime());
    }
}

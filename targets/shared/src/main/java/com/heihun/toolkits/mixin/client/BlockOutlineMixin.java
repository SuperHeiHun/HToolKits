package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.ClientState;
import com.heihun.toolkits.config.core.OutlineColor;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LevelRenderer.class)
public abstract class BlockOutlineMixin {
    // 分通道注入，避免部分整合包无法加载 ModifyArgs 动态生成的 Args 类。
    private static final String HTK_RENDER_SHAPE = "Lnet/minecraft/client/renderer/LevelRenderer;renderShape("
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;"
            + "Lnet/minecraft/world/phys/shapes/VoxelShape;DDDFFFF)V";

    @ModifyArg(method = "renderHitOutline", at = @At(value = "INVOKE", target = HTK_RENDER_SHAPE), index = 6)
    private float htk$outlineRed(float original) {
        return ClientState.useOutlineColor() ? OutlineColor.red(ClientState.renderOutlineColor()) : original;
    }

    @ModifyArg(method = "renderHitOutline", at = @At(value = "INVOKE", target = HTK_RENDER_SHAPE), index = 7)
    private float htk$outlineGreen(float original) {
        return ClientState.useOutlineColor() ? OutlineColor.green(ClientState.renderOutlineColor()) : original;
    }

    @ModifyArg(method = "renderHitOutline", at = @At(value = "INVOKE", target = HTK_RENDER_SHAPE), index = 8)
    private float htk$outlineBlue(float original) {
        return ClientState.useOutlineColor() ? OutlineColor.blue(ClientState.renderOutlineColor()) : original;
    }

    @ModifyArg(method = "renderHitOutline", at = @At(value = "INVOKE", target = HTK_RENDER_SHAPE), index = 9)
    private float htk$outlineAlpha(float original) {
        return ClientState.useOutlineColor() ? OutlineColor.alpha(ClientState.getOutlineColor()) : original;
    }
}

package com.heihun.toolkits.mixin.client;

import com.heihun.toolkits.client.ClientState;
import com.heihun.toolkits.config.core.OutlineColor;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(LevelRenderer.class)
public abstract class BlockOutlineMixin {
    // 仅替换选中方块的颜色，沿用原版形状、相机偏移和深度测试。
    @ModifyArgs(method = "renderHitOutline", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderShape(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/phys/shapes/VoxelShape;DDDFFFF)V"))
    private void htk$outlineColor(Args args) {
        if (!ClientState.useOutlineColor()) return;
        int color = ClientState.getOutlineColor();
        args.set(6, OutlineColor.red(color));
        args.set(7, OutlineColor.green(color));
        args.set(8, OutlineColor.blue(color));
        args.set(9, OutlineColor.alpha(color));
    }
}

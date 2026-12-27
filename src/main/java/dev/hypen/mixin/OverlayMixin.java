package dev.hypen.mixin;

import dev.hypen.Modules;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class OverlayMixin {
    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void hypen$hide1(CallbackInfo ci) {
        if (Modules.on("nowater")) ci.cancel();
    }

    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void hypen$lowFirePush(net.minecraft.client.util.math.MatrixStack matrices,
            net.minecraft.client.render.VertexConsumerProvider consumers, net.minecraft.client.texture.Sprite sprite, CallbackInfo ci) {
        if (Modules.on("nofire")) {
            ci.cancel();
            return;
        }
        matrices.push();
        if (Modules.on("lowfire")) matrices.translate(0f, -0.3f, 0f);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void hypen$lowFirePop(net.minecraft.client.util.math.MatrixStack matrices,
            net.minecraft.client.render.VertexConsumerProvider consumers, net.minecraft.client.texture.Sprite sprite, CallbackInfo ci) {
        matrices.pop();
    }
}

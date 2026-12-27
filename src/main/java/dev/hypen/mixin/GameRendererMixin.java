package dev.hypen.mixin;

import dev.hypen.Anim;
import dev.hypen.Hypen;
import dev.hypen.Modules;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void hypen$zoom(Camera camera, float tickProgress, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (!changingFov) return;
        float factor = Anim.zoom(Modules.on("zoom") && Hypen.zoomKey.isPressed());
        if (factor > 1.001f) cir.setReturnValue(cir.getReturnValueF() / factor);
        dev.hypen.Esp.fov = cir.getReturnValueF();
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void hypen$hurt(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
        if (Modules.on("nohurtcam")) ci.cancel();
    }

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void hypen$bob(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
        if (Modules.on("nobob")) ci.cancel();
    }
}

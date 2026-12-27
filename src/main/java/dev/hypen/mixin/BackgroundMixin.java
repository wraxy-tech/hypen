package dev.hypen.mixin;

import dev.hypen.Backdrop;
import dev.hypen.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class BackgroundMixin {
    @Shadow public int width;
    @Shadow public int height;

    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true)
    private void hypen$background(DrawContext ctx, float delta, CallbackInfo ci) {
        if (!Modules.on("customtitle")) return;
        Backdrop.draw(ctx, width, height);
        ci.cancel();
    }
}

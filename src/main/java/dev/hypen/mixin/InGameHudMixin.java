package dev.hypen.mixin;

import dev.hypen.Modules;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void hypen$hide0(CallbackInfo ci) {
        if (Modules.on("novignette")) ci.cancel();
    }
    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void hypen$hide1(CallbackInfo ci) {
        if (Modules.on("noportal")) ci.cancel();
    }
    @Inject(method = "renderNauseaOverlay", at = @At("HEAD"), cancellable = true)
    private void hypen$hide2(CallbackInfo ci) {
        if (Modules.on("nonausea")) ci.cancel();
    }
    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void hypen$hide3(CallbackInfo ci) {
        if (Modules.on("nooverlay")) ci.cancel();
    }
    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"), cancellable = true)
    private void hypen$hide4(CallbackInfo ci) {
        if (Modules.on("noscoreboard")) ci.cancel();
    }
    @Inject(method = "renderBossBarHud", at = @At("HEAD"), cancellable = true)
    private void hypen$hide5(CallbackInfo ci) {
        if (Modules.on("nobossbar")) ci.cancel();
    }
    @Inject(method = "renderTitleAndSubtitle", at = @At("HEAD"), cancellable = true)
    private void hypen$hide6(CallbackInfo ci) {
        if (Modules.on("notitles")) ci.cancel();
    }
    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void hypen$hide7(CallbackInfo ci) {
        if (Modules.on("noeffects")) ci.cancel();
    }
}

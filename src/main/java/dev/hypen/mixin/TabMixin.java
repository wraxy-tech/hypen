package dev.hypen.mixin;

import dev.hypen.Anim;
import dev.hypen.Badge;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.hypen.Presence;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public class TabMixin {
    @Inject(method = "setVisible", at = @At("HEAD"))
    private void hypen$visible(boolean visible, CallbackInfo ci) {
        Anim.tab(visible);
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void hypen$push(DrawContext ctx, int width, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(0f, Anim.tabOffset());
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void hypen$pop(DrawContext ctx, int width, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci) {
        ctx.getMatrices().popMatrix();
    }

    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void hypen$badge(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        if (Presence.has(entry.getProfile().id()))
            cir.setReturnValue(Badge.prefix(cir.getReturnValue()));
    }
}

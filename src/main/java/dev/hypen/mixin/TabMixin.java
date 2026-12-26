package dev.hypen.mixin;

import dev.hypen.Presence;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public class TabMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void hypen$badge(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        if (Presence.has(entry.getProfile().id()))
            cir.setReturnValue(Text.empty().append(Text.literal("✦ ").formatted(Formatting.LIGHT_PURPLE)).append(cir.getReturnValue()));
    }
}

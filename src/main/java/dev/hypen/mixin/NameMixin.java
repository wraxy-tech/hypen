package dev.hypen.mixin;

import dev.hypen.Presence;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class NameMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void hypen$badge(CallbackInfoReturnable<Text> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (self.getEntityWorld().isClient() && Presence.has(self.getUuid()))
            cir.setReturnValue(Text.empty().append(Text.literal("✦ ").formatted(Formatting.LIGHT_PURPLE)).append(cir.getReturnValue()));
    }
}

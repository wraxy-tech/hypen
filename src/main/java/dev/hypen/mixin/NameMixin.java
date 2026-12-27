package dev.hypen.mixin;

import dev.hypen.Badge;
import dev.hypen.Presence;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class NameMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void hypen$badge(CallbackInfoReturnable<Text> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (!self.getEntityWorld().isClient()) return;
        if (Presence.has(self.getUuid()))
            cir.setReturnValue(Badge.prefix(cir.getReturnValue()));
    }
}

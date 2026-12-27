package dev.hypen.mixin;

import dev.hypen.Modules;
import dev.hypen.SinglePlayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class OutlineMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void hypen$esp(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if ((Modules.on("esp") && entity instanceof LivingEntity
                || Modules.on("playeresp") && entity instanceof net.minecraft.entity.player.PlayerEntity)
                && entity != MinecraftClient.getInstance().player && SinglePlayer.active())
            cir.setReturnValue(true);
    }
}

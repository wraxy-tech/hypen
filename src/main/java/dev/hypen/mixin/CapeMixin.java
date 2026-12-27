package dev.hypen.mixin;

import dev.hypen.Presence;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class CapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void hypen$cape(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        String capeStyle = Presence.capeStyle(self.getUuid());
        if (capeStyle == null) return;
        if (!capeStyle.equals("cape")) dev.hypen.CosmeticTextures.ensureRegistered();
        SkinTextures skin = cir.getReturnValue();
        var cape = new AssetInfo.TextureAssetInfo(Identifier.of("hypen", capeStyle));
        cir.setReturnValue(SkinTextures.create(skin.body(), cape, skin.elytra(), skin.model()));
    }
}

package dev.hypen.mixin;

import dev.hypen.Anim;
import dev.hypen.Modules;
import dev.hypen.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PressableWidget.class)
public class ButtonMixin {
    @Inject(method = "drawButton", at = @At("HEAD"), cancellable = true)
    private void hypen$button(DrawContext ctx, CallbackInfo ci) {
        if (!Modules.on("buttons")) return;
        ClickableWidget b = (ClickableWidget) (Object) this;
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        int accent = Theme.accent();
        boolean active = b.active;
        boolean hover = active && b.isSelected();

        if (active) {
            Theme.round(ctx, x, y + 2, w, h, 6, hover ? ((accent & 0xFFFFFF) | 0x34000000) : 0x55000000);
        }

        int border = !active ? 0x80262634 : hover ? ((accent & 0xFFFFFF) | 0xF0000000) : 0xD0343850;
        Theme.round(ctx, x, y, w, h, 6, border);

        int baseTop = !active ? 0xB814141C : hover ? Anim.mix(0xF01C2032, (accent & 0xFFFFFF) | 0xF0000000, 0.24f) : 0xE8161926;
        int baseBot = !active ? 0xB8101018 : hover ? Anim.mix(0xF0121524, (accent & 0xFFFFFF) | 0xF0000000, 0.14f) : 0xEC10121C;
        Theme.round(ctx, x + 1, y + 1, w - 2, h - 2, 5, baseBot);
        if (h > 6) {
            ctx.fillGradient(x + 3, y + 1, x + w - 3, y + h - 2, baseTop, baseBot);
            if (active) {
                ctx.fill(x + 5, y + 1, x + w - 5, y + 2, hover ? 0x55FFFFFF : 0x22FFFFFF);
            }
        }

        if (hover && w > 18) {
            int barW = Math.min(w - 16, Math.max(20, w / 2));
            int barX = x + (w - barW) / 2;
            ctx.fill(barX, y + h - 2, barX + barW, y + h - 1, accent);
        }

        ci.cancel();
    }
}

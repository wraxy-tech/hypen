package dev.hypen.mixin;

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
        boolean hover = b.active && b.isSelected();
        int border = hover ? Theme.accent() : 0xFF34344A;
        int fill = !b.active ? 0xC0181820 : hover ? 0xF0222238 : 0xE0151520;
        Theme.round(ctx, b.getX(), b.getY(), b.getWidth(), b.getHeight(), 5, border);
        Theme.round(ctx, b.getX() + 1, b.getY() + 1, b.getWidth() - 2, b.getHeight() - 2, 4, fill);
        ci.cancel();
    }
}

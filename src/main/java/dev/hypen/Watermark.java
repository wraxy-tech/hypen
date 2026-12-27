package dev.hypen;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Envanter, duraklatma ve ana menüde üstte küçük logo. */
public final class Watermark {
    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof HypenPauseScreen || screen instanceof HypenTitleScreen || screen instanceof MenuScreen || screen instanceof ModuleScreen || screen instanceof EditScreen) return;
            ScreenEvents.afterRender(screen).register((s, ctx, mouseX, mouseY, delta) -> draw(ctx));
        });
    }

    private static void draw(DrawContext ctx) {
        if (!Modules.on("watermark")) return;
        var text = MinecraftClient.getInstance().textRenderer;
        String name = SmallCaps.of("Hypen Client");
        int w = text.getWidth(name) + 26;
        int x = (ctx.getScaledWindowWidth() - w) / 2;
        Theme.round(ctx, x, 3, w, 16, 5, 0xD00F0F16);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("hypen", "icon_32.png"), x + 4, 5, 0, 0, 12, 12, 12, 12);
        ctx.drawTextWithShadow(text, name, x + 20, 7, 0xFFFFFFFF);
    }
}

package dev.hypen;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class EditScreen extends Screen {
    private Module dragging;
    private double dx, dy;

    public EditScreen() {
        super(Text.literal("HUD Düzenle"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        Hud.render(ctx, true);
        ctx.drawCenteredTextWithShadow(textRenderer, "Sürükleyip bırak, bitince ESC", width / 2, height / 2 - 30, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (Module m : Modules.ALL.values()) {
            if (m.enabled && m.movable() && click.x() >= m.x && click.x() < m.x + m.w
                    && click.y() >= m.y && click.y() < m.y + m.h) {
                dragging = m;
                dx = click.x() - m.x;
                dy = click.y() - m.y;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging == null) return false;
        dragging.x = (int) Math.max(0, Math.min(width - dragging.w, click.x() - dx));
        dragging.y = (int) Math.max(0, Math.min(height - dragging.h, click.y() - dy));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return true;
    }

    @Override
    public void removed() {
        Config.save();
    }
}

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
        Hud.render(ctx, true, 1f);
        ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of("Sürükle bırak | sağ tık: ayar | ESC: çık"), width / 2, height / 2 - 30, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        // HUD ölçekli çizildiği için fare de aynı ölçeğe çevrilir
        double mx = click.x() / Theme.scale(), my = click.y() / Theme.scale();
        for (Module m : Modules.ALL.values()) {
            if (m.enabled && m.movable() && mx >= m.sx && mx < m.sx + m.w
                    && my >= m.sy && my < m.sy + m.h) {
                if (click.button() == 1) {
                    client.setScreen(new ModuleScreen(this, m));
                    return true;
                }
                dragging = m;
                dx = mx - m.sx;
                dy = my - m.sy;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging == null) return false;
        int gx = (int) Math.max(0, Math.min(width / Theme.scale() - dragging.w, click.x() / Theme.scale() - dx));
        int gy = (int) Math.max(0, Math.min(height / Theme.scale() - dragging.h, click.y() / Theme.scale() - dy));
        // 4 piksellik ızgaraya yapış
        dragging.x = gx / 4 * 4;
        dragging.y = gy / 4 * 4;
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

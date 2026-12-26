package dev.hypen;

import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "Oyun", "Görsel", "Client"};
    private static String tab = "HUD";
    private int scroll;

    public MenuScreen() {
        super(Text.literal("Hypen Client"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x80000000);
    }

    private int panelW() { return Math.min(360, width - 20); }
    private int panelH() { return Math.min(230, height - 20); }
    private int left() { return (width - panelW()) / 2; }
    private int top() { return (height - panelH()) / 2; }

    private List<Module> shown() {
        return Modules.ALL.values().stream().filter(m -> m.category.equals(tab)).toList();
    }

    private void box(DrawContext ctx, int x, int y, int w, int h, int color, String s) {
        ctx.fill(x, y, x + w, y + h, color);
        ctx.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(s, w - 4), x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int l = left(), t = top(), w = panelW(), h = panelH();
        ctx.fill(l, t, l + w, t + h, 0xF0121218);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("hypen", "icon_16.png"), l + 6, t + 4, 0, 0, 16, 16, 16, 16);
        ctx.drawTextWithShadow(textRenderer, "HYPEN CLIENT", l + 26, t + 8, 0xFF7C5CFF);
        box(ctx, l + w - 98, t + 4, 92, 16, 0xFF2A2A36, "HUD Düzenle");
        int tw = (w - 12) / TABS.length;
        for (int i = 0; i < TABS.length; i++)
            box(ctx, l + 6 + i * tw, t + 24, tw - 2, 16, TABS[i].equals(tab) ? 0xFF7C5CFF : 0xFF2A2A36, TABS[i]);
        ctx.enableScissor(l, t + 46, l + w, t + h - 4);
        List<Module> list = shown();
        int cw = (w - 12) / 2;
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            box(ctx, l + 6 + (i % 2) * cw, t + 46 + (i / 2) * 20 - scroll, cw - 3, 18,
                    m.enabled ? 0xFF2E7D4F : 0xFF33333F, m.name);
        }
        ctx.disableScissor();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int l = left(), t = top(), w = panelW(), h = panelH();
        if (click.button() != 0) return false;
        if (in(mx, my, l + w - 98, t + 4, 92, 16)) {
            client.setScreen(new EditScreen());
            return true;
        }
        int tw = (w - 12) / TABS.length;
        for (int i = 0; i < TABS.length; i++)
            if (in(mx, my, l + 6 + i * tw, t + 24, tw - 2, 16)) {
                tab = TABS[i];
                scroll = 0;
                return true;
            }
        if (my < t + 46 || my > t + h - 4) return false;
        List<Module> list = shown();
        int cw = (w - 12) / 2;
        for (int i = 0; i < list.size(); i++)
            if (in(mx, my, l + 6 + (i % 2) * cw, t + 46 + (i / 2) * 20 - scroll, cw - 3, 18)) {
                Hypen.toggle(list.get(i));
                return true;
            }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int max = Math.max(0, (shown().size() + 1) / 2 * 20 - (panelH() - 50));
        scroll = (int) Math.max(0, Math.min(max, scroll - vertical * 20));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        Config.save();
    }
}

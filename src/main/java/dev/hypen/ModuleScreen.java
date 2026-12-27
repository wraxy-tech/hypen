package dev.hypen;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Bir modüle sağ tıklanınca açılan ayar penceresi. */
public class ModuleScreen extends Screen {
    private record Row(String text, Runnable next, Runnable previous) {}

    private final Screen parent;
    private final Module m;
    private boolean waiting;

    public ModuleScreen(Screen parent, Module m) {
        super(Text.literal(m.name));
        this.parent = parent;
        this.m = m;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0x90000000, 0xD0081228);
    }

    private static String yes(boolean b) {
        return b ? "Açık" : "Kapalı";
    }

    private static int cycle(int value, int dir, int size) {
        return Math.floorMod(value + dir, size);
    }

    private Row choice(String text, java.util.function.IntConsumer step) {
        return new Row(text, () -> step.accept(1), () -> step.accept(-1));
    }

    private List<Row> rows() {
        List<Row> r = new ArrayList<>();
        r.add(choice("Durum: " + yes(m.enabled), d -> Hypen.toggle(m)));
        r.add(choice("Tuş: " + (waiting ? "bir tuşa bas..." : keyName()), d -> waiting = true));
        if (m.id.equals("waypoint"))
            r.add(choice("Buraya işaret koy", d -> Waypoint.setHere(client)));
        if (m.id.endsWith("esp") && !m.id.equals("playeresp") || m.id.equals("esp2d") || m.id.equals("tracer"))
            r.add(choice("Duvar arkası: " + yes(Esp.walls), d -> Esp.walls = !Esp.walls));
        if (m.movable()) {
            r.add(choice("Renk: " + Theme.COLOR_NAMES[m.color], d -> m.color = cycle(m.color, d, Theme.COLOR_NAMES.length)));
            if (!m.id.equals("crosshair")) {
                r.add(choice("Boyut: %" + Math.round(Theme.SIZES[m.size] * 100), d -> m.size = cycle(m.size, d, Theme.SIZES.length)));
                if (!m.id.equals("armor") && !m.id.equals("potions"))
                    r.add(choice("Arka plan: " + yes(m.bg), d -> m.bg = !m.bg));
                if (m.text != null) {
                    r.add(choice("Simge: " + yes(m.icon), d -> m.icon = !m.icon));
                    r.add(choice("Etiket yazısı: " + yes(m.label), d -> m.label = !m.label));
                }
                r.add(choice("Konumu sıfırla", d -> { m.x = -1; m.y = -1; }));
            }
        }
        if (m.id.equals("crosshair"))
            r.add(choice("Şekil: " + Theme.CROSSHAIRS[Theme.crosshair], d -> Theme.crosshair = cycle(Theme.crosshair, d, Theme.CROSSHAIRS.length)));
        if (m.id.equals("zoom"))
            r.add(choice("Zoom gücü: " + Theme.zoom() + "x", d -> Theme.zoom = cycle(Theme.zoom, d, Theme.ZOOMS.length)));
        if (m.id.equals("lowhealth"))
            r.add(choice("Uyarı sınırı: " + Theme.HEALTHS[Theme.health] / 2 + " kalp", d -> Theme.health = cycle(Theme.health, d, Theme.HEALTHS.length)));
        return r;
    }

    private String keyName() {
        return m.key < 0 ? "yok" : InputUtil.Type.KEYSYM.createFromCode(m.key).getLocalizedText().getString();
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (!waiting) return super.keyPressed(input);
        int key = input.key();
        waiting = false;
        if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) m.key = -1;
        else if (key != GLFW.GLFW_KEY_ESCAPE && key != GLFW.GLFW_KEY_RIGHT_SHIFT) {
            m.key = key;
            // Basılı tuş kapanınca modülü hemen değiştirmesin
            m.keyDown = true;
        }
        Config.save();
        return true;
    }

    private int left() { return width / 2 - 100; }
    private int top() { return Math.max(4, (height - (rows().size() * 22 + 56)) / 2); }

    private boolean over(double mx, double my, int y) {
        return mx >= left() && mx < left() + 200 && my >= y && my < y + 20;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        List<Row> rows = rows();
        int l = left(), t = top(), h = rows.size() * 22 + 56;
        Theme.round(ctx, l - 9, t - 1, 218, h + 2, 9, (Theme.accent() & 0xFFFFFF) | 0x80000000);
        Theme.round(ctx, l - 8, t, 216, h, 8, 0xFF0F0F16);
        Icons.draw(ctx, m.id, l, t + 9);
        ctx.drawTextWithShadow(textRenderer, SmallCaps.of(m.name), l + 14, t + 10, Theme.accent());
        for (int i = 0; i <= rows.size(); i++) {
            int y = t + 28 + i * 22;
            Theme.round(ctx, l, y, 200, 20, 5, over(mx, my, y) ? 0xFF28283A : 0xFF1D1D2A);
            String s = i < rows.size() ? rows.get(i).text() : "Geri";
            ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of(s), width / 2, y + 6, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0 && click.button() != 1) return false;
        List<Row> rows = rows();
        for (int i = 0; i <= rows.size(); i++) {
            if (!over(click.x(), click.y(), top() + 28 + i * 22)) continue;
            if (i == rows.size()) close();
            else {
                (click.button() == 0 ? rows.get(i).next() : rows.get(i).previous()).run();
                Config.save();
            }
            return true;
        }
        return false;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        Config.save();
    }
}

package dev.hypen;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "Oyun", "Görsel", "Paketler", "Animasyon", "Kozmetik", "Client", "Ayarlar"};
    private static final Item[] ICONS = {Items.COMPASS, Items.DIAMOND_SWORD, Items.SPYGLASS, Items.PAINTING, Items.FEATHER, Items.ELYTRA, Items.NETHER_STAR, Items.COMPARATOR};
    private static String tab = "HUD";
    private static final int SIDE = 92, CARD_H = 34;
    private final long opened = System.currentTimeMillis();
    private String search = "";
    private long lastFrame = System.nanoTime();
    private float shownScroll, indicator = -1;
    private int scroll;

    public static void openTab(String name) {
        tab = name;
    }

    public MenuScreen() {
        super(Text.literal("Hypen Client"));
        Modules.ALL.values().forEach(m -> {
            m.anim = m.enabled ? 1f : 0f;
            m.hover = 0;
        });
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0x90000000, 0xD0081228);
    }

    private int pw() { return Math.min(440, width - 16); }
    private int ph() { return Math.min(260, height - 16); }
    private int left() { return (width - pw()) / 2; }
    private int top() { return (height - ph()) / 2; }
    private int cols() { return 2; }
    private int gridX() { return left() + SIDE + 8; }
    private int gridY() { return top() + 34; }
    private int gridW() { return pw() - SIDE - 16; }
    private int gridH() { return ph() - 42; }
    private boolean settings() { return search.isEmpty() && (tab.equals("Ayarlar") || tab.equals("Paketler")); }

    private List<Module> shown() {
        String q = search.toLowerCase(Locale.ROOT);
        return Modules.ALL.values().stream()
                .filter(m -> q.isEmpty() ? m.category.equals(tab) : m.name.toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    private String[] options() {
        if (tab.equals("Paketler")) return new String[]{
                "Kaynak paketleri (ekle / sırala)",
                Packs.hasIris() ? "Shader paketleri (Iris)" : "Shader için Iris modu gerekli"
        };
        return new String[]{
                "Tema rengi: " + Theme.ACCENT_NAMES[Theme.accent],
                "HUD boyutu: %" + Math.round(Theme.scale() * 100),
                "HUD arka plan: " + (Theme.bg + 1) + "/4",
                "Zoom gücü: " + Theme.zoom() + "x",
                "İmleç şekli: " + Theme.CROSSHAIRS[Theme.crosshair],
                "HUD konumlarını sıfırla"
        };
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void tooltip(DrawContext ctx, Module m, int mx, int my) {
        String[] lines = {m.name, Descriptions.of(m), "Sol tık: aç/kapat  |  Sağ tık: ayarlar"};
        int w = 0;
        for (String s : lines) w = Math.max(w, textRenderer.getWidth(s));
        w += 12;
        int x = Math.max(2, Math.min(mx + 10, width - w - 2));
        int y = my + 48 > height ? my - 46 : my + 12;
        Theme.round(ctx, x - 1, y - 1, w + 2, 43, 5, Theme.accent());
        Theme.round(ctx, x, y, w, 41, 4, 0xFF0B0B12);
        int[] colors = {0xFFFFFFFF, 0xFFC8C8D8, 0xFF7A7A90};
        for (int i = 0; i < lines.length; i++)
            ctx.drawTextWithShadow(textRenderer, lines[i], x + 6, y + 5 + i * 12, colors[i]);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        Module hovered = null;
        int l = left(), t = top(), w = pw(), h = ph(), accent = Theme.accent();
        // Açılış animasyonu
        float p = Modules.on("animmenu") ? Anim.ease(opened, 220) : 1f;
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        shownScroll = Modules.on("animmenu") ? Anim.approach(shownScroll, scroll, dt, 18) : scroll;
        // Ortadan büyüyerek açılır
        float zoom = 0.9f + 0.1f * p;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(width / 2f, height / 2f);
        ctx.getMatrices().scale(zoom, zoom);
        ctx.getMatrices().translate(-width / 2f, -height / 2f);
        // Yumuşak gölge
        for (int i = 6; i > 1; i -= 2) Theme.round(ctx, l - i, t - i + 3, w + i * 2, h + i * 2, 8 + i, 0x22000000);

        Theme.round(ctx, l - 1, t - 1, w + 2, h + 2, 9, (accent & 0xFFFFFF) | 0x80000000);
        Theme.round(ctx, l, t, w, h, 8, 0xFF0F0F16);
        Theme.round(ctx, l + 4, t + 4, SIDE - 4, h - 8, 6, 0xFF171722);

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("hypen", "icon_32.png"), l + 10, t + 10, 0, 0, 20, 20, 20, 20);
        ctx.drawTextWithShadow(textRenderer, SmallCaps.of("HYPEN"), l + 35, t + 11, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, SmallCaps.of("CLIENT"), l + 35, t + 21, accent);

        int selected = java.util.Arrays.asList(TABS).indexOf(tab);
        float wanted = t + 40 + selected * 18;
        indicator = indicator < 0 || !Modules.on("animmenu") ? wanted : Anim.approach(indicator, wanted, dt, 20);
        if (search.isEmpty()) Theme.round(ctx, l + 8, Math.round(indicator), SIDE - 12, 17, 5, accent);
        for (int i = 0; i < TABS.length; i++) {
            int y = t + 40 + i * 18;
            boolean active = search.isEmpty() && TABS[i].equals(tab);
            if (!active && in(mx, my, l + 8, y, SIDE - 12, 17))
                Theme.round(ctx, l + 8, y, SIDE - 12, 17, 5, 0x30FFFFFF);
            ctx.drawItem(new ItemStack(ICONS[i]), l + 11, y);
            ctx.drawTextWithShadow(textRenderer, SmallCaps.of(TABS[i]), l + 31, y + 5, 0xFFFFFFFF);
        }
        if (h >= 216) {
            Theme.round(ctx, l + 8, t + h - 28, SIDE - 12, 20, 5, in(mx, my, l + 8, t + h - 28, SIDE - 12, 20) ? accent : 0xFF242433);
            ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of("HUD Düzenle"), l + 4 + (SIDE - 4) / 2, t + h - 22, 0xFFFFFFFF);
        }

        Theme.round(ctx, gridX(), t + 8, gridW(), 20, 6, 0xFF1D1D2A);
        long active = Modules.ALL.values().stream().filter(m -> m.enabled).count();
        String count = active + "/" + Modules.ALL.size();
        ctx.drawTextWithShadow(textRenderer, SmallCaps.of(search.isEmpty() ? "Yaz: ara  |  Sağ tık: ayar" : search + "_"),
                gridX() + 8, t + 14, search.isEmpty() ? 0xFF6B6B80 : 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, count, gridX() + gridW() - textRenderer.getWidth(count) - 8, t + 14, accent);

        ctx.enableScissor(gridX(), gridY(), gridX() + gridW(), gridY() + gridH());
        if (settings()) {
            String[] opts = options();
            for (int i = 0; i < opts.length; i++) {
                int y = gridY() + i * 26 - scroll;
                Theme.round(ctx, gridX(), y, gridW(), 22, 6, in(mx, my, gridX(), y, gridW(), 22) ? 0xFF28283A : 0xFF1D1D2A);
                ctx.fill(gridX() + 6, y + 6, gridX() + 9, y + 16, accent);
                ctx.drawTextWithShadow(textRenderer, SmallCaps.of(opts[i]), gridX() + 15, y + 5, 0xFFFFFFFF);
            }
        } else {
            List<Module> list = shown();
            int cw = (gridW() + 4) / cols();
            for (int i = 0; i < list.size(); i++) {
                Module m = list.get(i);
                int x = gridX() + (i % cols()) * cw, y = gridY() + (i / cols()) * (CARD_H + 4) - Math.round(shownScroll);
                boolean hover = in(mx, my, x, y, cw - 4, CARD_H) && in(mx, my, gridX(), gridY(), gridW(), gridH());
                if (hover) hovered = m;
                m.hover = Anim.approach(m.hover, hover ? 1f : 0f, dt, 14);
                int edge = Anim.mix(0xFF262636, accent, Math.max(m.hover, m.anim * 0.55f));
                Theme.round(ctx, x, y, cw - 4, CARD_H, 6, edge);
                Theme.round(ctx, x + 1, y + 1, cw - 6, CARD_H - 2, 5, Anim.mix(0xFF1A1A26, 0xFF28283C, m.hover));
                                Icons.draw(ctx, m.id, x + 5, y + 5);
                ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.name, cw - 26), x + 18, y + 5, 0xFFFFFFFF);
                ctx.drawTextWithShadow(textRenderer, SmallCaps.of(m.enabled ? "Açık" : "Kapalı"), x + 6, y + 20, m.enabled ? accent : 0xFF6B6B80);
                // Aç-kapa anahtarı
                int sx = x + cw - 32, sy = y + 19;
                Theme.round(ctx, sx, sy, 22, 11, 5, Anim.mix(0xFF3A3A4C, accent, m.anim));
                float target = m.enabled ? 1f : 0f;
                m.anim = Modules.on("animswitch") ? Anim.approach(m.anim, target, dt, 16) : target;
                Theme.round(ctx, sx + 1 + Math.round(m.anim * 11), sy + 1, 9, 9, 4, 0xFFFFFFFF);
            }
            if (list.isEmpty())
                ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of("Sonuç yok"), gridX() + gridW() / 2, gridY() + 20, 0xFF6B6B80);
        }
        ctx.disableScissor();
        int content = settings() ? options().length * 26 : (shown().size() + cols() - 1) / cols() * (CARD_H + 4);
        if (content > gridH()) {
            int bar = Math.max(16, gridH() * gridH() / content);
            int by = gridY() + (gridH() - bar) * Math.round(shownScroll) / (content - gridH());
            ctx.fill(l + w - 5, by, l + w - 3, by + bar, accent);
        }
        ctx.getMatrices().popMatrix();
        if (hovered != null) tooltip(ctx, hovered, mx, my);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int l = left(), t = top(), h = ph();
        if (click.button() != 0 && click.button() != 1) return false;
        for (int i = 0; i < TABS.length; i++)
            if (in(mx, my, l + 8, t + 40 + i * 18, SIDE - 12, 17)) {
                tab = TABS[i];
                search = "";
                scroll = 0;
                shownScroll = 0;
                return true;
            }
        if (h >= 216 && in(mx, my, l + 8, t + h - 28, SIDE - 12, 20)) {
            client.setScreen(new EditScreen());
            return true;
        }
        if (!in(mx, my, gridX(), gridY(), gridW(), gridH())) return false;
        if (settings()) {
            int dir = click.button() == 0 ? 1 : -1;
            for (int i = 0; i < options().length; i++) {
                if (!in(mx, my, gridX(), gridY() + i * 26 - scroll, gridW(), 22)) continue;
                if (tab.equals("Paketler")) {
                    if (i == 0) Packs.resourcePacks(this);
                    else Packs.shaders(this);
                    return true;
                }
                switch (i) {
                    case 0 -> Theme.accent = Math.floorMod(Theme.accent + dir, Theme.ACCENT_NAMES.length);
                    case 1 -> Theme.scale = Math.floorMod(Theme.scale + dir, Theme.SCALES.length);
                    case 2 -> Theme.bg = Math.floorMod(Theme.bg + dir, Theme.BG_ALPHAS.length);
                    case 3 -> Theme.zoom = Math.floorMod(Theme.zoom + dir, Theme.ZOOMS.length);
                    case 4 -> Theme.crosshair = Math.floorMod(Theme.crosshair + dir, Theme.CROSSHAIRS.length);
                    default -> Modules.ALL.values().forEach(m -> { m.x = -1; m.y = -1; });
                }
                Config.save();
                return true;
            }
            return false;
        }
        List<Module> list = shown();
        int cw = (gridW() + 4) / cols();
        for (int i = 0; i < list.size(); i++)
            if (in(mx, my, gridX() + (i % cols()) * cw, gridY() + (i / cols()) * (CARD_H + 4) - scroll, cw - 4, CARD_H)) {
                if (click.button() == 1) client.setScreen(new ModuleScreen(this, list.get(i)));
                else Hypen.toggle(list.get(i));
                return true;
            }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int content = settings() ? options().length * 26 : (shown().size() + cols() - 1) / cols() * (CARD_H + 4);
        scroll = (int) Math.max(0, Math.min(Math.max(0, content - gridH()), scroll - vertical * 24));
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (input.isValidChar() && search.length() < 24) {
            search += input.asString();
            scroll = 0;
                shownScroll = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        if (input.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
                shownScroll = 0;
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        Config.save();
    }
}

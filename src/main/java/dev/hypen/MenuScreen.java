package dev.hypen;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "Oyun", "Görsel", "Paketler", "Animasyon", "Kozmetik", "Client", "Ayarlar"};
    private static final Item[] ICONS = {Items.COMPASS, Items.DIAMOND_SWORD, Items.SPYGLASS, Items.PAINTING, Items.FEATHER, Items.ELYTRA, Items.NETHER_STAR, Items.COMPARATOR};
    private static final String[] COS_FILTERS = {"Tümü", "Pelerin", "Kanat", "Kafa", "Sırt", "Aura", "İz"};
    private static String tab = "HUD";
    private static String cosFilter = "Tümü";
    private static final int SIDE = 92, CARD_H = 34;

    private static float previewYaw = 22f, targetYaw = 22f;
    private static float previewPitch = -4f, targetPitch = -4f;
    private static boolean autoSpin = false;
    private boolean draggingPreview;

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

    private int pw() { return Math.min(504, width - 16); }
    private int ph() { return Math.min(282, height - 16); }
    private int left() { return (width - pw()) / 2; }
    private int top() { return (height - ph()) / 2; }
    private boolean cosmeticView() { return search.isEmpty() && tab.equals("Kozmetik") && pw() >= 310; }
    private int previewW() { return pw() < 400 ? 102 : 126; }
    private int cols() { return cosmeticView() ? 1 : 2; }
    private int gridX() { return left() + SIDE + 8; }
    private int filterH() { return cosmeticView() ? 19 : 0; }
    private int gridY() { return top() + 34 + filterH(); }
    private int previewTop() { return top() + 34; }
    private int fullGridW() { return pw() - SIDE - 16; }
    private int gridW() { return cosmeticView() ? fullGridW() - previewW() - 8 : fullGridW(); }
    private int gridH() { return ph() - 42 - filterH(); }
    private int previewH() { return ph() - 42; }
    private int previewX() { return gridX() + gridW() + 8; }
    private int previewCardH() { return Math.max(88, previewH() - 92); }
    private boolean settings() { return search.isEmpty() && (tab.equals("Ayarlar") || tab.equals("Paketler")); }

    private static boolean matchesFilter(String id, String filter) {
        if (filter.equals("Tümü")) return true;
        String slot = Presence.slotOf(id);
        return switch (filter) {
            case "Pelerin" -> slot.equals("PELERİN");
            case "Kanat" -> slot.equals("KANAT");
            case "Kafa" -> slot.equals("KAFA") || slot.equals("YÜZ");
            case "Sırt" -> slot.equals("SIRT") || slot.equals("BOYUN");
            case "Aura" -> slot.equals("AURA");
            case "İz" -> slot.equals("İZ");
            default -> true;
        };
    }

    private List<Module> shown() {
        String q = search.toLowerCase(Locale.ROOT);
        return Modules.ALL.values().stream()
                .filter(m -> q.isEmpty() ? m.category.equals(tab) : m.name.toLowerCase(Locale.ROOT).contains(q))
                .filter(m -> !cosmeticView() || matchesFilter(m.id, cosFilter))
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

    private static int tagColor(String tag, int accent) {
        return switch (tag) {
            case "PELERİN" -> 0xFFF59E0B;
            case "KANAT" -> 0xFF38BDF8;
            case "KAFA" -> 0xFFFACC15;
            case "YÜZ" -> 0xFFF472B6;
            case "SIRT", "BOYUN" -> 0xFFFB923C;
            case "AURA" -> 0xFFC084FC;
            case "İZ" -> 0xFF4ADE80;
            default -> accent;
        };
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void drawStyledButton(DrawContext ctx, int x, int y, int w, int h,
                                  String label, boolean hover, boolean activeAccent, int accent, int textCol) {
        if (hover) {
            Theme.round(ctx, x, y + 1, w, h, 5, (accent & 0xFFFFFF) | 0x30000000);
        }
        int border = activeAccent ? accent : (hover ? ((accent & 0xFFFFFF) | 0xCC000000) : 0xFF2E3144);
        int topCol = activeAccent ? Anim.mix(0xFF1E2236, accent, 0.72f) : (hover ? 0xFF292E44 : 0xFF1B1E2C);
        int botCol = activeAccent ? Anim.mix(0xFF141828, accent, 0.45f) : (hover ? 0xFF1F2334 : 0xFF141724);
        Theme.round(ctx, x, y, w, h, 5, border);
        Theme.round(ctx, x + 1, y + 1, w - 2, h - 2, 4, botCol);
        if (h > 6) {
            ctx.fillGradient(x + 2, y + 1, x + w - 2, y + h - 2, topCol, botCol);
            ctx.fill(x + 4, y + 1, x + w - 4, y + 2, activeAccent ? 0x55FFFFFF : (hover ? 0x30FFFFFF : 0x16FFFFFF));
        }
        if (label != null) {
            ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of(label), x + w / 2, y + (h - 8) / 2, textCol);
        }
    }

    private int[] filterButtonBounds(int idx) {
        int fx = gridX();
        int totalW = gridW();
        int gap = 2;
        int avail = totalW - gap * (COS_FILTERS.length - 1);
        int[] widths = new int[COS_FILTERS.length];
        int sum = 0;
        for (int i = 0; i < COS_FILTERS.length; i++) {
            widths[i] = textRenderer.getWidth(SmallCaps.of(COS_FILTERS[i])) + 8;
            sum += widths[i];
        }
        int x = fx;
        for (int i = 0; i < COS_FILTERS.length; i++) {
            int w = (i == COS_FILTERS.length - 1) ? (fx + totalW - x) : Math.max(18, widths[i] * avail / Math.max(1, sum));
            if (i == idx) return new int[]{x, previewTop(), w, 15};
            x += w + gap;
        }
        return new int[]{fx, previewTop(), 20, 15};
    }

    private void tooltip(DrawContext ctx, Module m, int mx, int my) {
        String hint = Presence.isCosmetic(m.id) && Presence.groupOf(m.id) != null
                ? "Sol tık: seç (aynı yuva değişir)  |  Sağ tık: ayar"
                : "Sol tık: aç/kapat  |  Sağ tık: ayarlar";
        String[] lines = {m.name, Descriptions.of(m), hint};
        int w = 0;
        for (String s : lines) w = Math.max(w, textRenderer.getWidth(s));
        w += 14;
        int x = Math.max(2, Math.min(mx + 10, width - w - 2));
        int y = my + 48 > height ? my - 46 : my + 12;
        Theme.round(ctx, x - 1, y - 1, w + 2, 43, 6, (Theme.accent() & 0xFFFFFF) | 0xD0000000);
        Theme.round(ctx, x, y, w, 41, 5, 0xF50B0D16);
        int[] colors = {0xFFFFFFFF, 0xFFC8C8D8, 0xFF7D85A0};
        for (int i = 0; i < lines.length; i++)
            ctx.drawTextWithShadow(textRenderer, lines[i], x + 7, y + 5 + i * 12, colors[i]);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void renderPlayerPreview(DrawContext ctx, int x1, int y1, int x2, int y2) {
        if (client.player == null) return;
        try {
            CosmeticTextures.ensureRegistered();
            EntityRenderer renderer = client.getEntityRenderDispatcher().getRenderer(client.player);
            EntityRenderState state = renderer.getAndUpdateRenderState(client.player, 1.0f);
            if (state instanceof LivingEntityRenderState living) {
                living.bodyYaw = 180f;
                living.relativeHeadYaw = 0f;
                living.pitch = 0f;
            }
            int boxH = Math.max(30, y2 - y1);
            int boxW = Math.max(30, x2 - x1);
            float scale = Math.max(24f, Math.min(boxH * 0.43f, boxW * 0.56f));
            Quaternionf rot = new Quaternionf()
                    .rotateZ((float) Math.PI)
                    .rotateX((float) Math.toRadians(previewPitch))
                    .rotateY((float) Math.toRadians(previewYaw));
            Vector3f translation = new Vector3f(0f, state.height / 2f + 0.0625f, 0f);
            ctx.addEntity(state, scale, translation, rot, null, x1, y1, x2, y2);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        Module hovered = null;
        int l = left(), t = top(), w = pw(), h = ph(), accent = Theme.accent();
        float p = Modules.on("animmenu") ? Anim.ease(opened, 220) : 1f;
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        shownScroll = Modules.on("animmenu") ? Anim.approach(shownScroll, scroll, dt, 18) : scroll;

        if (autoSpin && !draggingPreview) {
            targetYaw += dt * 42f;
        }
        previewYaw = Anim.approach(previewYaw, targetYaw, dt, 12f);
        previewPitch = Anim.approach(previewPitch, targetPitch, dt, 12f);

        float zoom = 0.9f + 0.1f * p;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(width / 2f, height / 2f);
        ctx.getMatrices().scale(zoom, zoom);
        ctx.getMatrices().translate(-width / 2f, -height / 2f);

        for (int i = 6; i > 1; i -= 2) Theme.round(ctx, l - i, t - i + 3, w + i * 2, h + i * 2, 8 + i, 0x24000000);
        Theme.round(ctx, l - 1, t - 1, w + 2, h + 2, 9, (accent & 0xFFFFFF) | 0x88000000);
        Theme.round(ctx, l, t, w, h, 8, 0xFF0E1019);
        Theme.round(ctx, l + 4, t + 4, SIDE - 4, h - 8, 6, 0xFF151824);
        ctx.fill(l + 18, t, l + w - 18, t + 1, (accent & 0xFFFFFF) | 0xAA000000);

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("hypen", "icon_32.png"), l + 10, t + 10, 0, 0, 20, 20, 20, 20);
        ctx.drawTextWithShadow(textRenderer, SmallCaps.of("HYPEN"), l + 35, t + 11, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, SmallCaps.of("CLIENT"), l + 35, t + 21, accent);

        int selected = java.util.Arrays.asList(TABS).indexOf(tab);
        float wanted = t + 40 + selected * 18;
        indicator = indicator < 0 || !Modules.on("animmenu") ? wanted : Anim.approach(indicator, wanted, dt, 20);
        if (search.isEmpty()) {
            Theme.round(ctx, l + 8, Math.round(indicator), SIDE - 12, 17, 5, accent);
            ctx.fill(l + 11, Math.round(indicator) + 1, l + SIDE - 7, Math.round(indicator) + 2, 0x45FFFFFF);
        }
        for (int i = 0; i < TABS.length; i++) {
            int y = t + 40 + i * 18;
            boolean active = search.isEmpty() && TABS[i].equals(tab);
            if (!active && in(mx, my, l + 8, y, SIDE - 12, 17))
                Theme.round(ctx, l + 8, y, SIDE - 12, 17, 5, 0x2AFFFFFF);
            ctx.drawItem(new ItemStack(ICONS[i]), l + 11, y);
            ctx.drawTextWithShadow(textRenderer, SmallCaps.of(TABS[i]), l + 31, y + 5, 0xFFFFFFFF);
        }
        if (h >= 216) {
            boolean hovHud = in(mx, my, l + 8, t + h - 28, SIDE - 12, 20);
            drawStyledButton(ctx, l + 8, t + h - 28, SIDE - 12, 20, "HUD Düzenle", hovHud, false, accent, 0xFFFFFFFF);
        }

        Theme.round(ctx, gridX(), t + 8, fullGridW(), 20, 6, 0xFF1A1E2E);
        ctx.fill(gridX() + 6, t + 8, gridX() + fullGridW() - 6, t + 9, 0x16FFFFFF);
        long active = Modules.ALL.values().stream().filter(m -> m.enabled).count();
        String count = active + "/" + Modules.ALL.size();
        ctx.drawTextWithShadow(textRenderer, SmallCaps.of(search.isEmpty() ? "Yaz: ara  |  Sağ tık: ayar" : search + "_"),
                gridX() + 8, t + 14, search.isEmpty() ? 0xFF6B728A : 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, count, gridX() + fullGridW() - textRenderer.getWidth(count) - 8, t + 14, accent);

        boolean cosView = cosmeticView();

        if (cosView) {
            for (int i = 0; i < COS_FILTERS.length; i++) {
                int[] b = filterButtonBounds(i);
                boolean activeFilter = cosFilter.equals(COS_FILTERS[i]);
                boolean hov = in(mx, my, b[0], b[1], b[2], b[3]);
                drawStyledButton(ctx, b[0], b[1], b[2], b[3], null, hov, activeFilter, accent, 0xFFFFFFFF);
                String lbl = textRenderer.trimToWidth(SmallCaps.of(COS_FILTERS[i]), b[2] - 4);
                ctx.drawCenteredTextWithShadow(textRenderer, lbl, b[0] + b[2] / 2, b[1] + 4, activeFilter ? 0xFFFFFFFF : 0xFFC8D0E4);
            }
        }

        ctx.enableScissor(gridX(), gridY(), gridX() + gridW(), gridY() + gridH());
        if (settings()) {
            String[] opts = options();
            for (int i = 0; i < opts.length; i++) {
                int y = gridY() + i * 26 - scroll;
                boolean hov = in(mx, my, gridX(), y, gridW(), 22);
                drawStyledButton(ctx, gridX(), y, gridW(), 22, null, hov, false, accent, 0xFFFFFFFF);
                ctx.fill(gridX() + 6, y + 6, gridX() + 9, y + 16, accent);
                ctx.drawTextWithShadow(textRenderer, SmallCaps.of(opts[i]), gridX() + 15, y + 7, 0xFFFFFFFF);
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
                float target = m.enabled ? 1f : 0f;
                m.anim = Modules.on("animswitch") ? Anim.approach(m.anim, target, dt, 16) : target;

                int edge = Anim.mix(0xFF282C3E, accent, Math.max(m.hover * 0.9f, m.anim * 0.72f));
                int bgTop = Anim.mix(0xFF1A1D2C, 0xFF252B42, Math.max(m.hover, m.anim * 0.35f));
                int bgBot = Anim.mix(0xFF131622, 0xFF1B2034, Math.max(m.hover, m.anim * 0.35f));
                Theme.round(ctx, x, y, cw - 4, CARD_H, 6, edge);
                Theme.round(ctx, x + 1, y + 1, cw - 6, CARD_H - 2, 5, bgBot);
                ctx.fillGradient(x + 2, y + 1, x + cw - 6, y + CARD_H - 2, bgTop, bgBot);
                ctx.fill(x + 4, y + 1, x + cw - 8, y + 2, m.enabled ? 0x35FFFFFF : 0x14FFFFFF);
                if (m.anim > 0.08f) {
                    ctx.fill(x + 1, y + 6, x + 3, y + CARD_H - 6, Anim.mix(0x00000000, accent, m.anim));
                }

                Icons.draw(ctx, m.id, x + 6, y + 5);
                String tag = cosView && Presence.isCosmetic(m.id) ? Presence.slotOf(m.id) : null;
                int tagReserve = tag != null ? (textRenderer.getWidth(tag) + 16) : 26;
                ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.name, Math.max(30, cw - tagReserve - 20)), x + 19, y + 5, 0xFFFFFFFF);

                if (tag != null) {
                    int tc = tagColor(tag, accent);
                    int tw = textRenderer.getWidth(tag) + 8;
                    int tx = x + cw - tw - 9;
                    Theme.round(ctx, tx, y + 4, tw, 11, 3, (tc & 0xFFFFFF) | 0x34000000);
                    ctx.drawTextWithShadow(textRenderer, tag, tx + 4, y + 6, tc);
                }

                String stateText = m.enabled ? (cosView && Presence.groupOf(m.id) != null ? "Takılı" : "Açık") : "Kapalı";
                ctx.drawTextWithShadow(textRenderer, SmallCaps.of(stateText), x + 7, y + 20, m.enabled ? accent : 0xFF6B728A);

                int sx = x + cw - 33, sy = y + 19;
                Theme.round(ctx, sx, sy, 23, 11, 5, Anim.mix(0xFF33384C, accent, m.anim));
                Theme.round(ctx, sx + 1 + Math.round(m.anim * 12), sy + 1, 9, 9, 4, 0xFFFFFFFF);
            }
            if (list.isEmpty())
                ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of("Sonuç yok"), gridX() + gridW() / 2, gridY() + 20, 0xFF6B728A);
        }
        ctx.disableScissor();

        int content = settings() ? options().length * 26 : (shown().size() + cols() - 1) / cols() * (CARD_H + 4);
        if (content > gridH()) {
            int bar = Math.max(16, gridH() * gridH() / content);
            int by = gridY() + (gridH() - bar) * Math.round(shownScroll) / (content - gridH());
            int barX = cosView ? gridX() + gridW() + 2 : l + w - 5;
            ctx.fill(barX, by, barX + 2, by + bar, accent);
        }

        if (cosView) {
            int px = previewX(), py = previewTop(), pW = previewW(), cardH = previewCardH();
            Theme.round(ctx, px - 1, py - 1, pW + 2, cardH + 2, 7, (accent & 0xFFFFFF) | 0x80000000);
            Theme.round(ctx, px, py, pW, cardH, 6, 0xFF131624);
            ctx.fillGradient(px + 2, py + 15, px + pW - 2, py + cardH - 2, 0x22000000, (accent & 0xFFFFFF) | 0x2A000000);
            ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of("Karakterin"), px + pW / 2, py + 5, accent);
            if (client.player == null) {
                ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of("Önizleme için"), px + pW / 2, py + cardH / 2 - 8, 0xFF8890A8);
                ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of("dünyaya gir"), px + pW / 2, py + cardH / 2 + 2, 0xFF8890A8);
            } else {
                String hint = draggingPreview ? "Dönüyor..." : "Sürükle: çevir";
                ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of(hint), px + pW / 2, py + cardH - 11, 0xFF7D85A0);
            }

            int rotY = py + cardH + 5;
            int rotGap = 3;
            int rotW = (pW - rotGap * 2) / 3;
            int lastRotW = pW - (rotW + rotGap) * 2;
            drawStyledButton(ctx, px, rotY, rotW, 17, "Ön", in(mx, my, px, rotY, rotW, 17), false, accent, 0xFFFFFFFF);
            drawStyledButton(ctx, px + rotW + rotGap, rotY, rotW, 17, "Arka", in(mx, my, px + rotW + rotGap, rotY, rotW, 17), false, accent, 0xFFFFFFFF);
            drawStyledButton(ctx, px + (rotW + rotGap) * 2, rotY, lastRotW, 17, "Dön",
                    in(mx, my, px + (rotW + rotGap) * 2, rotY, lastRotW, 17), autoSpin, accent, 0xFFFFFFFF);

            int btnY1 = rotY + 21;
            boolean hovColor = in(mx, my, px, btnY1, pW, 20);
            drawStyledButton(ctx, px, btnY1, pW, 20, null, hovColor, false, accent, 0xFFFFFFFF);
            Theme.round(ctx, px + 6, btnY1 + 5, 10, 10, 3, accent);
            ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(SmallCaps.of("Renk: " + Theme.ACCENT_NAMES[Theme.accent]), pW - 24), px + 21, btnY1 + 6, 0xFFFFFFFF);

            int btnY2 = btnY1 + 23;
            boolean hovClear = in(mx, my, px, btnY2, pW, 20);
            drawStyledButton(ctx, px, btnY2, pW, 20, "Tümünü Kapat", hovClear, false, 0xFFEF4444, hovClear ? 0xFFFCA5A5 : 0xFFD0D5E4);

            int statusY = btnY2 + 23;
            Theme.round(ctx, px, statusY, pW, 18, 5, 0xFF151824);
            String st = textRenderer.trimToWidth(Presence.statusText(), pW - 8);
            ctx.drawCenteredTextWithShadow(textRenderer, st, px + pW / 2, statusY + 5, Presence.statusColor());
        }

        ctx.getMatrices().popMatrix();

        if (cosView && client.player != null && p > 0.85f) {
            int px = previewX(), py = previewTop(), pW = previewW(), cardH = previewCardH();
            renderPlayerPreview(ctx, px + 4, py + 15, px + pW - 4, py + cardH - 13);
        }

        if (hovered != null && !draggingPreview) tooltip(ctx, hovered, mx, my);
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
        if (cosmeticView()) {
            for (int i = 0; i < COS_FILTERS.length; i++) {
                int[] b = filterButtonBounds(i);
                if (in(mx, my, b[0], b[1], b[2], b[3])) {
                    cosFilter = COS_FILTERS[i];
                    scroll = 0;
                    shownScroll = 0;
                    return true;
                }
            }
            int px = previewX(), py = previewTop(), pW = previewW(), cardH = previewCardH();
            if (client.player != null && in(mx, my, px, py, pW, cardH)) {
                draggingPreview = true;
                autoSpin = false;
                return true;
            }
            int rotY = py + cardH + 5;
            int rotGap = 3;
            int rotW = (pW - rotGap * 2) / 3;
            int lastRotW = pW - (rotW + rotGap) * 2;
            if (in(mx, my, px, rotY, rotW, 17)) {
                autoSpin = false;
                targetYaw = 0f;
                targetPitch = -4f;
                return true;
            }
            if (in(mx, my, px + rotW + rotGap, rotY, rotW, 17)) {
                autoSpin = false;
                targetYaw = 180f;
                targetPitch = -4f;
                return true;
            }
            if (in(mx, my, px + (rotW + rotGap) * 2, rotY, lastRotW, 17)) {
                autoSpin = !autoSpin;
                return true;
            }
            int btnY1 = rotY + 21;
            int btnY2 = btnY1 + 23;
            if (in(mx, my, px, btnY1, pW, 20)) {
                int dir = click.button() == 0 ? 1 : -1;
                Theme.accent = Math.floorMod(Theme.accent + dir, Theme.ACCENT_NAMES.length);
                Presence.markDirty();
                Config.save();
                return true;
            }
            if (in(mx, my, px, btnY2, pW, 20)) {
                for (String cid : Presence.COSMETICS) {
                    Module cm = Modules.ALL.get(cid);
                    if (cm != null) cm.enabled = false;
                }
                Presence.markDirty();
                Config.save();
                return true;
            }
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
                    case 0 -> {
                        Theme.accent = Math.floorMod(Theme.accent + dir, Theme.ACCENT_NAMES.length);
                        Presence.markDirty();
                    }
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
                Module clicked = list.get(i);
                if (click.button() == 1) {
                    client.setScreen(new ModuleScreen(this, clicked));
                } else {
                    Hypen.toggle(clicked);
                    if (clicked.enabled && !autoSpin && Presence.isCosmetic(clicked.id)) {
                        Float angle = Presence.previewYawFor(clicked.id);
                        if (angle != null) {
                            targetYaw = angle;
                            targetPitch = -4f;
                        }
                    }
                }
                return true;
            }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (!draggingPreview) return false;
        targetYaw += (float) offsetX * 1.45f;
        targetPitch = Math.max(-28f, Math.min(28f, targetPitch + (float) offsetY * 0.65f));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (draggingPreview) {
            draggingPreview = false;
            return true;
        }
        return super.mouseReleased(click);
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

package dev.hypen;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class HypenTitleScreen extends Screen {
    /** "Klasik Menü" seçilince kullanıcı "Hypen Menüsü" düğmesine basana kadar vanilla menü kalır. */
    public static boolean classic;

    public HypenTitleScreen() {
        super(Text.literal("Hypen Client"));
    }

    private void button(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(SmallCaps.of(text)), b -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    private int top() {
        return Math.max(2, height / 2 - 112);
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = top() + 74;
        button("Tek Oyunculu", x, y, 200, () -> client.setScreen(new SelectWorldScreen(this)));
        button("Çok Oyunculu", x, y + 24, 200, () -> client.setScreen(new MultiplayerScreen(this)));
        button("Kaynak Paketleri", x, y + 48, 98, () -> Packs.resourcePacks(this));
        button("Shader", x + 102, y + 48, 98, () -> Packs.shaders(this));
        button("Ayarlar", x, y + 72, 98, () -> client.setScreen(new OptionsScreen(this, client.options)));
        button("Hypen Menü", x + 102, y + 72, 98, () -> client.setScreen(new MenuScreen()));
        button("Kozmetik / Pelerin", x, y + 100, 200, () -> {
            MenuScreen.openTab("Kozmetik");
            client.setScreen(new MenuScreen());
        });
        button("Klasik Menü", x, y + 124, 98, () -> {
            classic = true;
            Config.save();
            client.setScreen(new TitleScreen());
        });
        button("Oyundan Çık", x + 102, y + 124, 98, client::scheduleStop);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        Backdrop.draw(ctx, width, height);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int t = top(), cx = width / 2, accent = Theme.accent();
        Theme.round(ctx, cx - 116, t + 64, 232, 162, 12, 0x3A000000);
        Theme.round(ctx, cx - 113, t + 63, 226, 160, 11, (accent & 0xFFFFFF) | 0x60000000);
        Theme.round(ctx, cx - 112, t + 64, 224, 158, 10, 0xB80E1220);
        ctx.fill(cx - 88, t + 64, cx + 88, t + 66, (accent & 0xFFFFFF) | 0xCC000000);
        super.render(ctx, mx, my, delta);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("hypen", "icon_128.png"),
                cx - 20, t, 0, 0, 40, 40, 40, 40);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(cx, t + 44);
        ctx.getMatrices().scale(2f, 2f);
        ctx.drawCenteredTextWithShadow(textRenderer, SmallCaps.of("Hypen Client"), 0, 0, 0xFFFFFFFF);
        ctx.getMatrices().popMatrix();
        ctx.drawTextWithShadow(textRenderer, "Minecraft 1.21.11", 4, height - 11, 0xFF8890A8);
        String legal = "Copyright Mojang AB. Do not distribute!";
        ctx.drawTextWithShadow(textRenderer, legal, width - textRenderer.getWidth(legal) - 4, height - 11, 0xFF8890A8);
    }
}

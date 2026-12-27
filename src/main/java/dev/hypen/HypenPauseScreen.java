package dev.hypen;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.OpenToLanScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.screen.advancement.AdvancementsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class HypenPauseScreen extends Screen {
    /** "Orijinal Menü" seçilince kullanıcı "Hypen Menüsü" düğmesine basana kadar vanilla ESC menüsü kalır. */
    public static boolean original;

    private final PressableWidget exit;
    private final List<PressableWidget> extras;
    private int panelH = 176;

    public HypenPauseScreen(GameMenuScreen vanilla) {
        super(Text.literal("Hypen"));
        this.exit = findExit(vanilla);
        this.extras = findExtras(vanilla);
    }

    /** Dünyadan çıkışı vanilla düğmesi yapar, böylece kayıt akışı aynı kalır. */
    private static PressableWidget findExit(Screen screen) {
        String menu = Text.translatable("menu.returnToMenu").getString();
        String disconnect = Text.translatable("menu.disconnect").getString();
        for (var widget : Screens.getButtons(screen)) {
            String label = widget.getMessage().getString();
            if (widget instanceof PressableWidget button && (label.equals(menu) || label.equals(disconnect)))
                return button;
        }
        return null;
    }

    /** Sunucunun (Server Links / Quick Actions / özel diyaloglar) veya diğer modların eklediği ekstra düğmeleri toplar. */
    private static List<PressableWidget> findExtras(Screen screen) {
        Set<String> standard = Set.of(
                Text.translatable("menu.returnToGame").getString(),
                Text.translatable("gui.advancements").getString(),
                Text.translatable("gui.stats").getString(),
                Text.translatable("menu.sendFeedback").getString(),
                Text.translatable("menu.reportBugs").getString(),
                Text.translatable("menu.feedback").getString(),
                Text.translatable("menu.options").getString(),
                Text.translatable("menu.shareToLan").getString(),
                Text.translatable("menu.playerReporting").getString(),
                Text.translatable("menu.returnToMenu").getString(),
                Text.translatable("menu.disconnect").getString(),
                SmallCaps.of("Hypen Menüsü")
        );
        List<PressableWidget> list = new ArrayList<>();
        for (var widget : Screens.getButtons(screen)) {
            if (!(widget instanceof PressableWidget button) || !button.visible) continue;
            String label = button.getMessage().getString();
            if (!label.isEmpty() && !standard.contains(label)) {
                list.add(button);
            }
        }
        return list;
    }

    private void button(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(SmallCaps.of(text)), b -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    private int top() {
        return Math.max(4, (height - panelH) / 2);
    }

    private void showOriginal() {
        original = true;
        Module esc = Modules.ALL.get("customesc");
        if (esc != null) esc.enabled = false;
        Config.save();
        client.setScreen(new GameMenuScreen(true));
    }

    @Override
    protected void init() {
        int extraRows = (extras.size() + 1) / 2;
        panelH = 176 + extraRows * 24;
        int x = width / 2 - 100, y = top() + 46;
        button("Oyuna Dön", x, y, 200, () -> client.setScreen(null));
        button("Gelişimler", x, y + 24, 98, () -> client.setScreen(
                new AdvancementsScreen(client.player.networkHandler.getAdvancementHandler(), this)));
        button("İstatistik", x + 102, y + 24, 98, () -> client.setScreen(
                new StatsScreen(this, client.player.getStatHandler())));
        button("Ayarlar", x, y + 48, 98, () -> client.setScreen(new OptionsScreen(this, client.options)));
        button("Hypen Menü", x + 102, y + 48, 98, () -> client.setScreen(new MenuScreen()));
        boolean canOpen = client.isInSingleplayer() && client.getServer() != null && !client.getServer().isRemote();
        if (canOpen)
            button("LAN'a Aç", x, y + 72, 98, () -> client.setScreen(new OpenToLanScreen(this)));
        button("Orijinal Menü", canOpen ? x + 102 : x, y + 72, canOpen ? 98 : 200, this::showOriginal);

        int curY = y + 96;
        for (int i = 0; i < extras.size(); i++) {
            PressableWidget extra = extras.get(i);
            boolean lastOdd = (i == extras.size() - 1) && (i % 2 == 0);
            int bx = (i % 2 == 0) ? x : x + 102;
            int bw = lastOdd ? 200 : 98;
            ButtonWidget copy = ButtonWidget.builder(extra.getMessage(),
                            b -> extra.onPress(new KeyInput(GLFW.GLFW_KEY_ENTER, 0, 0)))
                    .dimensions(bx, curY, bw, 20).build();
            copy.active = extra.active;
            addDrawableChild(copy);
            if (i % 2 == 1 || lastOdd) curY += 24;
        }

        button(client.isInSingleplayer() ? "Kaydet ve Çık" : "Bağlantıyı Kes", x, curY + 4, 200, () -> {
            if (exit != null) exit.onPress(new KeyInput(GLFW.GLFW_KEY_ENTER, 0, 0));
            else showOriginal();
        });
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0x90000000, 0xD0081228);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int t = top(), cx = width / 2, accent = Theme.accent();
        Theme.round(ctx, cx - 116, t + 2, 232, panelH + 4, 12, 0x3A000000);
        Theme.round(ctx, cx - 113, t - 1, 226, panelH + 2, 10, (accent & 0xFFFFFF) | 0x80000000);
        Theme.round(ctx, cx - 112, t, 224, panelH, 9, 0xF00F0F16);
        ctx.fill(cx - 88, t, cx + 88, t + 2, (accent & 0xFFFFFF) | 0xDD000000);
        super.render(ctx, mx, my, delta);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("hypen", "icon_48.png"),
                cx - 62, t + 10, 0, 0, 24, 24, 24, 24);
        ctx.drawTextWithShadow(textRenderer, SmallCaps.of("Hypen Client"), cx - 32, t + 18, 0xFFFFFFFF);
    }
}

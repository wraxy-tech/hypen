package dev.hypen;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Ana menüyü değiştirir, ESC menüsünü değiştirir, vanilla menülere dönüş düğmesi ekler. */
public final class Menus {
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen instanceof TitleScreen && Modules.on("customtitle") && !HypenTitleScreen.classic)
                client.setScreen(new HypenTitleScreen());
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // F3+ESC (menüsüz duraklatma) olduğu gibi kalır.
            // "Orijinal Menü" seçilince kullanıcı "Hypen Menüsü" düğmesine basana kadar kalır.
            if (client.currentScreen instanceof GameMenuScreen menu && menu.shouldShowMenu()
                    && Modules.on("customesc") && !HypenPauseScreen.original)
                client.setScreen(new HypenPauseScreen(menu));
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen && HypenTitleScreen.classic) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal(SmallCaps.of("Hypen Menüsü")), b -> {
                    HypenTitleScreen.classic = false;
                    Config.save();
                    client.setScreen(new HypenTitleScreen());
                }).dimensions(4, 4, 100, 20).build());
            }
            if (!(screen instanceof GameMenuScreen menu) || !menu.shouldShowMenu()) return;
            Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal(SmallCaps.of("Hypen Menüsü")), btn -> {
                HypenPauseScreen.original = false;
                Module esc = Modules.ALL.get("customesc");
                if (esc != null) esc.enabled = true;
                Config.save();
                client.setScreen(new HypenPauseScreen(menu));
            }).dimensions(6, height - 26, 100, 20).build());
        });
    }
}

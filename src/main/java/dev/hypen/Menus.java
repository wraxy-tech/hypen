package dev.hypen;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Ana menüyü değiştirir, duraklatma menüsüne Hypen düğmeleri ekler. */
public final class Menus {
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen instanceof TitleScreen && Modules.on("customtitle") && !HypenTitleScreen.classic)
                client.setScreen(new HypenTitleScreen());
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof GameMenuScreen) || !Modules.on("customtitle")) return;
            var buttons = Screens.getButtons(screen);
            String[] names = {"Hypen Menü", "Kaynak Paketleri", "Shader"};
            Runnable[] actions = {
                    () -> client.setScreen(new MenuScreen()),
                    () -> Packs.resourcePacks(screen),
                    () -> Packs.shaders(screen)
            };
            for (int i = 0; i < names.length; i++) {
                Runnable action = actions[i];
                buttons.add(ButtonWidget.builder(Text.literal(SmallCaps.of(names[i])), b -> action.run())
                        .dimensions(6, height - 72 + i * 22, 100, 20).build());
            }
        });
    }
}

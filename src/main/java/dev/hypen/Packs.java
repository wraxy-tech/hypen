package dev.hypen;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.minecraft.text.Text;

/** Oyun içinden kaynak paketi ve shader ekranlarını açar. */
public final class Packs {
    public static boolean hasIris() {
        return FabricLoader.getInstance().isModLoaded("iris");
    }

    public static void resourcePacks(Screen parent) {
        MinecraftClient c = MinecraftClient.getInstance();
        c.setScreen(new PackScreen(c.getResourcePackManager(), manager -> {
            c.options.refreshResourcePacks(manager);
            c.setScreen(parent);
        }, c.getResourcePackDir(), Text.translatable("resourcePack.title")));
    }

    /** Iris isteğe bağlı olduğu için API'sine yansıma ile erişilir. */
    public static void shaders(Screen parent) {
        if (!hasIris()) return;
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object iris = api.getMethod("getInstance").invoke(null);
            Object screen = api.getMethod("openMainIrisScreenObj", Object.class).invoke(iris, parent);
            MinecraftClient.getInstance().setScreen((Screen) screen);
        } catch (ReflectiveOperationException e) {
            System.err.println("[Hypen] Shader ekranı açılamadı: " + e);
        }
    }
}

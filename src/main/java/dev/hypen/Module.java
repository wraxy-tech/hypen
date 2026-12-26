package dev.hypen;

import java.util.function.Function;
import net.minecraft.client.MinecraftClient;

public class Module {
    public final String id, name, category;
    /** HUD yazısı; yazısız modüllerde null. */
    public final Function<MinecraftClient, String> text;
    public boolean enabled;
    public int x = -1, y = -1;
    // Son çizilen boyut (HUD editörü için)
    public int w, h;

    public Module(String id, String name, String category, Function<MinecraftClient, String> text) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.text = text;
    }

    public boolean movable() {
        return category.equals("HUD");
    }
}

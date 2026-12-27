package dev.hypen;

import dev.hypen.mixin.OptionAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Hypen implements ClientModInitializer {
    public static KeyBinding zoomKey;
    private KeyBinding menuKey;
    private int ticks;
    private boolean zooming;
    private Double oldGamma;

    public static void toggle(Module m) {
        m.enabled = !m.enabled;
        MinecraftClient c = MinecraftClient.getInstance();
        // Sohbete yalnızca senin gördüğün bir bilgi mesajı
        if (c.player != null) {
            String name = m.name.replace(" (Tek Oyunculu)", "");
            c.player.sendMessage(Badge.prefix(Text.empty()
                    .append(Text.literal(SmallCaps.of(name) + " "))
                    .append(Text.literal(SmallCaps.of(m.enabled ? "açık" : "kapalı"))
                            .formatted(m.enabled ? Formatting.GREEN : Formatting.RED))), false);
        }
        if (m.id.equals("stopwatch")) Modules.stopwatchStart = System.currentTimeMillis();
        if (!m.enabled && m.id.equals("sprint")) c.options.sprintKey.setPressed(false);
        if (!m.enabled && m.id.equals("sneak")) c.options.sneakKey.setPressed(false);
        Config.save();
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        Watermark.register();
        Welcome.register();
        ClientLifecycleEvents.CLIENT_STARTED.register(c -> {
            WindowIcon.apply(c);
            c.updateWindowTitle();
        });
        var category = KeyBinding.Category.create(Identifier.of("hypen", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.hypen.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.hypen.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        HudElementRegistry.addLast(Identifier.of("hypen", "hud"), (ctx, tick) -> {
            if (!(MinecraftClient.getInstance().currentScreen instanceof EditScreen)) Hud.render(ctx, false, tick.getTickProgress(false));
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient c) {
        fullbright(c);
        if (c.player == null) return;
        while (menuKey.wasPressed()) if (c.currentScreen == null) c.setScreen(new MenuScreen());

        for (Module m : Modules.ALL.values()) {
            if (m.key < 0) continue;
            boolean down = GLFW.glfwGetKey(c.getWindow().getHandle(), m.key) == GLFW.GLFW_PRESS;
            if (down && !m.keyDown && c.currentScreen == null) {
                toggle(m);
            }
            m.keyDown = down;
        }

        Target.update(c);
        Cheats.tick(c);
        Hud.speed = Math.hypot(c.player.getX() - c.player.lastX, c.player.getZ() - c.player.lastZ) * 20;

        boolean zoomNow = Modules.on("zoom") && zoomKey.isPressed();
        if (zoomNow != zooming && Modules.on("cinezoom")) c.options.smoothCameraEnabled = zoomNow;
        zooming = zoomNow;

        if (c.currentScreen == null) {
            if (Modules.on("sprint")) c.options.sprintKey.setPressed(true);
            if (Modules.on("sneak")) c.options.sneakKey.setPressed(true);
        }
        if (Modules.on("respawn") && c.player.isDead() && ticks % 20 == 0) c.player.requestRespawn();
        if (Modules.on("autototem") && SinglePlayer.active()) SinglePlayer.autoTotem(c);
        if (ticks++ % 600 == 0) Presence.sync(c);
    }

    @SuppressWarnings("unchecked")
    private void fullbright(MinecraftClient c) {
        var gamma = (OptionAccessor<Double>) (Object) c.options.getGamma();
        if (Modules.on("fullbright")) {
            if (oldGamma == null) oldGamma = c.options.getGamma().getValue();
            gamma.hypen$setRaw(16.0);
        } else if (oldGamma != null) {
            gamma.hypen$setRaw(oldGamma);
            oldGamma = null;
        }
    }
}

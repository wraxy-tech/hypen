package dev.hypen;

import dev.hypen.mixin.OptionAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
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
        // Aynı yuvadaki kozmetikler birbirinin yerine geçer (2 kafa, 2 kanat, 2 pelerin veya 2 iz aynı anda takılamaz)
        if (m.enabled) {
            String[] group = Presence.groupOf(m.id);
            if (group != null) {
                for (String otherId : group) {
                    if (otherId.equals(m.id)) continue;
                    Module other = Modules.ALL.get(otherId);
                    if (other != null) other.enabled = false;
                }
            }
        }
        if (m.id.equals("customesc")) HypenPauseScreen.original = !m.enabled;
        if (Presence.isCosmetic(m.id)) Presence.markDirty();
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null) {
            String name = m.name;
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

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerCosmeticLayer(PlayerEntityRenderer<?> renderer,
                                              LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper helper) {
        helper.register(new CosmeticFeatureRenderer((FeatureRendererContext) renderer));
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        Watermark.register();
        Welcome.register();
        Menus.register();
        Combat.register();
        ClientLifecycleEvents.CLIENT_STARTED.register(c -> {
            WindowIcon.apply(c);
            c.updateWindowTitle();
            CosmeticTextures.ensureRegistered();
        });
        var category = KeyBinding.Category.create(Identifier.of("hypen", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.hypen.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.hypen.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        HudElementRegistry.addLast(Identifier.of("hypen", "hud"), (ctx, tick) -> {
            if (!(MinecraftClient.getInstance().currentScreen instanceof EditScreen)) Hud.render(ctx, false, tick.getTickProgress(false));
        });
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer<?> playerRenderer) {
                registerCosmeticLayer(playerRenderer, registrationHelper);
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient c) {
        fullbright(c);
        if (ticks++ % 60 == 0 || Presence.consumeDirty()) Presence.sync(c);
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

        Combat.tick(c);
        Hud.speed = Math.hypot(c.player.getX() - c.player.lastX, c.player.getZ() - c.player.lastZ) * 20;

        Cosmetics.tick(c);

        boolean zoomNow = Modules.on("zoom") && zoomKey.isPressed();
        if (zoomNow != zooming && Modules.on("cinezoom")) c.options.smoothCameraEnabled = zoomNow;
        zooming = zoomNow;

        if (c.currentScreen == null) {
            if (Modules.on("sprint")) c.options.sprintKey.setPressed(true);
            if (Modules.on("sneak")) c.options.sneakKey.setPressed(true);
        }
        if (Modules.on("respawn") && c.player.isDead() && ticks % 20 == 0) c.player.requestRespawn();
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

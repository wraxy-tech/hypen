package dev.hypen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Parçacık tabanlı yürüyüş izleri. 3D kozmetikler CosmeticFeatureRenderer tarafından çizilir. */
public final class Cosmetics {
    private static int ticks;

    private static void spawn(MinecraftClient c, ParticleEffect effect, double x, double y, double z) {
        c.world.addParticleClient(effect, false, false, x, y, z, 0, 0, 0);
    }

    public static void tick(MinecraftClient c) {
        ticks++;
        if (c.world == null || c.player == null) return;
        for (var player : c.world.getPlayers()) {
            if (c.player.distanceTo(player) < 48) draw(c, player);
        }
    }

    private static void draw(MinecraftClient c, PlayerEntity p) {
        if (p.isInvisible() || p.isSpectator()) return;
        double x = p.getX(), y = p.getY(), z = p.getZ();
        boolean moving = Math.hypot(x - p.lastX, z - p.lastZ) > 0.02;
        if (!moving) return;

        var id = p.getUuid();
        double ox = (Math.random() - 0.5) * 0.25;
        double oz = (Math.random() - 0.5) * 0.25;

        if (ticks % 2 == 0) {
            if (Presence.wears(id, "trail")) {
                spawn(c, ParticleTypes.END_ROD, x + ox, y + 0.16, z + oz);
            }
            if (Presence.wears(id, "flametrail")) {
                spawn(c, ParticleTypes.FLAME, x + ox, y + 0.10, z + oz);
                if (ticks % 4 == 0) spawn(c, ParticleTypes.SMOKE, x + ox * 0.6, y + 0.22, z + oz * 0.6);
            }
            if (Presence.wears(id, "frost")) {
                spawn(c, ParticleTypes.SNOWFLAKE, x + ox, y + 0.18, z + oz);
                if (ticks % 4 == 0) {
                    spawn(c, new DustParticleEffect(0x7DD3FC, 0.7f), x - ox, y + 0.12, z - oz);
                }
            }
        }
        if (ticks % 3 == 0 && Presence.wears(id, "sakura")) {
            spawn(c, ParticleTypes.CHERRY_LEAVES, x + ox * 1.4, y + 0.75 + Math.random() * 0.4, z + oz * 1.4);
        }
        if (ticks % 7 == 0 && Presence.wears(id, "hearts")) {
            spawn(c, ParticleTypes.HEART, x + ox * 0.8, y + 0.55 + Math.random() * 0.25, z + oz * 0.8);
        }
    }
}

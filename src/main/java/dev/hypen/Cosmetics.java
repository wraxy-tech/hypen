package dev.hypen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Parçacıklarla yapılan kozmetikler. Aynı Hypen sunucusundakiler birbirininkini görür. */
public final class Cosmetics {
    private static int ticks;

    private static void spawn(MinecraftClient c, ParticleEffect effect, double x, double y, double z) {
        c.world.addParticleClient(effect, false, false, x, y, z, 0, 0, 0);
    }

    public static void tick(MinecraftClient c) {
        ticks++;
        for (var player : c.world.getPlayers())
            if (c.player.distanceTo(player) < 32) draw(c, player);
    }

    private static void draw(MinecraftClient c, PlayerEntity p) {
        if (p.isInvisible() || p.isSpectator()) return;
        double x = p.getX(), y = p.getY(), z = p.getZ();
        boolean moving = Math.hypot(x - p.lastX, z - p.lastZ) > 0.02;

        if (moving && ticks % 2 == 0) {
            if (Presence.wears(p.getUuid(), "trail")) spawn(c, ParticleTypes.END_ROD, x, y + 0.15, z);
            if (Presence.wears(p.getUuid(), "flametrail")) spawn(c, ParticleTypes.FLAME, x, y + 0.1, z);
        }
        if (moving && ticks % 8 == 0 && Presence.wears(p.getUuid(), "hearts")) spawn(c, ParticleTypes.HEART, x, y + 0.4, z);

        // Hale ve kanat görüşü kapatmasın diye birinci şahısta çizilmez
        if (p == c.player && c.options.getPerspective().isFirstPerson() || ticks % 3 != 0) return;
        var dust = new DustParticleEffect(Theme.accent() & 0xFFFFFF, 0.6f);
        if (Presence.wears(p.getUuid(), "halo")) {
            for (int i = 0; i < 12; i++) {
                double a = Math.PI * 2 * i / 12;
                spawn(c, dust, x + Math.cos(a) * 0.35, y + p.getHeight() + 0.3, z + Math.sin(a) * 0.35);
            }
        }
        if (Presence.wears(p.getUuid(), "wings")) {
            double yaw = Math.toRadians(p.bodyYaw);
            double backX = Math.sin(yaw) * 0.3, backZ = -Math.cos(yaw) * 0.3;
            double sideX = Math.cos(yaw), sideZ = Math.sin(yaw);
            for (int side = -1; side <= 1; side += 2)
                for (int i = 1; i <= 7; i++) {
                    double out = side * i * 0.13;
                    double top = y + 1.25 + Math.sin(i / 7.0 * Math.PI) * 0.45;
                    double bottom = y + 1.0 - Math.sin(i / 7.0 * Math.PI) * 0.35;
                    spawn(c, dust, x + backX + sideX * out, top, z + backZ + sideZ * out);
                    spawn(c, dust, x + backX + sideX * out, bottom, z + backZ + sideZ * out);
                }
        }
    }
}

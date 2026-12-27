package dev.hypen;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Yalnızca gösterge: son vuruş mesafesi ve art arda vuruş sayısı. */
public final class Combat {
    public static double reach;
    private static int combo;
    private static long lastHit;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity && player == MinecraftClient.getInstance().player) {
                Vec3d eye = player.getEyePos();
                Box box = entity.getBoundingBox();
                double x = Math.max(box.minX, Math.min(eye.x, box.maxX));
                double y = Math.max(box.minY, Math.min(eye.y, box.maxY));
                double z = Math.max(box.minZ, Math.min(eye.z, box.maxZ));
                reach = eye.distanceTo(new Vec3d(x, y, z));
                combo = combo() + 1;
                lastHit = System.currentTimeMillis();
            }
            return ActionResult.PASS;
        });
    }

    public static int combo() {
        return System.currentTimeMillis() - lastHit > 2500 ? 0 : combo;
    }

    /** Hasar alınca kombo sıfırlanır. */
    public static void tick(MinecraftClient c) {
        if (c.player.hurtTime > 0) combo = 0;
    }
}

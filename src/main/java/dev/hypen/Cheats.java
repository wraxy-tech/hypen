package dev.hypen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;

public final class Cheats {
    private static boolean wasFlying, wasGod;

    /** {id, menüdeki ad, açıklama} */
    public static final String[][] LIST = {
            {"fly", "Uçma", "Survival'da zıplaya iki kez basınca uçarsın"},
            {"god", "Ölümsüzlük", "Hasar almazsın"},
            {"heal", "Sınırsız Can", "Canın hep dolu kalır"},
            {"food", "Açlık Yok", "Tokluk hep dolu"},
            {"breath", "Sınırsız Nefes", "Su altında boğulmazsın"},
            {"extinguish", "Yanma Yok", "Alev anında söner"},
            {"nofall", "Düşme Hasarı Yok", "Yüksekten düşünce hasar almazsın"},
            {"repair", "Otomatik Tamir", "Eldeki eşya ve zırh yıpranmaz"},
            {"refill", "Sonsuz Eşya", "Eldeki yığın hep dolu"},
            {"cspeed", "Hız", "Daha hızlı koşarsın"},
            {"cjump", "Yüksek Zıplama", "Daha yükseğe zıplarsın"},
            {"cstrength", "Güç", "Daha çok vurursun"},
            {"chaste", "Hızlı Kazma", "Daha hızlı kazarsın"},
            {"cregen", "Yenilenme", "Canın zamanla dolar"},
            {"cresist", "Direnç", "Daha az hasar alırsın"},
    };

    public static void tick(MinecraftClient c) {
        if (c == null || c.player == null) return;
        var server = c.getServer();
        if (server == null) return;
        var id = c.player.getUuid();
        server.execute(() -> {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
            if (p != null && p.isAlive()) apply(p);
        });
    }

    private static void apply(ServerPlayerEntity p) {
        if (Modules.on("killaura")) killaura(p);
        var abilities = p.getAbilities();
        boolean survival = !p.isCreative() && !p.isSpectator();

        boolean fly = Modules.on("fly");
        if (fly && !abilities.allowFlying) {
            abilities.allowFlying = true;
            p.sendAbilitiesUpdate();
        } else if (!fly && wasFlying && survival) {
            abilities.allowFlying = false;
            abilities.flying = false;
            p.sendAbilitiesUpdate();
        }
        wasFlying = fly;

        boolean god = Modules.on("god");
        if (god && !abilities.invulnerable) {
            abilities.invulnerable = true;
            p.sendAbilitiesUpdate();
        } else if (!god && wasGod && survival) {
            abilities.invulnerable = false;
            p.sendAbilitiesUpdate();
        }
        wasGod = god;

        if (Modules.on("heal")) p.setHealth(p.getMaxHealth());
        if (Modules.on("food")) {
            p.getHungerManager().setFoodLevel(20);
            p.getHungerManager().setSaturationLevel(5f);
        }
        if (Modules.on("breath")) p.setAir(p.getMaxAir());
        if (Modules.on("extinguish")) p.extinguish();
        if (Modules.on("nofall")) p.fallDistance = 0;
        if (Modules.on("repair")) {
            for (int i = 0; i < p.getInventory().size(); i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (s.isDamaged()) s.setDamage(0);
            }
        }
        if (Modules.on("refill")) {
            ItemStack s = p.getMainHandStack();
            if (!s.isEmpty() && s.isStackable()) s.setCount(s.getMaxCount());
        }
        effect(p, "cspeed", StatusEffects.SPEED, 1);
        effect(p, "cjump", StatusEffects.JUMP_BOOST, 1);
        effect(p, "cstrength", StatusEffects.STRENGTH, 1);
        effect(p, "chaste", StatusEffects.HASTE, 1);
        effect(p, "cregen", StatusEffects.REGENERATION, 1);
        effect(p, "cresist", StatusEffects.RESISTANCE, 1);
    }

    /** Vuruş barı dolunca en yakın oyuncuya (bot) ya da canavara vurur. */
    private static void killaura(ServerPlayerEntity p) {
        if (p.isSpectator() || p.isUsingItem() || p.getAttackCooldownProgress(0f) < 1f) return;
        Entity best = null;
        for (Entity e : p.getEntityWorld().getOtherEntities(p, p.getBoundingBox().expand(3.5),
                e -> e.isAlive() && (e instanceof PlayerEntity || e instanceof Monster))) {
            if (p.distanceTo(e) > 4f || !p.canSee(e)) continue;
            if (best == null || p.distanceTo(e) < p.distanceTo(best)) best = e;
        }
        if (best == null) return;
        p.attack(best);
        p.swingHand(Hand.MAIN_HAND, true);
        p.resetTicksSinceLastAttack();
    }

    private static void effect(ServerPlayerEntity p, String id, RegistryEntry<StatusEffect> type, int level) {
        if (!Modules.on(id)) return;
        StatusEffectInstance current = p.getStatusEffect(type);
        // Süre azaldıkça yenilenir, kapatınca kendiliğinden biter
        if (current == null || current.getDuration() < 40)
            p.addStatusEffect(new StatusEffectInstance(type, 200, level, false, false));
    }
}

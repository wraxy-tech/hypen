package dev.hypen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Her özellik için küçük eşya simgesi. */
public final class Icons {
    private static final Map<String, Item> MAP = new HashMap<>();

    private static void put(Item item, String... ids) {
        for (String id : ids) MAP.put(id, item);
    }

    static {
        put(Items.CLOCK, "fps", "clock", "session", "mctime", "date");
        put(Items.COMPASS, "coords", "direction", "angle");
        put(Items.FILLED_MAP, "chunk", "chunkpos", "biome");
        put(Items.RECOVERY_COMPASS, "death");
        put(Items.FEATHER, "speed");
        put(Items.TORCH, "light");
        put(Items.GRASS_BLOCK, "target", "blocks");
        put(Items.NETHERRACK, "nether");
        put(Items.REDSTONE, "ping", "server", "memory");
        put(Items.LEVER, "cps", "keys");
        put(Items.PLAYER_HEAD, "players", "badge");
        put(Items.ZOMBIE_HEAD, "entities", "lookentity");
        put(Items.APPLE, "health", "lowhealth");
        put(Items.BREAD, "saturation");
        put(Items.EXPERIENCE_BOTTLE, "xp", "xpbottles");
        put(Items.IRON_PICKAXE, "held", "durability");
        put(Items.ARROW, "arrows");
        put(Items.TOTEM_OF_UNDYING, "totems", "respawn");
        put(Items.GOLDEN_APPLE, "gapples");
        put(Items.ENDER_PEARL, "pearls", "noportal");
        put(Items.IRON_CHESTPLATE, "armor");
        put(Items.POTION, "potions", "noeffects");
        put(Items.TARGET, "crosshair");
        put(Items.WATER_BUCKET, "weather", "nowater");
        put(Items.GLOWSTONE, "moon", "fullbright");
        put(Items.CHEST, "slots");
        put(Items.PUFFERFISH, "air", "nonausea");
        put(Items.FIREWORK_ROCKET, "rockets");
        put(Items.END_CRYSTAL, "crystals");
        put(Items.OBSIDIAN, "obsidian");
        put(Items.COOKED_BEEF, "steak");
        put(Items.ELYTRA, "elytra");
        put(Items.SPYGLASS, "zoom", "cinezoom", "novignette");
        put(Items.LEATHER_BOOTS, "sprint", "sneak", "nobob");
        put(Items.FIRE_CHARGE, "nofire");
        put(Items.CARVED_PUMPKIN, "nooverlay");
        put(Items.OAK_SIGN, "noscoreboard", "notitles");
        put(Items.WITHER_SKELETON_SKULL, "nobossbar");
        put(Items.REDSTONE_TORCH, "nohurtcam");
        put(Items.PURPLE_DYE, "chroma");
        put(Items.PAPER, "background", "animchat");
        put(Items.ELYTRA, "wings", "dragonwings", "butterfly");
        put(Items.NETHERITE_SWORD, "katana");
        put(Items.RED_WOOL, "scarf");
        put(Items.BLUE_BANNER, "cape");
        put(Items.PURPLE_BANNER, "cape_galaxy");
        put(Items.RED_BANNER, "cape_fire");
        put(Items.GREEN_BANNER, "cape_emerald");
        put(Items.PINK_BANNER, "cape_sakura");
        put(Items.BLACK_BANNER, "cape_shadow");
        put(Items.GOLDEN_HELMET, "halo", "crown");
        put(Items.NETHERITE_HELMET, "horns");
        put(Items.PINK_DYE, "catears");
        put(Items.AMETHYST_SHARD, "glasses", "orbs");
        put(Items.NETHER_STAR, "aura");
        put(Items.END_ROD, "trail");
        put(Items.BLAZE_POWDER, "flametrail");
        put(Items.POPPY, "hearts");
        put(Items.CHERRY_SAPLING, "sakura");
        put(Items.SNOWBALL, "frost");
        put(Items.BOW, "reach");
        put(Items.BLAZE_POWDER, "combo", "lowfire");
        put(Items.SPLASH_POTION, "potcount");
        put(Items.SHIELD, "offhand");
        put(Items.PAINTING, "pack");
        put(Items.CLOCK, "session", "timestamps");
        put(Items.REDSTONE, "memory");
        put(Items.ZOMBIE_HEAD, "entities");
        put(Items.PAINTING, "customtitle");
        put(Items.ITEM_FRAME, "customesc");
        put(Items.WHEAT, "farm");
        put(Items.OBSIDIAN, "portal");
        put(Items.BARRIER, "fullwarn");
        put(Items.SPYGLASS, "animzoom");
        put(Items.NAME_TAG, "animtab");
        put(Items.PAINTING, "animmenu");
        put(Items.LEVER, "animswitch");
        put(Items.NETHER_STAR, "watermark");
        put(Items.OAK_SIGN, "buttons");
        put(Items.PLAYER_HEAD, "home");
        put(Items.COMPASS, "waypoint");
        put(Items.CLOCK, "stopwatch");
        put(Items.TOTEM_OF_UNDYING, "totemwarn");
        put(Items.IRON_CHESTPLATE, "armorwarn");
    }

    /** 10x10 piksellik simge çizer. */
    public static void draw(DrawContext ctx, String id, int x, int y) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(0.625f, 0.625f);
        ctx.drawItem(new ItemStack(MAP.getOrDefault(id, Items.PAPER)), 0, 0);
        ctx.getMatrices().popMatrix();
    }
}

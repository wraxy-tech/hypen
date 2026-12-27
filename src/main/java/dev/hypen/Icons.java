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
        put(Items.NETHERITE_SWORD, "killaura");
        put(Items.CREEPER_HEAD, "mobesp");
        put(Items.WHEAT, "animalesp");
        put(Items.DIAMOND, "itemesp");
        put(Items.ELYTRA, "fly");
        put(Items.TOTEM_OF_UNDYING, "god");
        put(Items.APPLE, "heal");
        put(Items.BREAD, "food");
        put(Items.PUFFERFISH, "breath");
        put(Items.WATER_BUCKET, "extinguish");
        put(Items.FEATHER, "nofall");
        put(Items.ANVIL, "repair");
        put(Items.CHEST, "refill");
        put(Items.SUGAR, "cspeed");
        put(Items.RABBIT_FOOT, "cjump");
        put(Items.DIAMOND_SWORD, "cstrength");
        put(Items.IRON_PICKAXE, "chaste");
        put(Items.GOLDEN_APPLE, "cregen");
        put(Items.SHIELD, "cresist");
        put(Items.SPYGLASS, "animzoom");
        put(Items.NAME_TAG, "animtab");
        put(Items.PAINTING, "animmenu");
        put(Items.LEVER, "animswitch");
        put(Items.NETHER_STAR, "watermark");
        put(Items.OAK_SIGN, "buttons");
        put(Items.ENDER_EYE, "esp2d");
        put(Items.ARROW, "tracer");
        put(Items.DIAMOND_SWORD, "hitguide");
        put(Items.PLAYER_HEAD, "targethud", "playeresp");
        put(Items.NAME_TAG, "nametags");
        put(Items.ENDER_EYE, "esp");
        put(Items.TOTEM_OF_UNDYING, "autototem");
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

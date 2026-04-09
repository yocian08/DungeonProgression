package com.dungeonprogression.managers;

import com.dungeonprogression.DungeonProgression;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class LootSystem {

    private final Random random = new Random();

    public LootSystem(final DungeonProgression plugin) {
        // Plugin instance kept for future config-driven loot tuning.
    }

    public ItemStack generateLoot(final int tier, final Player player) {
        final int roll = random.nextInt(100);
        if (roll < Math.min(45, 10 + (tier * 6))) {
            return generateRareLoot(tier, player);
        }
        return generateCommonLoot(tier);
    }

    public ItemStack generateEpicLoot(final int tier, final Player player) {
        if (random.nextBoolean()) {
            return generateEpicWeapon(tier, player);
        }
        return generateEpicArmor(tier, player);
    }

    private ItemStack generateCommonLoot(final int tier) {
        final int roll = random.nextInt(4);
        return switch (roll) {
            case 0 -> new ItemStack(Material.GOLD_NUGGET, 8 + (tier * 4));
            case 1 -> new ItemStack(Material.GOLDEN_APPLE, Math.max(1, tier / 2));
            case 2 -> new ItemStack(Material.EXPERIENCE_BOTTLE, 2 + tier);
            default -> new ItemStack(Material.IRON_INGOT, 2 + tier);
        };
    }

    private ItemStack generateRareLoot(final int tier, final Player player) {
        if (random.nextBoolean()) {
            return generateRareWeapon(tier, player);
        }
        return generateRareArmor(tier, player);
    }

    private ItemStack generateRareWeapon(final int tier, final Player player) {
        final Material material = random.nextBoolean() ? Material.DIAMOND_SWORD : Material.BOW;
        final ItemStack item = new ItemStack(material);
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.setDisplayName(ChatColor.GOLD + "Rare " + weaponName(material));
        final List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Dropped in " + player.getWorld().getName());
        lore.add(ChatColor.AQUA + "Tier " + tier + " rare loot");
        lore.add(ChatColor.RED + "+" + (6 + (tier * 3)) + "% Damage");
        meta.setLore(lore);

        if (material == Material.BOW) {
            meta.addEnchant(Enchantment.POWER, Math.min(5, 1 + tier), true);
        } else {
            meta.addEnchant(Enchantment.SHARPNESS, Math.min(5, 1 + tier), true);
        }
        meta.addEnchant(Enchantment.UNBREAKING, Math.min(3, 1 + (tier / 2)), true);

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack generateRareArmor(final int tier, final Player player) {
        final Material[] pieces = {
            Material.DIAMOND_HELMET,
            Material.DIAMOND_CHESTPLATE,
            Material.DIAMOND_LEGGINGS,
            Material.DIAMOND_BOOTS
        };
        final Material material = pieces[random.nextInt(pieces.length)];
        final ItemStack item = new ItemStack(material);
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.setDisplayName(ChatColor.GOLD + "Rare " + armorName(material));
        final List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Dropped in " + player.getWorld().getName());
        lore.add(ChatColor.AQUA + "Tier " + tier + " rare loot");
        lore.add(ChatColor.BLUE + "+" + (4 + (tier * 2)) + "% Defense");
        meta.setLore(lore);

        meta.addEnchant(Enchantment.PROTECTION, Math.min(4, 1 + tier), true);
        meta.addEnchant(Enchantment.UNBREAKING, Math.min(3, 1 + (tier / 2)), true);

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack generateEpicWeapon(final int tier, final Player player) {
        final Material material = random.nextBoolean() ? Material.NETHERITE_SWORD : Material.NETHERITE_AXE;
        final ItemStack item = new ItemStack(material);
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.setDisplayName(ChatColor.DARK_PURPLE + "Epic " + weaponName(material));
        final List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GOLD + "Epic drop");
        lore.add(ChatColor.AQUA + "Tier " + tier + " completion reward");
        lore.add(ChatColor.RED + "+" + (18 + (tier * 8)) + "% Damage");
        lore.add(ChatColor.GRAY + "Bound to " + player.getName() + "'s run");
        meta.setLore(lore);

        meta.addEnchant(Enchantment.SHARPNESS, Math.min(7, tier + 2), true);
        meta.addEnchant(Enchantment.FIRE_ASPECT, Math.min(2, 1 + (tier / 3)), true);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack generateEpicArmor(final int tier, final Player player) {
        final Material[] pieces = {
            Material.NETHERITE_HELMET,
            Material.NETHERITE_CHESTPLATE,
            Material.NETHERITE_LEGGINGS,
            Material.NETHERITE_BOOTS
        };
        final Material material = pieces[random.nextInt(pieces.length)];
        final ItemStack item = new ItemStack(material);
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.setDisplayName(ChatColor.DARK_PURPLE + "Epic " + armorName(material));
        final List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GOLD + "Epic drop");
        lore.add(ChatColor.AQUA + "Tier " + tier + " completion reward");
        lore.add(ChatColor.BLUE + "+" + (14 + (tier * 6)) + "% Defense");
        lore.add(ChatColor.GRAY + "Bound to " + player.getName() + "'s run");
        meta.setLore(lore);

        meta.addEnchant(Enchantment.PROTECTION, Math.min(6, tier + 1), true);
        meta.addEnchant(Enchantment.THORNS, Math.min(3, 1 + (tier / 2)), true);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);

        item.setItemMeta(meta);
        return item;
    }

    private String weaponName(final Material material) {
        return switch (material) {
            case BOW -> "Longbow";
            case NETHERITE_AXE -> "War Axe";
            case NETHERITE_SWORD, DIAMOND_SWORD -> "Blade";
            default -> "Weapon";
        };
    }

    private String armorName(final Material material) {
        return switch (material) {
            case DIAMOND_HELMET, NETHERITE_HELMET -> "Helm";
            case DIAMOND_CHESTPLATE, NETHERITE_CHESTPLATE -> "Chestplate";
            case DIAMOND_LEGGINGS, NETHERITE_LEGGINGS -> "Leggings";
            case DIAMOND_BOOTS, NETHERITE_BOOTS -> "Boots";
            default -> "Armor";
        };
    }
}

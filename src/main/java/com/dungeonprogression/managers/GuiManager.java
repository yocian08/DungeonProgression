package com.dungeonprogression.managers;

import com.dungeonprogression.DungeonProgression;
import com.dungeonprogression.managers.PlayerProgressionManager.RankInfo;
import com.dungeonprogression.model.DungeonDefinition;
import com.dungeonprogression.model.PlayerData;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class GuiManager {

    private static final String MENU_DUNGEON = "dungeon_menu";
    private static final String MENU_SHOP_MAIN = "shop_main";
    private static final String MENU_SHOP_TAGS = "shop_tags";
    private static final String MENU_SHOP_MULTIPLIERS = "shop_multipliers";
    private static final String MENU_SHOP_ENCHANTS = "shop_enchants";
    private static final String MENU_SHOP_UTILITY = "shop_utility";
    private static final String MENU_BATTLEPASS = "battlepass_menu";

    private final DungeonProgression plugin;

    public GuiManager(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    public void openDungeonMenu(final Player player) {
        final int rows = clampRows(plugin.getConfig().getInt("gui.dungeon.rows", 6));
        final Inventory inventory = createMenu(
                MENU_DUNGEON,
                rows * 9,
                plugin.getConfig().getString("gui.dungeon.title", "&8Dungeon Selector"));

        fill(inventory, Material.GRAY_STAINED_GLASS_PANE, "&7");

        final int level = plugin.getProgressionManager().getPlayerLevel(player.getUniqueId());
        final List<DungeonDefinition> dungeons = plugin.getDungeonManager()
                .getAllDungeons()
                .stream()
                .sorted(Comparator.comparingInt(DungeonDefinition::getTier))
                .toList();

        int slot = 10;
        for (DungeonDefinition dungeon : dungeons) {
            if (slot >= (rows * 9) - 10) {
                break;
            }
            if (slot % 9 == 8) {
                slot += 2;
            }

            final boolean unlocked = level >= dungeon.getMinimumLevel();
            final Material icon = dungeonIcon(dungeon.getTier());

            final List<String> lore = new ArrayList<>();
            lore.add("&7Tier: &e" + dungeon.getTier());
            lore.add("&7Requires: &eLevel " + dungeon.getMinimumLevel());
            lore.add("&7Objectives:");
            lore.add("&c - Kills: &e" + dungeon.getEnemyCount());
            lore.add("&6 - Mining: &e" + dungeon.getMiningTarget() + " (" + dungeon.getOreMaterial().name() + ")");
            lore.add("&b - Generators: &e" + dungeon.getGeneratorTarget());
            lore.add("&7Status: " + (unlocked ? "&aUNLOCKED" : "&cLOCKED"));
            lore.add(unlocked ? "&aClick to start." : "&cLevel up to unlock.");

            final ItemStack item = item(
                    icon,
                    (unlocked ? "&a" : "&c") + dungeon.getName(),
                    lore,
                    unlocked ? "dungeon_start" : null,
                    unlocked ? dungeon.getId() : null);
            inventory.setItem(slot, item);
            slot++;
        }

        final PlayerProgressionManager progression = plugin.getProgressionManager();
        final RankInfo currentRank = progression.getCurrentRank(level);
        final RankInfo nextRank = progression.getNextRank(level);
        final List<String> rankLore = new ArrayList<>();
        rankLore.add("&7Level: &e" + level);
        rankLore.add("&7Current Rank: " + currentRank.display());
        if (nextRank != null) {
            rankLore.add("&7Next Rank: " + nextRank.display());
            rankLore.add("&7Rank Up Requirement: &eLevel " + nextRank.requiredLevel());
            rankLore.add("&7Need: &e" + Math.max(0, nextRank.requiredLevel() - level) + " levels");
        } else {
            rankLore.add("&6You are max rank.");
        }
        rankLore.add("&7Use /progression for full stats.");

        final int rankSlot = clampSlot(plugin.getConfig().getInt("gui.dungeon.rank-slot", 4), rows * 9);
        inventory.setItem(rankSlot, item(Material.NETHER_STAR, "&eYour Rank Progress", rankLore, null, null));

        final List<String> currencyLore = List.of(
                "&7Shards: &b" + progression.getShards(player.getUniqueId()),
                "&7Money: &a$" + String.format("%.2f", progression.getMoney(player.getUniqueId())),
                "&7BattlePass Tier: &d" + progression.getPlayerData(player.getUniqueId()).getBattlePassTier(),
                "&eClick to open shop");
        inventory.setItem(rows * 9 - 5, item(Material.EMERALD, "&aCurrencies", currencyLore, "open_shop", "main"));
        inventory.setItem(rows * 9 - 3, item(Material.BOOK, "&dBattlePass", List.of("&eClick to view battlepass"),
                "open_battlepass", "main"));

        player.openInventory(inventory);
    }

    public void openShopMain(final Player player) {
        final Inventory inventory = createMenu(
                MENU_SHOP_MAIN,
                27,
                plugin.getConfig().getString("gui.shop.title", "&8Dungeon Shop"));

        fill(inventory, Material.BLACK_STAINED_GLASS_PANE, "&7");
        inventory.setItem(10, item(Material.NAME_TAG, "&bTag Shop",
                List.of("&7Buy and equip name tags.", "&eClick to open"), "open_shop", "tags"));
        inventory.setItem(12, item(Material.BLAZE_POWDER, "&6Multiplier Shop",
                List.of("&7Buy XP and damage multipliers.", "&eClick to open"), "open_shop", "multipliers"));
        inventory.setItem(14, item(Material.ENCHANTED_BOOK, "&dEnchant Shop",
                List.of("&7Buy enchant books.", "&eClick to open"), "open_shop", "enchants"));
        inventory.setItem(16, item(Material.GOLDEN_APPLE, "&aUtility Shop",
                List.of("&7Consumables and grind helpers.", "&eClick to open"), "open_shop", "utility"));

        final PlayerProgressionManager progression = plugin.getProgressionManager();
        inventory.setItem(4, item(Material.EMERALD, "&aWallet",
                List.of("&7Shards: &b" + progression.getShards(player.getUniqueId()),
                        "&7Money: &a$" + String.format("%.2f", progression.getMoney(player.getUniqueId()))),
                null, null));

        player.openInventory(inventory);
    }

    public void openBattlePassMenu(final Player player) {
        final Inventory inventory = createMenu(
                MENU_BATTLEPASS,
                27,
                plugin.getConfig().getString("gui.battlepass.title", "&8BattlePass"));

        fill(inventory, Material.PURPLE_STAINED_GLASS_PANE, "&7");

        final PlayerData data = plugin.getProgressionManager().getPlayerData(player.getUniqueId());
        final int tierXp = Math.max(20, plugin.getConfig().getInt("battlepass.tier-xp", 220));
        final int maxTier = Math.max(1, plugin.getConfig().getInt("battlepass.max-tier", 100));

        inventory.setItem(11, item(Material.NETHER_STAR, "&dBattlePass Progress",
                List.of(
                        "&7Tier: &e" + data.getBattlePassTier() + "&7/&e" + maxTier,
                        "&7XP: &e" + data.getBattlePassXp() + "&7/&e" + tierXp,
                        "&7Kills: &c" + data.getBattlePassKills(),
                        "&7Mines: &6" + data.getBattlePassMines(),
                        "&7Dungeon Clears: &b" + data.getBattlePassCompletions()),
                null, null));

        inventory.setItem(15, item(Material.CHEST, "&aTier Reward Preview",
                List.of(
                        "&7Shards per tier: &b" + plugin.getConfig().getInt("battlepass.rewards.shards-per-tier", 10),
                        "&7Money per tier: &a$" + String.format("%.2f",
                                plugin.getConfig().getDouble("battlepass.rewards.money-per-tier", 150.0)),
                        "&7Player XP per tier: &e" + plugin.getConfig().getInt("battlepass.rewards.player-xp-per-tier", 250),
                        "&7Rewards are granted automatically."),
                null, null));

        inventory.setItem(22, item(Material.EMERALD, "&aOpen Shop",
                List.of("&7Buy upgrades to grind faster.", "&eClick to open"), "open_shop", "main"));
        player.openInventory(inventory);
    }

    public void handleClick(final InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        final Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof MenuHolder)) {
            return;
        }

        event.setCancelled(true);

        final ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }

        final ItemMeta meta = clicked.getItemMeta();
        if (meta == null) {
            return;
        }

        final String action = meta.getPersistentDataContainer().get(menuActionKey(), PersistentDataType.STRING);
        final String value = meta.getPersistentDataContainer().get(menuValueKey(), PersistentDataType.STRING);
        if (action == null) {
            return;
        }

        switch (action) {
            case "dungeon_start" -> {
                player.closeInventory();
                plugin.getDungeonManager().startDungeon(player, value == null ? "" : value.toLowerCase());
            }
            case "open_shop" -> openShopByValue(player, value);
            case "open_battlepass" -> openBattlePassMenu(player);
            case "buy_tag" -> handleBuyTag(player, value);
            case "buy_xp_multiplier" -> buyXpMultiplier(player);
            case "buy_damage_multiplier" -> buyDamageMultiplier(player);
            case "buy_enchant" -> buyEnchantBook(player, value);
            case "buy_item" -> buyUtilityItem(player, value);
            default -> player.sendMessage(ChatColor.RED + "Unknown menu action.");
        }
    }

    public void handleDrag(final InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MenuHolder) {
            event.setCancelled(true);
        }
    }

    public void openTagShop(final Player player) {
        final Inventory inventory = createMenu(
                MENU_SHOP_TAGS,
                54,
                plugin.getConfig().getString("gui.shop.tag-title", "&8Tag Shop"));
        fill(inventory, Material.GRAY_STAINED_GLASS_PANE, "&7");

        final ConfigurationSection section = plugin.getConfig().getConfigurationSection("shop.tags");
        if (section == null) {
            player.sendMessage(ChatColor.RED + "No tags configured.");
            return;
        }

        int slot = 10;
        for (String id : section.getKeys(false)) {
            if (slot >= 45) {
                break;
            }
            if (slot % 9 == 8) {
                slot += 2;
            }

            final String display = section.getString(id + ".display", "&7Tag");
            final int costShards = Math.max(0, section.getInt(id + ".cost-shards", 0));
            final double costMoney = Math.max(0.0, section.getDouble(id + ".cost-money", 0.0));

            final PlayerData data = plugin.getProgressionManager().getPlayerData(player.getUniqueId());
            final boolean unlocked = data.hasTag(id);
            final boolean active = id.equalsIgnoreCase(data.getActiveTagId());

            final List<String> lore = new ArrayList<>();
            lore.add("&7Tag: " + color(display));
            lore.add("&7Cost: &b" + costShards + " shards &7+ &a$" + String.format("%.2f", costMoney));
            lore.add("&7Status: " + (active ? "&aACTIVE" : unlocked ? "&eUNLOCKED" : "&cLOCKED"));
            lore.add(active ? "&7Already equipped." : unlocked ? "&aClick to equip." : "&eClick to purchase.");

            final Material material = parseMaterial(section.getString(id + ".material"), Material.NAME_TAG);
            inventory.setItem(slot, item(material, "&f" + stripColors(color(display)), lore, "buy_tag", id));
            slot++;
        }

        inventory.setItem(49, item(Material.BARRIER, "&cBack", List.of("&eReturn to shop"), "open_shop", "main"));
        player.openInventory(inventory);
    }

    public void openMultiplierShop(final Player player) {
        final Inventory inventory = createMenu(
                MENU_SHOP_MULTIPLIERS,
                27,
                plugin.getConfig().getString("gui.shop.multiplier-title", "&8Multiplier Shop"));
        fill(inventory, Material.LIGHT_BLUE_STAINED_GLASS_PANE, "&7");

        final PlayerData data = plugin.getProgressionManager().getPlayerData(player.getUniqueId());
        final int xpNext = data.getXpMultiplierLevel() + 1;
        final int damageNext = data.getDamageMultiplierLevel() + 1;

        final int xpShardCost = plugin.getConfig().getInt("shop.multipliers.xp-base-shards", 40)
                + (xpNext * plugin.getConfig().getInt("shop.multipliers.xp-shards-per-level", 15));
        final double xpMoneyCost = plugin.getConfig().getDouble("shop.multipliers.xp-base-money", 300.0)
                + (xpNext * plugin.getConfig().getDouble("shop.multipliers.xp-money-per-level", 175.0));

        final int damageShardCost = plugin.getConfig().getInt("shop.multipliers.damage-base-shards", 50)
                + (damageNext * plugin.getConfig().getInt("shop.multipliers.damage-shards-per-level", 18));
        final double damageMoneyCost = plugin.getConfig().getDouble("shop.multipliers.damage-base-money", 450.0)
                + (damageNext * plugin.getConfig().getDouble("shop.multipliers.damage-money-per-level", 220.0));

        inventory.setItem(11, item(Material.EXPERIENCE_BOTTLE, "&eXP Multiplier Upgrade",
                List.of(
                        "&7Current Level: &e" + data.getXpMultiplierLevel(),
                        "&7Current Multiplier: &e" + String.format("%.2fx",
                                plugin.getProgressionManager().getXpMultiplier(player.getUniqueId())),
                        "&7Upgrade Cost: &b" + xpShardCost + " shards &7+ &a$" + String.format("%.2f", xpMoneyCost),
                        "&aClick to purchase"),
                "buy_xp_multiplier", "xp"));

        inventory.setItem(15, item(Material.IRON_SWORD, "&cDamage Multiplier Upgrade",
                List.of(
                        "&7Current Level: &e" + data.getDamageMultiplierLevel(),
                        "&7Current Multiplier: &e" + String.format("%.2fx",
                                plugin.getProgressionManager().getDamageMultiplier(player.getUniqueId())),
                        "&7Upgrade Cost: &b" + damageShardCost + " shards &7+ &a$" + String.format("%.2f", damageMoneyCost),
                        "&aClick to purchase"),
                "buy_damage_multiplier", "damage"));

        inventory.setItem(22, item(Material.BARRIER, "&cBack", List.of("&eReturn to shop"), "open_shop", "main"));
        player.openInventory(inventory);
    }

    public void openEnchantShop(final Player player) {
        final Inventory inventory = createMenu(
                MENU_SHOP_ENCHANTS,
                27,
                plugin.getConfig().getString("gui.shop.enchant-title", "&8Enchant Shop"));
        fill(inventory, Material.MAGENTA_STAINED_GLASS_PANE, "&7");

        inventory.setItem(10, item(Material.ENCHANTED_BOOK, "&dSharpness Book",
                List.of("&7Gives Sharpness V", "&7Cost: &b30 shards &7+ &a$250", "&aClick to buy"),
                "buy_enchant", "sharpness"));
        inventory.setItem(13, item(Material.ENCHANTED_BOOK, "&dProtection Book",
                List.of("&7Gives Protection IV", "&7Cost: &b30 shards &7+ &a$250", "&aClick to buy"),
                "buy_enchant", "protection"));
        inventory.setItem(16, item(Material.ENCHANTED_BOOK, "&dUnbreaking Book",
                List.of("&7Gives Unbreaking III", "&7Cost: &b24 shards &7+ &a$180", "&aClick to buy"),
                "buy_enchant", "unbreaking"));

        inventory.setItem(22, item(Material.BARRIER, "&cBack", List.of("&eReturn to shop"), "open_shop", "main"));
        player.openInventory(inventory);
    }

    public void openUtilityShop(final Player player) {
        final Inventory inventory = createMenu(
                MENU_SHOP_UTILITY,
                27,
                plugin.getConfig().getString("gui.shop.utility-title", "&8Utility Shop"));
        fill(inventory, Material.GREEN_STAINED_GLASS_PANE, "&7");

        inventory.setItem(10, item(Material.GOLDEN_APPLE, "&6Golden Apples x8",
                List.of("&7Cost: &b10 shards &7+ &a$120", "&aClick to buy"), "buy_item", "gapple"));
        inventory.setItem(13, item(Material.EXPERIENCE_BOTTLE, "&eXP Bottles x16",
                List.of("&7Cost: &b8 shards &7+ &a$95", "&aClick to buy"), "buy_item", "xp_bottle"));
        inventory.setItem(16, item(Material.TOTEM_OF_UNDYING, "&cTotem of Undying",
                List.of("&7Cost: &b45 shards &7+ &a$900", "&aClick to buy"), "buy_item", "totem"));

        inventory.setItem(22, item(Material.BARRIER, "&cBack", List.of("&eReturn to shop"), "open_shop", "main"));
        player.openInventory(inventory);
    }

    private void handleBuyTag(final Player player, final String tagId) {
        if (tagId == null || tagId.isBlank()) {
            return;
        }

        final ConfigurationSection section = plugin.getConfig().getConfigurationSection("shop.tags." + tagId);
        if (section == null) {
            player.sendMessage(ChatColor.RED + "Tag not found.");
            return;
        }

        final PlayerProgressionManager progression = plugin.getProgressionManager();
        final PlayerData data = progression.getPlayerData(player.getUniqueId());
        if (data.hasTag(tagId)) {
            progression.setActiveTag(player.getUniqueId(), tagId);
            plugin.getPlayerProfileManager().applyTag(player);
            player.sendMessage(ChatColor.GREEN + "Tag equipped.");
            openTagShop(player);
            return;
        }

        final int shards = Math.max(0, section.getInt("cost-shards", 0));
        final double money = Math.max(0.0, section.getDouble("cost-money", 0.0));
        if (!pay(player, shards, money)) {
            return;
        }

        progression.unlockTag(player.getUniqueId(), tagId);
        progression.setActiveTag(player.getUniqueId(), tagId);
        plugin.getPlayerProfileManager().applyTag(player);
        player.sendMessage(ChatColor.GREEN + "Purchased and equipped new tag.");
        openTagShop(player);
    }

    private void buyXpMultiplier(final Player player) {
        final PlayerProgressionManager progression = plugin.getProgressionManager();
        final PlayerData data = progression.getPlayerData(player.getUniqueId());
        final int next = data.getXpMultiplierLevel() + 1;
        final int shards = plugin.getConfig().getInt("shop.multipliers.xp-base-shards", 40)
                + (next * plugin.getConfig().getInt("shop.multipliers.xp-shards-per-level", 15));
        final double money = plugin.getConfig().getDouble("shop.multipliers.xp-base-money", 300.0)
                + (next * plugin.getConfig().getDouble("shop.multipliers.xp-money-per-level", 175.0));

        if (!pay(player, shards, money)) {
            return;
        }
        progression.incrementXpMultiplierLevel(player.getUniqueId());
        player.sendMessage(ChatColor.GREEN + "XP multiplier upgraded.");
        openMultiplierShop(player);
    }

    private void buyDamageMultiplier(final Player player) {
        final PlayerProgressionManager progression = plugin.getProgressionManager();
        final PlayerData data = progression.getPlayerData(player.getUniqueId());
        final int next = data.getDamageMultiplierLevel() + 1;
        final int shards = plugin.getConfig().getInt("shop.multipliers.damage-base-shards", 50)
                + (next * plugin.getConfig().getInt("shop.multipliers.damage-shards-per-level", 18));
        final double money = plugin.getConfig().getDouble("shop.multipliers.damage-base-money", 450.0)
                + (next * plugin.getConfig().getDouble("shop.multipliers.damage-money-per-level", 220.0));

        if (!pay(player, shards, money)) {
            return;
        }
        progression.incrementDamageMultiplierLevel(player.getUniqueId());
        player.sendMessage(ChatColor.GREEN + "Damage multiplier upgraded.");
        openMultiplierShop(player);
    }

    private void buyEnchantBook(final Player player, final String type) {
        if (type == null) {
            return;
        }

        final int shards;
        final double money;
        final ItemStack reward = new ItemStack(Material.ENCHANTED_BOOK, 1);
        final ItemMeta meta = reward.getItemMeta();
        if (meta == null) {
            return;
        }

        switch (type) {
            case "sharpness" -> {
                shards = 30;
                money = 250.0;
                if (!(meta instanceof org.bukkit.inventory.meta.EnchantmentStorageMeta storage)) {
                    return;
                }
                storage.addStoredEnchant(org.bukkit.enchantments.Enchantment.SHARPNESS, 5, true);
                reward.setItemMeta(storage);
            }
            case "protection" -> {
                shards = 30;
                money = 250.0;
                if (!(meta instanceof org.bukkit.inventory.meta.EnchantmentStorageMeta storage)) {
                    return;
                }
                storage.addStoredEnchant(org.bukkit.enchantments.Enchantment.PROTECTION, 4, true);
                reward.setItemMeta(storage);
            }
            case "unbreaking" -> {
                shards = 24;
                money = 180.0;
                if (!(meta instanceof org.bukkit.inventory.meta.EnchantmentStorageMeta storage)) {
                    return;
                }
                storage.addStoredEnchant(org.bukkit.enchantments.Enchantment.UNBREAKING, 3, true);
                reward.setItemMeta(storage);
            }
            default -> {
                return;
            }
        }

        if (!pay(player, shards, money)) {
            return;
        }
        player.getInventory().addItem(reward);
        player.sendMessage(ChatColor.GREEN + "Enchant purchased.");
    }

    private void buyUtilityItem(final Player player, final String type) {
        if (type == null) {
            return;
        }

        final int shards;
        final double money;
        final ItemStack reward;
        switch (type) {
            case "gapple" -> {
                shards = 10;
                money = 120.0;
                reward = new ItemStack(Material.GOLDEN_APPLE, 8);
            }
            case "xp_bottle" -> {
                shards = 8;
                money = 95.0;
                reward = new ItemStack(Material.EXPERIENCE_BOTTLE, 16);
            }
            case "totem" -> {
                shards = 45;
                money = 900.0;
                reward = new ItemStack(Material.TOTEM_OF_UNDYING, 1);
            }
            default -> {
                return;
            }
        }

        if (!pay(player, shards, money)) {
            return;
        }
        player.getInventory().addItem(reward);
        player.sendMessage(ChatColor.GREEN + "Purchase complete.");
    }

    private boolean pay(final Player player, final int shards, final double money) {
        final PlayerProgressionManager progression = plugin.getProgressionManager();
        final int currentShards = progression.getShards(player.getUniqueId());
        final double currentMoney = progression.getMoney(player.getUniqueId());

        if (currentShards < shards) {
            player.sendMessage(ChatColor.RED + "Not enough shards.");
            return false;
        }
        if (currentMoney < money) {
            player.sendMessage(ChatColor.RED + "Not enough money.");
            return false;
        }

        if (!progression.takeShards(player.getUniqueId(), shards)) {
            player.sendMessage(ChatColor.RED + "Shard transaction failed.");
            return false;
        }

        if (!progression.takeMoney(player.getUniqueId(), money)) {
            progression.addShards(player.getUniqueId(), shards);
            player.sendMessage(ChatColor.RED + "Money transaction failed.");
            return false;
        }

        return true;
    }

    private void openShopByValue(final Player player, final String value) {
        if (value == null) {
            openShopMain(player);
            return;
        }
        switch (value) {
            case "main" -> openShopMain(player);
            case "tags" -> openTagShop(player);
            case "multipliers" -> openMultiplierShop(player);
            case "enchants" -> openEnchantShop(player);
            case "utility" -> openUtilityShop(player);
            default -> openShopMain(player);
        }
    }

    private ItemStack item(
            final Material material,
            final String displayName,
            final List<String> loreLines,
            final String action,
            final String value) {
        final ItemStack item = new ItemStack(material);
        final ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(displayName));
            final List<String> lore = new ArrayList<>();
            for (String line : loreLines) {
                lore.add(color(line));
            }
            meta.setLore(lore);
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
            if (action != null) {
                meta.getPersistentDataContainer().set(menuActionKey(), PersistentDataType.STRING, action);
            }
            if (value != null) {
                meta.getPersistentDataContainer().set(menuValueKey(), PersistentDataType.STRING, value);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    private void fill(final Inventory inventory, final Material material, final String name) {
        final ItemStack filler = item(material, name, List.of(), null, null);
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, filler);
        }
    }

    private int clampRows(final int rows) {
        return Math.max(1, Math.min(6, rows));
    }

    private int clampSlot(final int slot, final int size) {
        return Math.max(0, Math.min(size - 1, slot));
    }

    private Material dungeonIcon(final int tier) {
        return switch (tier) {
            case 1 -> Material.STONE_SWORD;
            case 2 -> Material.IRON_SWORD;
            case 3 -> Material.DIAMOND_SWORD;
            case 4 -> Material.BLAZE_ROD;
            case 5 -> Material.DRAGON_HEAD;
            case 6, 7 -> Material.IRON_PICKAXE;
            case 8, 9 -> Material.CROSSBOW;
            case 10, 11, 12 -> Material.NETHERITE_AXE;
            case 13, 14, 15 -> Material.NETHERITE_SWORD;
            default -> Material.NETHER_STAR;
        };
    }

    private Material parseMaterial(final String raw, final Material fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Material.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }

    private org.bukkit.NamespacedKey menuActionKey() {
        return new org.bukkit.NamespacedKey(plugin, "menu_action");
    }

    private org.bukkit.NamespacedKey menuValueKey() {
        return new org.bukkit.NamespacedKey(plugin, "menu_value");
    }

    private String color(final String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    private String stripColors(final String input) {
        final String stripped = ChatColor.stripColor(input);
        return stripped == null ? "" : stripped;
    }

    private Inventory createMenu(final String id, final int size, final String rawTitle) {
        final MenuHolder holder = new MenuHolder(id);
        final Inventory inventory = Bukkit.createInventory(holder, size, color(rawTitle));
        holder.setInventory(inventory);
        return inventory;
    }

    public static final class MenuHolder implements InventoryHolder {
        private final String id;
        private Inventory inventory;

        public MenuHolder(final String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }

        public void setInventory(final Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}

package com.dungeonprogression.managers;

import com.dungeonprogression.DungeonProgression;
import com.dungeonprogression.model.PlayerData;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public final class PlayerProgressionManager {

    private static final double MAX_DEFENSE_PERCENT = 75.0;
    private static final double MAX_CRIT_PERCENT = 50.0;
    private static final String DEFAULT_RANK_ID = "recruit";
    private static final String DEFAULT_RANK_DISPLAY = "&7Recruit";

    private final DungeonProgression plugin;
    private final File dataFolder;
    private final Map<UUID, PlayerData> cachedData = new HashMap<>();

    public PlayerProgressionManager(final DungeonProgression plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "playerdata");
        if (!dataFolder.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dataFolder.mkdirs();
        }
    }

    public PlayerData getPlayerData(final UUID uuid) {
        return cachedData.computeIfAbsent(uuid, this::loadPlayerData);
    }

    public int getPlayerLevel(final UUID uuid) {
        return getPlayerData(uuid).getLevel();
    }

    public void addXp(final UUID uuid, final int amount) {
        final PlayerData data = getPlayerData(uuid);
        final int scaled = (int) Math.max(1, Math.round(amount * getXpMultiplier(uuid)));
        data.addXp(scaled);

        while (data.getXp() >= data.getXpToNextLevel()) {
            final int requiredXp = data.getXpToNextLevel();
            data.setXp(data.getXp() - requiredXp);
            levelUp(data);
        }

        final Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            applyPlayerStats(player);
        }
    }

    public double getXpMultiplier(final UUID uuid) {
        final int level = getPlayerData(uuid).getXpMultiplierLevel();
        final double perLevel = plugin.getConfig().getDouble("shop.multipliers.xp-step", 0.10);
        return 1.0 + (level * perLevel);
    }

    public double getDamageMultiplier(final UUID uuid) {
        final int level = getPlayerData(uuid).getDamageMultiplierLevel();
        final double perLevel = plugin.getConfig().getDouble("shop.multipliers.damage-step", 0.07);
        return 1.0 + (level * perLevel);
    }

    public int getShards(final UUID uuid) {
        return getPlayerData(uuid).getShards();
    }

    public void addShards(final UUID uuid, final int amount) {
        getPlayerData(uuid).addShards(amount);
    }

    public boolean takeShards(final UUID uuid, final int amount) {
        return getPlayerData(uuid).removeShards(amount);
    }

    public double getMoney(final UUID uuid) {
        final Player online = Bukkit.getPlayer(uuid);
        if (online != null && plugin.getHookManager().hasEconomy()) {
            return plugin.getHookManager().getBalance(online);
        }
        return getPlayerData(uuid).getLocalMoney();
    }

    public void addMoney(final UUID uuid, final double amount) {
        if (amount <= 0.0) {
            return;
        }

        final Player online = Bukkit.getPlayer(uuid);
        if (online != null && plugin.getHookManager().hasEconomy()) {
            plugin.getHookManager().deposit(online, amount);
        } else {
            getPlayerData(uuid).addLocalMoney(amount);
        }
    }

    public boolean takeMoney(final UUID uuid, final double amount) {
        if (amount <= 0.0) {
            return true;
        }

        final Player online = Bukkit.getPlayer(uuid);
        if (online != null && plugin.getHookManager().hasEconomy()) {
            return plugin.getHookManager().withdraw(online, amount);
        }
        return getPlayerData(uuid).removeLocalMoney(amount);
    }

    public void recordDungeonCompletion(final UUID uuid, final long completionTimeMs) {
        final PlayerData data = getPlayerData(uuid);
        data.incrementDungeonCompletions();
        data.addDungeonTime(completionTimeMs);
        data.incrementBattlePassCompletions();
        addBattlePassXp(uuid, plugin.getConfig().getInt("battlepass.xp.dungeon-complete", 60), "Dungeon Completion");
    }

    public void recordBattlePassKill(final UUID uuid) {
        final PlayerData data = getPlayerData(uuid);
        data.incrementBattlePassKills();
        addBattlePassXp(uuid, plugin.getConfig().getInt("battlepass.xp.kill", 6), "Combat");
    }

    public void recordBattlePassMining(final UUID uuid) {
        final PlayerData data = getPlayerData(uuid);
        data.incrementBattlePassMines();
        addBattlePassXp(uuid, plugin.getConfig().getInt("battlepass.xp.mine", 5), "Mining");
    }

    public void recordGeneratorCharge(final UUID uuid) {
        final PlayerData data = getPlayerData(uuid);
        data.incrementTotalGeneratorCharges();
        addXp(uuid, 25);
        addShards(uuid, plugin.getConfig().getInt("economy.shards.generator-charge-reward", 1));
        addBattlePassXp(uuid, plugin.getConfig().getInt("battlepass.xp.generator", 8), "Generator");
    }

    public void recordOreMined(final UUID uuid) {
        final PlayerData data = getPlayerData(uuid);
        data.incrementTotalOresMined();
        addXp(uuid, 15);
        addShards(uuid, plugin.getConfig().getInt("economy.shards.ore-reward", 1));
        addBattlePassXp(uuid, plugin.getConfig().getInt("battlepass.xp.mine", 5), "Mining");
    }

    public boolean toggleAutoDungeonMode(final UUID uuid) {
        final PlayerData data = getPlayerData(uuid);
        data.setAutoDungeonModeEnabled(!data.isAutoDungeonModeEnabled());
        return data.isAutoDungeonModeEnabled();
    }

    public boolean isAutoDungeonModeEnabled(final UUID uuid) {
        return getPlayerData(uuid).isAutoDungeonModeEnabled();
    }

    public void applyPlayerStats(final Player player) {
        final PlayerData data = getPlayerData(player.getUniqueId());
        data.setPlayerName(player.getName());

        final AttributeInstance maxHealthAttribute = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealthAttribute != null) {
            final double clampedMaxHealth = Math.max(20.0, Math.min(80.0, data.getMaxHealth()));
            maxHealthAttribute.setBaseValue(clampedMaxHealth);
            if (player.getHealth() > clampedMaxHealth) {
                player.setHealth(clampedMaxHealth);
            }
        }
    }

    public String getRankDisplay(final UUID uuid) {
        return getCurrentRank(getPlayerData(uuid).getLevel()).display();
    }

    public RankInfo getCurrentRank(final int level) {
        final List<RankInfo> ranks = loadRanks();
        RankInfo selected = ranks.get(0);
        for (RankInfo rank : ranks) {
            if (level >= rank.requiredLevel()) {
                selected = rank;
            }
        }
        return selected;
    }

    public RankInfo getNextRank(final int level) {
        return loadRanks().stream()
                .filter(rank -> rank.requiredLevel() > level)
                .min(Comparator.comparingInt(RankInfo::requiredLevel))
                .orElse(null);
    }

    public String getTagDisplay(final String tagId) {
        final String path = "shop.tags." + tagId + ".display";
        final String raw = plugin.getConfig().getString(path, "&7NoTag");
        return color(raw);
    }

    public String getActiveTagDisplay(final UUID uuid) {
        final PlayerData data = getPlayerData(uuid);
        final String tagId = data.getActiveTagId();
        if ("none".equalsIgnoreCase(tagId)) {
            return "";
        }
        return getTagDisplay(tagId);
    }

    public boolean setActiveTag(final UUID uuid, final String tagId) {
        final PlayerData data = getPlayerData(uuid);
        if (!"none".equalsIgnoreCase(tagId) && !data.hasTag(tagId)) {
            return false;
        }
        data.setActiveTagId(tagId);
        return true;
    }

    public boolean unlockTag(final UUID uuid, final String tagId) {
        return getPlayerData(uuid).unlockTag(tagId);
    }

    public void incrementXpMultiplierLevel(final UUID uuid) {
        getPlayerData(uuid).incrementXpMultiplierLevel();
    }

    public void incrementDamageMultiplierLevel(final UUID uuid) {
        getPlayerData(uuid).incrementDamageMultiplierLevel();
    }

    public void saveAllPlayerData() {
        for (Map.Entry<UUID, PlayerData> entry : cachedData.entrySet()) {
            savePlayerData(entry.getKey(), entry.getValue());
        }
    }

    private void addBattlePassXp(final UUID uuid, final int amount, final String source) {
        if (amount <= 0) {
            return;
        }

        final PlayerData data = getPlayerData(uuid);
        final int tierXp = Math.max(20, plugin.getConfig().getInt("battlepass.tier-xp", 220));
        final int maxTier = Math.max(1, plugin.getConfig().getInt("battlepass.max-tier", 100));

        data.addBattlePassXp(amount);

        final Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            player.sendMessage(ChatColor.AQUA + "[BattlePass] +" + amount + " XP from " + source + ".");
        }

        while (data.getBattlePassTier() < maxTier && data.getBattlePassXp() >= tierXp) {
            data.setBattlePassXp(data.getBattlePassXp() - tierXp);
            data.setBattlePassTier(data.getBattlePassTier() + 1);

            final int shardsReward = plugin.getConfig().getInt("battlepass.rewards.shards-per-tier", 10);
            final double moneyReward = plugin.getConfig().getDouble("battlepass.rewards.money-per-tier", 150.0);
            final int xpReward = plugin.getConfig().getInt("battlepass.rewards.player-xp-per-tier", 250);

            addShards(uuid, shardsReward);
            addMoney(uuid, moneyReward);
            addXp(uuid, xpReward);

            if (player != null) {
                player.sendMessage(ChatColor.GOLD + "[BattlePass] Tier " + data.getBattlePassTier()
                        + " reached. Rewards: " + shardsReward + " shards + $" + String.format("%.2f", moneyReward));
                player.playSound(player.getLocation(), org.bukkit.Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.1f);
            }
        }
    }

    private void levelUp(final PlayerData data) {
        final int newLevel = data.getLevel() + 1;
        data.setLevel(newLevel);
        data.setXpToNextLevel(1_000 + ((newLevel - 1) * 175));

        data.addMaxHealth(1.0);
        data.addBonusDamage(2.5);
        data.setDefense(Math.min(MAX_DEFENSE_PERCENT, data.getDefense() + 1.5));
        data.setCritChance(Math.min(MAX_CRIT_PERCENT, data.getCritChance() + 0.35));

        final Player player = Bukkit.getPlayer(data.getUuid());
        if (player != null) {
            final RankInfo rank = getCurrentRank(newLevel);
            final RankInfo nextRank = getNextRank(newLevel);

            player.sendMessage(
                    ChatColor.AQUA + "[Level Up] "
                            + ChatColor.GREEN + "You reached level "
                            + ChatColor.YELLOW + newLevel
                            + ChatColor.GREEN + ".");
            player.sendMessage(ChatColor.GRAY + "+1 Max Health, +2.5% Damage, +1.5% Defense, +0.35% Crit");
            player.sendMessage(ChatColor.YELLOW + "Rank: " + rank.display());
            if (nextRank != null) {
                player.sendMessage(ChatColor.GRAY + "Next rank " + nextRank.display()
                        + ChatColor.GRAY + " at level " + nextRank.requiredLevel() + ".");
            }
            player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        }
    }

    private void savePlayerData(final UUID uuid, final PlayerData data) {
        final File playerFile = new File(dataFolder, uuid + ".yml");
        final YamlConfiguration config = new YamlConfiguration();
        config.set("name", data.getPlayerName());
        config.set("level", data.getLevel());
        config.set("xp", data.getXp());
        config.set("xpToNextLevel", data.getXpToNextLevel());
        config.set("bonusDamage", data.getBonusDamage());
        config.set("defense", data.getDefense());
        config.set("critChance", data.getCritChance());
        config.set("maxHealth", data.getMaxHealth());

        config.set("dungeonCompletions", data.getDungeonCompletions());
        config.set("totalDungeonTimeMs", data.getTotalDungeonTimeMs());
        config.set("totalOresMined", data.getTotalOresMined());
        config.set("totalGeneratorCharges", data.getTotalGeneratorCharges());
        config.set("autoDungeonModeEnabled", data.isAutoDungeonModeEnabled());

        config.set("shards", data.getShards());
        config.set("localMoney", data.getLocalMoney());
        config.set("xpMultiplierLevel", data.getXpMultiplierLevel());
        config.set("damageMultiplierLevel", data.getDamageMultiplierLevel());

        config.set("battlepass.tier", data.getBattlePassTier());
        config.set("battlepass.xp", data.getBattlePassXp());
        config.set("battlepass.kills", data.getBattlePassKills());
        config.set("battlepass.mines", data.getBattlePassMines());
        config.set("battlepass.completions", data.getBattlePassCompletions());

        config.set("tags.active", data.getActiveTagId());
        config.set("tags.unlocked", new ArrayList<>(data.getUnlockedTags()));

        config.set("lastSaved", System.currentTimeMillis());

        try {
            config.save(playerFile);
        } catch (IOException exception) {
            plugin.getLogger().severe("Failed to save player data for " + uuid + ": " + exception.getMessage());
        }
    }

    private PlayerData loadPlayerData(final UUID uuid) {
        final PlayerData data = new PlayerData(uuid);
        final File playerFile = new File(dataFolder, uuid + ".yml");
        if (!playerFile.exists()) {
            final Player online = Bukkit.getPlayer(uuid);
            if (online != null) {
                data.setPlayerName(online.getName());
            }
            return data;
        }

        final YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);
        data.setPlayerName(config.getString("name", data.getPlayerName()));
        data.setLevel(Math.max(1, config.getInt("level", 1)));
        data.setXp(Math.max(0, config.getInt("xp", 0)));
        data.setXpToNextLevel(Math.max(250, config.getInt("xpToNextLevel", 1_000)));
        data.setBonusDamage(Math.max(0.0, config.getDouble("bonusDamage", 0.0)));
        data.setDefense(Math.max(0.0, Math.min(MAX_DEFENSE_PERCENT, config.getDouble("defense", 0.0))));
        data.setCritChance(Math.max(0.0, Math.min(MAX_CRIT_PERCENT, config.getDouble("critChance", 5.0))));
        data.setMaxHealth(Math.max(20.0, Math.min(80.0, config.getDouble("maxHealth", 20.0))));

        data.setDungeonCompletions(Math.max(0, config.getInt("dungeonCompletions", 0)));
        data.setTotalDungeonTimeMs(Math.max(0L, config.getLong("totalDungeonTimeMs", 0L)));
        data.setTotalOresMined(Math.max(0, config.getInt("totalOresMined", 0)));
        data.setTotalGeneratorCharges(Math.max(0, config.getInt("totalGeneratorCharges", 0)));
        data.setAutoDungeonModeEnabled(config.getBoolean("autoDungeonModeEnabled", false));

        data.setShards(Math.max(0, config.getInt("shards", 0)));
        data.setLocalMoney(Math.max(0.0, config.getDouble("localMoney", 0.0)));
        data.setXpMultiplierLevel(Math.max(0, config.getInt("xpMultiplierLevel", 0)));
        data.setDamageMultiplierLevel(Math.max(0, config.getInt("damageMultiplierLevel", 0)));

        data.setBattlePassTier(Math.max(1, config.getInt("battlepass.tier", 1)));
        data.setBattlePassXp(Math.max(0, config.getInt("battlepass.xp", 0)));
        data.setBattlePassKills(Math.max(0, config.getInt("battlepass.kills", 0)));
        data.setBattlePassMines(Math.max(0, config.getInt("battlepass.mines", 0)));
        data.setBattlePassCompletions(Math.max(0, config.getInt("battlepass.completions", 0)));

        data.setActiveTagId(config.getString("tags.active", "none"));
        final List<String> rawTags = config.getStringList("tags.unlocked");
        final Set<String> unlocked = new HashSet<>(rawTags);
        unlocked.add("none");
        data.setUnlockedTags(unlocked);
        return data;
    }

    private List<RankInfo> loadRanks() {
        final ConfigurationSection section = plugin.getConfig().getConfigurationSection("ranks");
        final List<RankInfo> ranks = new ArrayList<>();

        if (section != null) {
            for (String id : section.getKeys(false)) {
                final String display = color(section.getString(id + ".display", "&7" + id));
                final int required = Math.max(1, section.getInt(id + ".level", 1));
                ranks.add(new RankInfo(id, display, required));
            }
        }

        if (ranks.isEmpty()) {
            ranks.add(new RankInfo(DEFAULT_RANK_ID, color(DEFAULT_RANK_DISPLAY), 1));
        }

        ranks.sort(Comparator.comparingInt(RankInfo::requiredLevel));
        return ranks;
    }

    private String color(final String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    public record RankInfo(String id, String display, int requiredLevel) {
    }
}

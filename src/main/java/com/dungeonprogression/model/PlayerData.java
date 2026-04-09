package com.dungeonprogression.model;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class PlayerData {

    private final UUID uuid;
    private String playerName = "Unknown";

    private int level = 1;
    private int xp = 0;
    private int xpToNextLevel = 1_000;

    // Percent-based combat stats.
    private double bonusDamage = 0.0;
    private double defense = 0.0;
    private double critChance = 5.0;
    private double maxHealth = 20.0;

    // Progression totals.
    private int dungeonCompletions = 0;
    private long totalDungeonTimeMs = 0L;
    private int totalOresMined = 0;
    private int totalGeneratorCharges = 0;
    private boolean autoDungeonModeEnabled = false;

    // Currency and perks.
    private int shards = 0;
    private double localMoney = 0.0;
    private int xpMultiplierLevel = 0;
    private int damageMultiplierLevel = 0;

    // Battle pass.
    private int battlePassTier = 1;
    private int battlePassXp = 0;
    private int battlePassKills = 0;
    private int battlePassMines = 0;
    private int battlePassCompletions = 0;

    // Tags.
    private String activeTagId = "none";
    private final Set<String> unlockedTags = new HashSet<>();

    public PlayerData(final UUID uuid) {
        this.uuid = uuid;
        unlockedTags.add("none");
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(final String playerName) {
        this.playerName = playerName;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(final int level) {
        this.level = level;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(final int xp) {
        this.xp = xp;
    }

    public void addXp(final int amount) {
        this.xp += amount;
    }

    public int getXpToNextLevel() {
        return xpToNextLevel;
    }

    public void setXpToNextLevel(final int xpToNextLevel) {
        this.xpToNextLevel = xpToNextLevel;
    }

    public double getBonusDamage() {
        return bonusDamage;
    }

    public void setBonusDamage(final double bonusDamage) {
        this.bonusDamage = bonusDamage;
    }

    public void addBonusDamage(final double amount) {
        this.bonusDamage += amount;
    }

    public double getDefense() {
        return defense;
    }

    public void setDefense(final double defense) {
        this.defense = defense;
    }

    public void addDefense(final double amount) {
        this.defense += amount;
    }

    public double getCritChance() {
        return critChance;
    }

    public void setCritChance(final double critChance) {
        this.critChance = critChance;
    }

    public void addCritChance(final double amount) {
        this.critChance += amount;
    }

    public double getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(final double maxHealth) {
        this.maxHealth = maxHealth;
    }

    public void addMaxHealth(final double amount) {
        this.maxHealth += amount;
    }

    public int getDungeonCompletions() {
        return dungeonCompletions;
    }

    public void setDungeonCompletions(final int dungeonCompletions) {
        this.dungeonCompletions = dungeonCompletions;
    }

    public void incrementDungeonCompletions() {
        this.dungeonCompletions++;
    }

    public long getTotalDungeonTimeMs() {
        return totalDungeonTimeMs;
    }

    public void setTotalDungeonTimeMs(final long totalDungeonTimeMs) {
        this.totalDungeonTimeMs = totalDungeonTimeMs;
    }

    public void addDungeonTime(final long additionalTimeMs) {
        this.totalDungeonTimeMs += additionalTimeMs;
    }

    public int getTotalOresMined() {
        return totalOresMined;
    }

    public void setTotalOresMined(final int totalOresMined) {
        this.totalOresMined = totalOresMined;
    }

    public void incrementTotalOresMined() {
        this.totalOresMined++;
    }

    public int getTotalGeneratorCharges() {
        return totalGeneratorCharges;
    }

    public void setTotalGeneratorCharges(final int totalGeneratorCharges) {
        this.totalGeneratorCharges = totalGeneratorCharges;
    }

    public void incrementTotalGeneratorCharges() {
        this.totalGeneratorCharges++;
    }

    public boolean isAutoDungeonModeEnabled() {
        return autoDungeonModeEnabled;
    }

    public void setAutoDungeonModeEnabled(final boolean autoDungeonModeEnabled) {
        this.autoDungeonModeEnabled = autoDungeonModeEnabled;
    }

    public int getShards() {
        return shards;
    }

    public void setShards(final int shards) {
        this.shards = Math.max(0, shards);
    }

    public void addShards(final int amount) {
        this.shards = Math.max(0, this.shards + amount);
    }

    public boolean removeShards(final int amount) {
        if (amount <= 0) {
            return true;
        }
        if (this.shards < amount) {
            return false;
        }
        this.shards -= amount;
        return true;
    }

    public double getLocalMoney() {
        return localMoney;
    }

    public void setLocalMoney(final double localMoney) {
        this.localMoney = Math.max(0.0, localMoney);
    }

    public void addLocalMoney(final double amount) {
        this.localMoney = Math.max(0.0, this.localMoney + amount);
    }

    public boolean removeLocalMoney(final double amount) {
        if (amount <= 0.0) {
            return true;
        }
        if (this.localMoney < amount) {
            return false;
        }
        this.localMoney -= amount;
        return true;
    }

    public int getXpMultiplierLevel() {
        return xpMultiplierLevel;
    }

    public void setXpMultiplierLevel(final int xpMultiplierLevel) {
        this.xpMultiplierLevel = Math.max(0, xpMultiplierLevel);
    }

    public void incrementXpMultiplierLevel() {
        this.xpMultiplierLevel++;
    }

    public int getDamageMultiplierLevel() {
        return damageMultiplierLevel;
    }

    public void setDamageMultiplierLevel(final int damageMultiplierLevel) {
        this.damageMultiplierLevel = Math.max(0, damageMultiplierLevel);
    }

    public void incrementDamageMultiplierLevel() {
        this.damageMultiplierLevel++;
    }

    public int getBattlePassTier() {
        return battlePassTier;
    }

    public void setBattlePassTier(final int battlePassTier) {
        this.battlePassTier = Math.max(1, battlePassTier);
    }

    public int getBattlePassXp() {
        return battlePassXp;
    }

    public void setBattlePassXp(final int battlePassXp) {
        this.battlePassXp = Math.max(0, battlePassXp);
    }

    public void addBattlePassXp(final int amount) {
        this.battlePassXp += Math.max(0, amount);
    }

    public int getBattlePassKills() {
        return battlePassKills;
    }

    public void setBattlePassKills(final int battlePassKills) {
        this.battlePassKills = Math.max(0, battlePassKills);
    }

    public void incrementBattlePassKills() {
        this.battlePassKills++;
    }

    public int getBattlePassMines() {
        return battlePassMines;
    }

    public void setBattlePassMines(final int battlePassMines) {
        this.battlePassMines = Math.max(0, battlePassMines);
    }

    public void incrementBattlePassMines() {
        this.battlePassMines++;
    }

    public int getBattlePassCompletions() {
        return battlePassCompletions;
    }

    public void setBattlePassCompletions(final int battlePassCompletions) {
        this.battlePassCompletions = Math.max(0, battlePassCompletions);
    }

    public void incrementBattlePassCompletions() {
        this.battlePassCompletions++;
    }

    public String getActiveTagId() {
        return activeTagId;
    }

    public void setActiveTagId(final String activeTagId) {
        this.activeTagId = activeTagId == null || activeTagId.isBlank() ? "none" : activeTagId;
    }

    public Set<String> getUnlockedTags() {
        return unlockedTags;
    }

    public void setUnlockedTags(final Set<String> tags) {
        unlockedTags.clear();
        unlockedTags.add("none");
        if (tags != null) {
            unlockedTags.addAll(tags);
        }
    }

    public boolean unlockTag(final String tagId) {
        if (tagId == null || tagId.isBlank()) {
            return false;
        }
        return unlockedTags.add(tagId);
    }

    public boolean hasTag(final String tagId) {
        return unlockedTags.contains(tagId);
    }
}

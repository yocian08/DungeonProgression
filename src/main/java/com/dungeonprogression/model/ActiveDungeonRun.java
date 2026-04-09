package com.dungeonprogression.model;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Material;

public final class ActiveDungeonRun {

    private final UUID playerId;
    private final DungeonDefinition dungeon;
    private final long startTimeMillis;
    private final Set<UUID> aliveEnemyIds = new HashSet<>();

    private final Map<String, Location> oreNodeLocations = new HashMap<>();
    private final Map<String, Material> oreNodeMaterials = new HashMap<>();
    private final Set<String> oreNodesOnCooldown = new HashSet<>();

    private final Map<String, Location> generatorNodeLocations = new HashMap<>();
    private final Map<String, Long> generatorCooldownUntil = new HashMap<>();

    private int enemiesDefeated;
    private int oresMined;
    private int generatorsCharged;

    public ActiveDungeonRun(final UUID playerId, final DungeonDefinition dungeon) {
        this.playerId = playerId;
        this.dungeon = dungeon;
        this.startTimeMillis = System.currentTimeMillis();
    }

    public void markEnemySpawned(final UUID enemyId) {
        aliveEnemyIds.add(enemyId);
    }

    public boolean markEnemyDefeated(final UUID enemyId) {
        final boolean removed = aliveEnemyIds.remove(enemyId);
        if (removed) {
            enemiesDefeated++;
        }
        return removed;
    }

    public boolean hasAliveEnemies() {
        return !aliveEnemyIds.isEmpty();
    }

    public int getRemainingEnemies() {
        return Math.max(0, dungeon.getEnemyCount() - enemiesDefeated);
    }

    public boolean objectivesComplete() {
        return enemiesDefeated >= dungeon.getEnemyCount()
                && oresMined >= dungeon.getMiningTarget()
                && generatorsCharged >= dungeon.getGeneratorTarget();
    }

    public void registerOreNode(final Location location, final Material material) {
        final String key = key(location);
        oreNodeLocations.put(key, location.clone());
        oreNodeMaterials.put(key, material);
    }

    public boolean isOreNode(final Location location) {
        return oreNodeLocations.containsKey(key(location));
    }

    public boolean isOreNodeOnCooldown(final Location location) {
        return oreNodesOnCooldown.contains(key(location));
    }

    public boolean mineOreNode(final Location location) {
        final String key = key(location);
        if (!oreNodeLocations.containsKey(key) || oreNodesOnCooldown.contains(key)) {
            return false;
        }
        oreNodesOnCooldown.add(key);
        oresMined++;
        return true;
    }

    public void resetOreNode(final Location location) {
        oreNodesOnCooldown.remove(key(location));
    }

    public Material getOreMaterial(final Location location) {
        return oreNodeMaterials.get(key(location));
    }

    public Collection<Location> getOreNodeLocations() {
        return oreNodeLocations.values();
    }

    public void registerGeneratorNode(final Location location) {
        final String key = key(location);
        generatorNodeLocations.put(key, location.clone());
        generatorCooldownUntil.put(key, 0L);
    }

    public boolean isGeneratorNode(final Location location) {
        return generatorNodeLocations.containsKey(key(location));
    }

    public boolean activateGeneratorNode(final Location location, final long cooldownMs) {
        final String key = key(location);
        if (!generatorNodeLocations.containsKey(key)) {
            return false;
        }

        final long now = System.currentTimeMillis();
        final long nextAllowed = generatorCooldownUntil.getOrDefault(key, 0L);
        if (now < nextAllowed) {
            return false;
        }

        generatorsCharged++;
        generatorCooldownUntil.put(key, now + cooldownMs);
        return true;
    }

    public Collection<Location> getGeneratorNodeLocations() {
        return generatorNodeLocations.values();
    }

    public int getOresMined() {
        return oresMined;
    }

    public int getGeneratorsCharged() {
        return generatorsCharged;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public DungeonDefinition getDungeon() {
        return dungeon;
    }

    public long getStartTimeMillis() {
        return startTimeMillis;
    }

    public int getEnemiesDefeated() {
        return enemiesDefeated;
    }

    public Set<UUID> getAliveEnemyIds() {
        return aliveEnemyIds;
    }

    private String key(final Location location) {
        final String worldName = location.getWorld() == null ? "world" : location.getWorld().getName();
        return worldName + ":" + location.getBlockX() + ":" + location.getBlockY() + ":" + location.getBlockZ();
    }
}

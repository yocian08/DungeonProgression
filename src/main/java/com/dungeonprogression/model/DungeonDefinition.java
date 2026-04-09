package com.dungeonprogression.model;

import java.util.List;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;

public final class DungeonDefinition {

    private final String id;
    private final String name;
    private final String description;
    private final int tier;
    private final int minimumLevel;
    private final int enemyCount;
    private final int miningTarget;
    private final int generatorTarget;
    private final Material oreMaterial;
    private final Location spawnLocation;
    private final List<EntityType> enemyTypes;

    public DungeonDefinition(
            final String id,
            final String name,
            final String description,
            final int tier,
            final int minimumLevel,
            final int enemyCount,
            final int miningTarget,
            final int generatorTarget,
            final Material oreMaterial,
            final Location spawnLocation,
            final List<EntityType> enemyTypes) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.tier = tier;
        this.minimumLevel = minimumLevel;
        this.enemyCount = enemyCount;
        this.miningTarget = miningTarget;
        this.generatorTarget = generatorTarget;
        this.oreMaterial = oreMaterial;
        this.spawnLocation = spawnLocation;
        this.enemyTypes = enemyTypes;
    }

    public EntityType randomEnemyType(final Random random) {
        return enemyTypes.get(random.nextInt(enemyTypes.size()));
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getTier() {
        return tier;
    }

    public int getMinimumLevel() {
        return minimumLevel;
    }

    public int getEnemyCount() {
        return enemyCount;
    }

    public int getMiningTarget() {
        return miningTarget;
    }

    public int getGeneratorTarget() {
        return generatorTarget;
    }

    public Material getOreMaterial() {
        return oreMaterial;
    }

    public boolean hasMiningObjective() {
        return miningTarget > 0;
    }

    public boolean hasGeneratorObjective() {
        return generatorTarget > 0;
    }

    public Location getSpawnLocation() {
        return spawnLocation.clone();
    }

    public List<EntityType> getEnemyTypes() {
        return enemyTypes;
    }
}

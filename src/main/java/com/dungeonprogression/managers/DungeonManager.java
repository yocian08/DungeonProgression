package com.dungeonprogression.managers;

import com.dungeonprogression.DungeonProgression;
import com.dungeonprogression.model.ActiveDungeonRun;
import com.dungeonprogression.model.DungeonDefinition;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class DungeonManager {

    private static final int MIN_ORE_NODES = 6;
    private static final int MAX_ORE_NODES = 14;
    private static final int MIN_GENERATOR_NODES = 3;
    private static final int MAX_GENERATOR_NODES = 8;

    private final DungeonProgression plugin;
    private final Map<String, DungeonDefinition> dungeons = new HashMap<>();
    private final Map<UUID, ActiveDungeonRun> activeRuns = new HashMap<>();
    private final Map<UUID, Long> lastObjectiveMessageMillis = new HashMap<>();
    private final Random random = new Random();

    private final NamespacedKey ownerKey;
    private final NamespacedKey dungeonIdKey;

    public DungeonManager(final DungeonProgression plugin) {
        this.plugin = plugin;
        this.ownerKey = new NamespacedKey(plugin, "dungeon_owner");
        this.dungeonIdKey = new NamespacedKey(plugin, "dungeon_id");
    }

    public void initializeDungeons() {
        dungeons.clear();
        final World world = defaultWorld();

        registerDungeon(
                "skeleton_crypt",
                "Skeleton Crypt",
                "Ancient bones and cursed ore veins.",
                1,
                1,
                15,
                8,
                2,
                Material.COAL_ORE,
                new Location(world, 100, 64, 100),
                List.of(EntityType.SKELETON, EntityType.STRAY, EntityType.ZOMBIE));

        registerDungeon(
                "spider_nest",
                "Spider Nest",
                "Toxic tunnels with webbed generators.",
                2,
                8,
                20,
                10,
                2,
                Material.IRON_ORE,
                new Location(world, 220, 64, 180),
                List.of(EntityType.SPIDER, EntityType.CAVE_SPIDER, EntityType.SILVERFISH));

        registerDungeon(
                "zombie_apocalypse",
                "Zombie Apocalypse",
                "Survive swarms and mine infected ore caches.",
                3,
                14,
                26,
                12,
                3,
                Material.COPPER_ORE,
                new Location(world, 340, 66, 260),
                List.of(EntityType.ZOMBIE, EntityType.HUSK, EntityType.DROWNED));

        registerDungeon(
                "blaze_inferno",
                "Blaze Inferno",
                "A furnace-zone where generators overheat constantly.",
                4,
                20,
                30,
                14,
                4,
                Material.GOLD_ORE,
                new Location(world, 460, 70, 340),
                List.of(EntityType.BLAZE, EntityType.MAGMA_CUBE, EntityType.WITHER_SKELETON));

        registerDungeon(
                "dragons_keep",
                "Dragon's Keep",
                "End-forged halls packed with elite defenders.",
                5,
                26,
                36,
                16,
                4,
                Material.DIAMOND_ORE,
                new Location(world, 580, 74, 420),
                List.of(EntityType.ENDERMAN, EntityType.SHULKER, EntityType.PHANTOM));

        registerDungeon(
                "frozen_catacombs",
                "Frozen Catacombs",
                "Icebound crypts and unstable cryo-generators.",
                6,
                32,
                38,
                17,
                5,
                Material.REDSTONE_ORE,
                new Location(world, 700, 68, 500),
                List.of(EntityType.STRAY, EntityType.SKELETON, EntityType.POLAR_BEAR));

        registerDungeon(
                "crystal_mines",
                "Crystal Mines",
                "Prison-style mining rush with hostile wardens.",
                7,
                38,
                40,
                20,
                5,
                Material.AMETHYST_BLOCK,
                new Location(world, 820, 72, 580),
                List.of(EntityType.VEX, EntityType.WITCH, EntityType.SKELETON));

        registerDungeon(
                "storm_foundry",
                "Storm Foundry",
                "Charge lightning reactors while fighting raiders.",
                8,
                44,
                42,
                20,
                6,
                Material.IRON_ORE,
                new Location(world, 940, 75, 660),
                List.of(EntityType.PILLAGER, EntityType.VINDICATOR, EntityType.WITCH));

        registerDungeon(
                "wither_labyrinth",
                "Wither Labyrinth",
                "Maze combat with shadow ore extraction.",
                9,
                50,
                45,
                22,
                6,
                Material.REDSTONE_ORE,
                new Location(world, 1060, 78, 740),
                List.of(EntityType.WITHER_SKELETON, EntityType.SKELETON, EntityType.PHANTOM));

        registerDungeon(
                "void_reactor",
                "Void Reactor",
                "Maintain the core while void mobs swarm.",
                10,
                56,
                48,
                24,
                6,
                Material.DIAMOND_ORE,
                new Location(world, 1180, 82, 820),
                List.of(EntityType.ENDERMAN, EntityType.SHULKER, EntityType.ENDERMITE));

        registerDungeon(
                "ancient_quarry",
                "Ancient Quarry",
                "Heavy prison mining loop with bruiser elites.",
                11,
                62,
                50,
                26,
                7,
                Material.GOLD_ORE,
                new Location(world, 1300, 68, 900),
                List.of(EntityType.ZOMBIE, EntityType.PILLAGER, EntityType.RAVAGER));

        registerDungeon(
                "mycelium_depths",
                "Mycelium Depths",
                "Fungal caverns with toxic generator pulses.",
                12,
                68,
                52,
                28,
                7,
                Material.COPPER_ORE,
                new Location(world, 1420, 64, 980),
                List.of(EntityType.SPIDER, EntityType.CAVE_SPIDER, EntityType.WITCH, EntityType.SLIME));

        registerDungeon(
                "thunder_bastion",
                "Thunder Bastion",
                "Defend beacon towers and mine arc shards.",
                13,
                74,
                55,
                30,
                8,
                Material.EMERALD_ORE,
                new Location(world, 1540, 70, 1060),
                List.of(EntityType.VINDICATOR, EntityType.PILLAGER, EntityType.CREEPER));

        registerDungeon(
                "obsidian_sanctum",
                "Obsidian Sanctum",
                "A dark fortress with brutal mining quotas.",
                14,
                80,
                58,
                32,
                8,
                Material.DIAMOND_ORE,
                new Location(world, 1660, 74, 1140),
                List.of(EntityType.ENDERMAN, EntityType.SHULKER, EntityType.BLAZE));

        registerDungeon(
                "sunken_forge",
                "Sunken Forge",
                "Underwater forge lines and drowned assault squads.",
                15,
                86,
                60,
                34,
                9,
                Material.IRON_ORE,
                new Location(world, 1780, 68, 1220),
                List.of(EntityType.DROWNED, EntityType.GUARDIAN, EntityType.ELDER_GUARDIAN));

        registerDungeon(
                "arcane_prison",
                "Arcane Prison",
                "Break the prison loops and fuel mana generators.",
                16,
                92,
                64,
                36,
                9,
                Material.REDSTONE_ORE,
                new Location(world, 1900, 72, 1300),
                List.of(EntityType.VINDICATOR, EntityType.EVOKER, EntityType.WITCH));

        registerDungeon(
                "shattered_nexus",
                "Shattered Nexus",
                "Endless rift mobs with high-intensity objectives.",
                17,
                98,
                68,
                38,
                10,
                Material.EMERALD_ORE,
                new Location(world, 2020, 76, 1380),
                List.of(EntityType.PIGLIN, EntityType.PIGLIN_BRUTE, EntityType.MAGMA_CUBE));

        registerDungeon(
                "infernal_pit",
                "Infernal Pit",
                "Nether chaos and high-value ore extraction.",
                18,
                104,
                72,
                40,
                10,
                Material.NETHER_GOLD_ORE,
                new Location(world, 2140, 82, 1460),
                List.of(EntityType.GHAST, EntityType.BLAZE, EntityType.WITHER_SKELETON));

        registerDungeon(
                "celestial_vault",
                "Celestial Vault",
                "Sky-rift gauntlet with ancient debris cores.",
                19,
                110,
                76,
                42,
                11,
                Material.ANCIENT_DEBRIS,
                new Location(world, 2260, 88, 1540),
                List.of(EntityType.PHANTOM, EntityType.SHULKER, EntityType.ENDERMAN));

        registerDungeon(
                "abyssal_crown",
                "Abyssal Crown",
                "The final grind loop. Maximum rewards, maximum pressure.",
                20,
                116,
                82,
                45,
                12,
                Material.DIAMOND_ORE,
                new Location(world, 2380, 94, 1620),
                List.of(EntityType.WITHER_SKELETON, EntityType.PIGLIN_BRUTE, EntityType.ENDERMAN, EntityType.BLAZE));
    }

    public void startDungeon(final Player player, final String dungeonId) {
        final DungeonDefinition dungeon = dungeons.get(dungeonId);
        if (dungeon == null) {
            player.sendMessage(ChatColor.RED + "Unknown dungeon: " + dungeonId);
            return;
        }

        final int playerLevel = plugin.getProgressionManager().getPlayerLevel(player.getUniqueId());
        if (playerLevel < dungeon.getMinimumLevel()) {
            player.sendMessage(
                    ChatColor.RED + "You need level " + dungeon.getMinimumLevel()
                            + " to enter " + dungeon.getName() + ".");
            return;
        }

        if (isInActiveDungeon(player.getUniqueId())) {
            endDungeon(player.getUniqueId(), false);
        }

        final ActiveDungeonRun run = new ActiveDungeonRun(player.getUniqueId(), dungeon);
        activeRuns.put(player.getUniqueId(), run);

        if (isSoloVisualMode()) {
            applySoloView(player);
        }

        final Location teleportTarget = dungeon.getSpawnLocation().clone().add(0.5, 1.0, 0.5);
        player.teleport(teleportTarget);
        player.setGameMode(GameMode.SURVIVAL);
        player.setFoodLevel(20);

        plugin.getProgressionManager().applyPlayerStats(player);
        final AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        player.setHealth(maxHealth == null ? 20.0 : maxHealth.getBaseValue());
        equipStarterKit(player);

        prepareVirtualObjectives(player, run);

        player.sendMessage(ChatColor.AQUA + "========== DUNGEON START ==========");
        player.sendMessage(ChatColor.YELLOW + "Dungeon: " + ChatColor.GOLD + dungeon.getName());
        player.sendMessage(ChatColor.YELLOW + "Tier: " + ChatColor.GOLD + dungeon.getTier());
        sendObjectiveSummary(player, dungeon);
        player.sendMessage(ChatColor.AQUA + "===================================");

        if (dungeon.getEnemyCount() > 0) {
            spawnNextWave(player, run);
        }
        sendObjectiveActionBar(player, run);
    }

    public void handleEnemyDefeat(final UUID playerId, final LivingEntity enemy) {
        final ActiveDungeonRun run = activeRuns.get(playerId);
        if (run == null) {
            return;
        }

        if (!run.markEnemyDefeated(enemy.getUniqueId())) {
            return;
        }

        final Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            return;
        }

        final DungeonDefinition dungeon = run.getDungeon();
        final int xpReward = 25 + (dungeon.getTier() * 18);
        plugin.getProgressionManager().addXp(playerId, xpReward);
        plugin.getProgressionManager().recordBattlePassKill(playerId);

        if (random.nextInt(100) < 35) {
            final ItemStack loot = plugin.getLootSystem().generateLoot(dungeon.getTier(), player);
            player.getWorld().dropItemNaturally(enemy.getLocation(), loot);
        }

        sendObjectiveActionBar(player, run);

        if (run.objectivesComplete()) {
            completeDungeon(player, run);
            return;
        }

        if (run.getEnemiesDefeated() < dungeon.getEnemyCount() && !run.hasAliveEnemies()) {
            spawnNextWave(player, run);
            return;
        }

        if (run.getEnemiesDefeated() >= dungeon.getEnemyCount()) {
            player.sendMessage(ChatColor.YELLOW + "Combat done. Finish mining and generator objectives.");
        }
    }

    public boolean mineVirtualOre(final Player player, final Location location) {
        final ActiveDungeonRun run = activeRuns.get(player.getUniqueId());
        if (run == null) {
            return false;
        }

        final Location blockLocation = normalizeToBlock(location);
        if (!run.isOreNode(blockLocation)) {
            return false;
        }

        if (run.isOreNodeOnCooldown(blockLocation)) {
            player.sendMessage(ChatColor.GRAY + "Ore vein is regenerating...");
            return true;
        }

        if (!run.mineOreNode(blockLocation)) {
            return true;
        }

        plugin.getProgressionManager().recordOreMined(player.getUniqueId());
        player.playSound(player.getLocation(), Sound.BLOCK_STONE_BREAK, 1.0f, 1.0f);
        final Material oreMaterial = run.getOreMaterial(blockLocation);
        if (oreMaterial != null) {
            player.getWorld().spawnParticle(
                    Particle.BLOCK,
                    blockLocation.clone().add(0.5, 0.5, 0.5),
                    12,
                    oreMaterial.createBlockData());
        }
        final Material rewardMaterial = oreMaterial == null ? Material.COBBLESTONE : virtualOreReward(oreMaterial);
        player.getInventory().addItem(new ItemStack(rewardMaterial, 1 + random.nextInt(2)));

        player.sendBlockChange(blockLocation, Material.AIR.createBlockData());
        final long respawnTicks = Math.max(20L, getVirtualOreRespawnSeconds() * 20L);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }

            final ActiveDungeonRun currentRun = activeRuns.get(player.getUniqueId());
            if (currentRun == null || currentRun != run || !currentRun.isOreNode(blockLocation)) {
                return;
            }

            currentRun.resetOreNode(blockLocation);
            final Material currentOre = currentRun.getOreMaterial(blockLocation);
            if (currentOre != null) {
                player.sendBlockChange(blockLocation, currentOre.createBlockData());
            }
        }, respawnTicks);

        sendObjectiveActionBar(player, run);
        if (run.objectivesComplete()) {
            completeDungeon(player, run);
        }
        return true;
    }

    public boolean activateGenerator(final Player player, final Location location) {
        final ActiveDungeonRun run = activeRuns.get(player.getUniqueId());
        if (run == null) {
            return false;
        }

        final Location blockLocation = normalizeToBlock(location);
        if (!run.isGeneratorNode(blockLocation)) {
            return false;
        }

        if (!run.activateGeneratorNode(blockLocation, getGeneratorCooldownMs())) {
            player.sendMessage(ChatColor.GRAY + "Generator recharging...");
            return true;
        }

        plugin.getProgressionManager().recordGeneratorCharge(player.getUniqueId());
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.0f);
        player.spawnParticle(Particle.END_ROD, blockLocation.clone().add(0.5, 1.0, 0.5), 18, 0.2, 0.6, 0.2, 0.01);
        player.sendMessage(ChatColor.AQUA + "[Generator] Charge accepted.");

        sendObjectiveActionBar(player, run);
        if (run.objectivesComplete()) {
            completeDungeon(player, run);
        }
        return true;
    }

    public void endDungeon(final UUID playerId, final boolean failed) {
        final ActiveDungeonRun run = activeRuns.remove(playerId);
        if (run == null) {
            final Player playerWithoutRun = Bukkit.getPlayer(playerId);
            if (playerWithoutRun != null && isSoloVisualMode()) {
                clearSoloView(playerWithoutRun);
            }
            lastObjectiveMessageMillis.remove(playerId);
            return;
        }

        lastObjectiveMessageMillis.remove(playerId);

        removeRunEntities(run);

        final Player player = Bukkit.getPlayer(playerId);
        if (player != null) {
            clearVirtualObjectiveVisuals(player, run);
            if (isSoloVisualMode()) {
                clearSoloView(player);
            }

            if (failed) {
                player.sendMessage(ChatColor.RED + "Dungeon failed.");
            } else {
                player.sendMessage(ChatColor.YELLOW + "Dungeon ended.");
            }
            player.teleport(defaultWorld().getSpawnLocation().clone().add(0.5, 0.0, 0.5));
        }
    }

    public void shutdown() {
        for (UUID playerId : List.copyOf(activeRuns.keySet())) {
            endDungeon(playerId, false);
        }
    }

    public void syncIsolationForJoiningPlayer(final Player joiningPlayer) {
        if (!isSoloVisualMode()) {
            return;
        }

        for (Map.Entry<UUID, ActiveDungeonRun> entry : activeRuns.entrySet()) {
            final Player activeRunner = Bukkit.getPlayer(entry.getKey());
            if (activeRunner == null || activeRunner.getUniqueId().equals(joiningPlayer.getUniqueId())) {
                continue;
            }

            joiningPlayer.hidePlayer(plugin, activeRunner);
            activeRunner.hidePlayer(plugin, joiningPlayer);

            for (UUID entityId : entry.getValue().getAliveEnemyIds()) {
                final Entity entity = Bukkit.getEntity(entityId);
                if (entity != null && entity.isValid()) {
                    joiningPlayer.hideEntity(plugin, entity);
                }
            }
        }
    }

    public boolean toggleAutoDungeonMode(final Player player) {
        return plugin.getProgressionManager().toggleAutoDungeonMode(player.getUniqueId());
    }

    public boolean isInActiveDungeon(final UUID playerId) {
        return activeRuns.containsKey(playerId);
    }

    public ActiveDungeonRun getActiveRun(final UUID playerId) {
        return activeRuns.get(playerId);
    }

    public String getActiveObjectiveProgress(final UUID playerId) {
        final ActiveDungeonRun run = activeRuns.get(playerId);
        if (run == null) {
            return ChatColor.GRAY + "No active dungeon. Start with /dungeon start <id>.";
        }

        final DungeonDefinition dungeon = run.getDungeon();
        return ChatColor.AQUA + "Dungeon: " + ChatColor.GOLD + dungeon.getName() + "\n"
                + ChatColor.RED + "Combat: " + ChatColor.YELLOW + run.getEnemiesDefeated() + "/" + dungeon.getEnemyCount() + "\n"
                + ChatColor.GOLD + "Mining: " + ChatColor.YELLOW + run.getOresMined() + "/" + dungeon.getMiningTarget() + "\n"
                + ChatColor.AQUA + "Generators: " + ChatColor.YELLOW + run.getGeneratorsCharged() + "/" + dungeon.getGeneratorTarget();
    }

    public DungeonDefinition getBestUnlockedDungeon(final int playerLevel) {
        return dungeons.values().stream()
                .filter(dungeon -> playerLevel >= dungeon.getMinimumLevel())
                .max(Comparator.comparingInt(DungeonDefinition::getTier))
                .orElse(null);
    }

    public DungeonDefinition getNextLockedDungeon(final int playerLevel) {
        return dungeons.values().stream()
                .filter(dungeon -> playerLevel < dungeon.getMinimumLevel())
                .min(Comparator.comparingInt(DungeonDefinition::getMinimumLevel))
                .orElse(null);
    }

    public DungeonDefinition getDungeon(final String id) {
        return dungeons.get(id);
    }

    public Collection<DungeonDefinition> getAllDungeons() {
        return dungeons.values();
    }

    public NamespacedKey getOwnerKey() {
        return ownerKey;
    }

    public NamespacedKey getDungeonIdKey() {
        return dungeonIdKey;
    }

    private void completeDungeon(final Player player, final ActiveDungeonRun run) {
        final DungeonDefinition dungeon = run.getDungeon();
        final long completionTimeMs = System.currentTimeMillis() - run.getStartTimeMillis();
        activeRuns.remove(player.getUniqueId());
        lastObjectiveMessageMillis.remove(player.getUniqueId());

        removeRunEntities(run);
        clearVirtualObjectiveVisuals(player, run);

        final int completionXp = 450 + (dungeon.getTier() * 220)
                + (dungeon.getMiningTarget() * 10) + (dungeon.getGeneratorTarget() * 12);
        final int completionShards = 6 + (dungeon.getTier() * 3);
        final double completionMoney = 250.0 + (dungeon.getTier() * 140.0);
        plugin.getProgressionManager().addXp(player.getUniqueId(), completionXp);
        plugin.getProgressionManager().addShards(player.getUniqueId(), completionShards);
        plugin.getProgressionManager().addMoney(player.getUniqueId(), completionMoney);
        plugin.getProgressionManager().recordDungeonCompletion(player.getUniqueId(), completionTimeMs);
        plugin.getLeaderboardManager()
                .recordDungeonCompletion(player.getUniqueId(), player.getName(), dungeon.getId(), completionTimeMs);

        final ItemStack epicLoot = plugin.getLootSystem().generateEpicLoot(dungeon.getTier(), player);
        player.getWorld().dropItemNaturally(player.getLocation(), epicLoot);

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        player.sendMessage(ChatColor.AQUA + "========== DUNGEON COMPLETE ==========");
        player.sendMessage(ChatColor.GREEN + "Dungeon: " + ChatColor.GOLD + dungeon.getName());
        player.sendMessage(ChatColor.GREEN + "Time: " + ChatColor.GOLD + String.format("%.2f", completionTimeMs / 1000.0) + "s");
        player.sendMessage(ChatColor.GREEN + "Reward: " + ChatColor.GOLD + completionXp + " XP");
        player.sendMessage(ChatColor.GREEN + "Currencies: " + ChatColor.AQUA + completionShards + " shards"
                + ChatColor.GRAY + " + " + ChatColor.GREEN + "$" + String.format("%.2f", completionMoney));
        player.sendMessage(ChatColor.GREEN + "Bonus: " + ChatColor.GOLD + "Epic loot drop");
        player.sendMessage(ChatColor.AQUA + "======================================");

        if (plugin.getProgressionManager().isAutoDungeonModeEnabled(player.getUniqueId())) {
            final int delaySeconds = getAutoChainDelaySeconds();
            player.sendMessage(ChatColor.LIGHT_PURPLE + "[AUTO] Next dungeon starts in " + delaySeconds + "s.");
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline() || activeRuns.containsKey(player.getUniqueId())) {
                    return;
                }
                final DungeonDefinition nextDungeon = chooseAutoDungeon(player);
                if (nextDungeon != null) {
                    player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_TRAVEL, 0.8f, 1.15f);
                    startDungeon(player, nextDungeon.getId());
                }
            }, Math.max(20L, delaySeconds * 20L));
            return;
        }

        if (isSoloVisualMode()) {
            clearSoloView(player);
        }
        player.teleport(defaultWorld().getSpawnLocation().clone().add(0.5, 0.0, 0.5));
    }

    private void spawnNextWave(final Player player, final ActiveDungeonRun run) {
        final DungeonDefinition dungeon = run.getDungeon();
        final int remaining = run.getRemainingEnemies();
        if (remaining <= 0) {
            return;
        }

        final int waveSize = Math.min(remaining, Math.max(4, 3 + dungeon.getTier()));
        final Location center = dungeon.getSpawnLocation();

        for (int i = 0; i < waveSize; i++) {
            final EntityType type = dungeon.randomEnemyType(random);
            final Location spawnLocation = randomObjectiveLocation(center, 5, 14, 1);

            final Entity entity = player.getWorld().spawnEntity(spawnLocation, type);
            if (!(entity instanceof LivingEntity livingEntity)) {
                continue;
            }

            configureDungeonMob(livingEntity, dungeon, player);
            run.markEnemySpawned(entity.getUniqueId());
        }

        player.sendMessage(ChatColor.YELLOW + "New wave spawned: " + waveSize + " enemies.");
    }

    private void configureDungeonMob(final LivingEntity livingEntity, final DungeonDefinition dungeon, final Player owner) {
        final AttributeInstance healthAttribute = livingEntity.getAttribute(Attribute.MAX_HEALTH);
        final double multiplier = 1.0 + (dungeon.getTier() * 0.30);
        if (healthAttribute != null) {
            healthAttribute.setBaseValue(healthAttribute.getBaseValue() * multiplier);
            livingEntity.setHealth(healthAttribute.getBaseValue());
        }

        final AttributeInstance attackAttribute = livingEntity.getAttribute(Attribute.ATTACK_DAMAGE);
        if (attackAttribute != null) {
            attackAttribute.setBaseValue(Math.max(attackAttribute.getBaseValue(), 2.0 * multiplier));
        }

        livingEntity.setCustomName(ChatColor.DARK_RED + "[" + dungeon.getName() + "] " + livingEntity.getType().name());
        livingEntity.setCustomNameVisible(false);
        livingEntity.setCanPickupItems(false);
        livingEntity.setPersistent(false);

        if (livingEntity instanceof Mob mob) {
            mob.setTarget(owner);
            mob.setAware(true);
        }

        final String ownerAsText = owner.getUniqueId().toString();
        livingEntity.getPersistentDataContainer().set(ownerKey, PersistentDataType.STRING, ownerAsText);
        livingEntity.getPersistentDataContainer().set(dungeonIdKey, PersistentDataType.STRING, dungeon.getId());

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (!onlinePlayer.getUniqueId().equals(owner.getUniqueId())) {
                onlinePlayer.hideEntity(plugin, livingEntity);
            } else {
                onlinePlayer.showEntity(plugin, livingEntity);
            }
        }
    }

    private void prepareVirtualObjectives(final Player player, final ActiveDungeonRun run) {
        final DungeonDefinition dungeon = run.getDungeon();
        final Location center = dungeon.getSpawnLocation();

        if (dungeon.hasMiningObjective()) {
            final int nodeCount = Math.max(MIN_ORE_NODES, Math.min(MAX_ORE_NODES, dungeon.getMiningTarget() / 2));
            placeVirtualOreNodes(player, run, center, dungeon.getOreMaterial(), nodeCount);
        }

        if (dungeon.hasGeneratorObjective()) {
            final int nodeCount = Math.max(MIN_GENERATOR_NODES, Math.min(MAX_GENERATOR_NODES, dungeon.getGeneratorTarget() / 2));
            placeVirtualGeneratorNodes(player, run, center, nodeCount);
        }
    }

    private void placeVirtualOreNodes(
            final Player player,
            final ActiveDungeonRun run,
            final Location center,
            final Material oreMaterial,
            final int nodeCount) {
        int placed = 0;
        int attempts = 0;
        while (placed < nodeCount && attempts < nodeCount * 8) {
            attempts++;
            final Location node = randomObjectiveLocation(center, 3, 12, -1);
            if (run.isOreNode(node)) {
                continue;
            }
            run.registerOreNode(node, oreMaterial);
            player.sendBlockChange(node, oreMaterial.createBlockData());
            placed++;
        }
    }

    private void placeVirtualGeneratorNodes(
            final Player player,
            final ActiveDungeonRun run,
            final Location center,
            final int nodeCount) {
        int placed = 0;
        int attempts = 0;
        final BlockData generatorData = Material.RESPAWN_ANCHOR.createBlockData();
        while (placed < nodeCount && attempts < nodeCount * 8) {
            attempts++;
            final Location node = randomObjectiveLocation(center, 4, 10, -1);
            if (run.isGeneratorNode(node)) {
                continue;
            }
            run.registerGeneratorNode(node);
            player.sendBlockChange(node, generatorData);
            placed++;
        }
    }

    private void clearVirtualObjectiveVisuals(final Player player, final ActiveDungeonRun run) {
        for (Location oreNode : run.getOreNodeLocations()) {
            player.sendBlockChange(oreNode, oreNode.getBlock().getBlockData());
        }
        for (Location generatorNode : run.getGeneratorNodeLocations()) {
            player.sendBlockChange(generatorNode, generatorNode.getBlock().getBlockData());
        }
    }

    private void removeRunEntities(final ActiveDungeonRun run) {
        for (UUID entityId : run.getAliveEnemyIds()) {
            final Entity entity = Bukkit.getEntity(entityId);
            if (entity != null && entity.isValid()) {
                entity.remove();
            }
        }
    }

    private void applySoloView(final Player player) {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getUniqueId().equals(player.getUniqueId())) {
                continue;
            }
            player.hidePlayer(plugin, onlinePlayer);
            onlinePlayer.hidePlayer(plugin, player);
        }
    }

    private void clearSoloView(final Player player) {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getUniqueId().equals(player.getUniqueId())) {
                continue;
            }

            final boolean otherInDungeon = activeRuns.containsKey(onlinePlayer.getUniqueId());
            if (otherInDungeon) {
                player.hidePlayer(plugin, onlinePlayer);
                onlinePlayer.hidePlayer(plugin, player);
                continue;
            }

            player.showPlayer(plugin, onlinePlayer);
            onlinePlayer.showPlayer(plugin, player);
        }
    }

    private void sendObjectiveSummary(final Player player, final DungeonDefinition dungeon) {
        player.sendMessage(ChatColor.RED + "Combat Objective: " + ChatColor.YELLOW + dungeon.getEnemyCount() + " kills");
        player.sendMessage(ChatColor.GOLD + "Mining Objective: " + ChatColor.YELLOW + dungeon.getMiningTarget()
                + " ore veins (" + dungeon.getOreMaterial().name() + ")");
        player.sendMessage(ChatColor.AQUA + "Generator Objective: " + ChatColor.YELLOW + dungeon.getGeneratorTarget() + " charges");
    }

    private void sendObjectiveActionBar(final Player player, final ActiveDungeonRun run) {
        final long now = System.currentTimeMillis();
        final long last = lastObjectiveMessageMillis.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < 1200L) {
            return;
        }
        lastObjectiveMessageMillis.put(player.getUniqueId(), now);

        final DungeonDefinition dungeon = run.getDungeon();
        final String text = ChatColor.RED + "K "
                + run.getEnemiesDefeated() + "/" + dungeon.getEnemyCount()
                + ChatColor.GOLD + " | M "
                + run.getOresMined() + "/" + dungeon.getMiningTarget()
                + ChatColor.AQUA + " | G "
                + run.getGeneratorsCharged() + "/" + dungeon.getGeneratorTarget();
        player.sendActionBar(LegacyComponentSerializer.legacySection().deserialize(text));
    }

    private DungeonDefinition chooseAutoDungeon(final Player player) {
        final int level = plugin.getProgressionManager().getPlayerLevel(player.getUniqueId());
        final List<DungeonDefinition> unlocked = dungeons.values().stream()
                .filter(dungeon -> level >= dungeon.getMinimumLevel())
                .sorted(Comparator.comparingInt(DungeonDefinition::getTier))
                .toList();

        if (unlocked.isEmpty()) {
            return null;
        }

        final int fromIndex = Math.max(0, unlocked.size() - 6);
        final List<DungeonDefinition> pool = unlocked.subList(fromIndex, unlocked.size());
        return pool.get(random.nextInt(pool.size()));
    }

    private Material virtualOreReward(final Material oreMaterial) {
        return switch (oreMaterial) {
            case COAL_ORE -> Material.COAL;
            case IRON_ORE -> Material.RAW_IRON;
            case COPPER_ORE -> Material.RAW_COPPER;
            case GOLD_ORE, NETHER_GOLD_ORE -> Material.RAW_GOLD;
            case REDSTONE_ORE -> Material.REDSTONE;
            case DIAMOND_ORE -> Material.DIAMOND;
            case EMERALD_ORE -> Material.EMERALD;
            case ANCIENT_DEBRIS -> Material.NETHERITE_SCRAP;
            case AMETHYST_BLOCK -> Material.AMETHYST_SHARD;
            default -> Material.COBBLESTONE;
        };
    }

    private void registerDungeon(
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
        dungeons.put(id, new DungeonDefinition(
                id,
                name,
                description,
                tier,
                minimumLevel,
                enemyCount,
                miningTarget,
                generatorTarget,
                oreMaterial,
                spawnLocation,
                enemyTypes));
    }

    private void equipStarterKit(final Player player) {
        player.getInventory().clear();
        player.getInventory().setItem(0, createStarterSword());
        player.getInventory().setItem(1, createStarterBow());
        player.getInventory().setItem(2, new ItemStack(Material.ARROW, 64));
        player.getInventory().setItem(3, new ItemStack(Material.GOLDEN_APPLE, 4));
        player.getInventory().setItem(4, new ItemStack(Material.COOKED_BEEF, 32));
    }

    private ItemStack createStarterSword() {
        final ItemStack item = new ItemStack(Material.IRON_SWORD);
        final ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GOLD + "Dungeon Blade");
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Starter weapon for objective runs",
                    ChatColor.RED + "+10% base damage"));
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createStarterBow() {
        final ItemStack item = new ItemStack(Material.BOW);
        final ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GOLD + "Dungeon Bow");
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Reliable ranged support",
                    ChatColor.RED + "Includes starter arrows"));
            item.setItemMeta(meta);
        }
        return item;
    }

    private Location randomObjectiveLocation(
            final Location center,
            final int minRadius,
            final int maxRadius,
            final int yOffset) {
        final double angle = random.nextDouble() * Math.PI * 2.0;
        final int radius = minRadius + random.nextInt(Math.max(1, (maxRadius - minRadius) + 1));
        final int x = center.getBlockX() + (int) Math.round(Math.cos(angle) * radius);
        final int z = center.getBlockZ() + (int) Math.round(Math.sin(angle) * radius);
        final World world = center.getWorld();
        int y = Math.max(1, center.getBlockY() + yOffset);

        if (world != null) {
            int probeY = y;
            for (int i = 0; i < 6 && probeY > 2; i++) {
                if (!world.getBlockAt(x, probeY, z).getType().isAir()) {
                    y = probeY;
                    break;
                }
                probeY--;
            }
        }

        return normalizeToBlock(new Location(center.getWorld(), x, y, z));
    }

    private Location normalizeToBlock(final Location location) {
        final World world = location.getWorld();
        if (world == null) {
            return location;
        }
        return new Location(world, location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    private boolean isSoloVisualMode() {
        return plugin.getConfig().getBoolean("gameplay.solo-visual-mode", true);
    }

    private int getAutoChainDelaySeconds() {
        return Math.max(2, plugin.getConfig().getInt("gameplay.auto-chain-delay-seconds", 4));
    }

    private int getVirtualOreRespawnSeconds() {
        return Math.max(2, plugin.getConfig().getInt("gameplay.virtual-ore-respawn-seconds", 6));
    }

    private long getGeneratorCooldownMs() {
        return Math.max(1000L, plugin.getConfig().getLong("gameplay.generator-cooldown-ms", 2200L));
    }

    private World defaultWorld() {
        final String configuredWorldName = plugin.getConfig().getString("dungeons.world", "world");
        final World primaryWorld = Bukkit.getWorld(configuredWorldName);
        if (primaryWorld != null) {
            return primaryWorld;
        }

        final List<World> loadedWorlds = Bukkit.getWorlds();
        if (!loadedWorlds.isEmpty()) {
            return loadedWorlds.get(0);
        }

        throw new IllegalStateException("No worlds are loaded; cannot initialize dungeons.");
    }
}

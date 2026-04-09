package com.dungeonprogression.listeners;

import com.dungeonprogression.DungeonProgression;
import com.dungeonprogression.model.PlayerData;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.persistence.PersistentDataType;

public final class CombatListener implements Listener {

    private final DungeonProgression plugin;

    public CombatListener(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDefend(final EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (event instanceof EntityDamageByEntityEvent damageByEntityEvent) {
            final UUID ownerId = getDungeonOwner(damageByEntityEvent.getDamager());
            if (ownerId != null && !ownerId.equals(player.getUniqueId())) {
                event.setCancelled(true);
                return;
            }
        }

        final PlayerData data = plugin.getProgressionManager().getPlayerData(player.getUniqueId());
        final double reductionFactor = Math.min(0.75, data.getDefense() / 100.0);
        final double reducedDamage = event.getDamage() * (1.0 - reductionFactor);
        event.setDamage(Math.max(0.0, reducedDamage));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerAttack(final EntityDamageByEntityEvent event) {
        final Player player = resolvePlayerDamager(event.getDamager());
        if (player == null) {
            return;
        }

        if (event.getEntity() instanceof Player targetPlayer
                && (plugin.getDungeonManager().isInActiveDungeon(player.getUniqueId())
                || plugin.getDungeonManager().isInActiveDungeon(targetPlayer.getUniqueId()))) {
            event.setCancelled(true);
            return;
        }

        final UUID ownerId = getDungeonOwner(event.getEntity());
        if (ownerId != null && !ownerId.equals(player.getUniqueId())) {
            event.setCancelled(true);
            return;
        }

        final PlayerData data = plugin.getProgressionManager().getPlayerData(player.getUniqueId());
        double modifiedDamage = event.getDamage() * (1.0 + (data.getBonusDamage() / 100.0));
        modifiedDamage *= plugin.getProgressionManager().getDamageMultiplier(player.getUniqueId());

        if (ThreadLocalRandom.current().nextDouble(100.0) <= data.getCritChance()) {
            modifiedDamage *= 1.5;
            player.sendMessage(ChatColor.LIGHT_PURPLE + "Critical hit!");
        }

        event.setDamage(modifiedDamage);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDungeonMobDeath(final EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();

        final UUID ownerId = getDungeonOwner(entity);
        if (ownerId == null) {
            return;
        }

        final Player killer = entity.getKiller();
        if (killer == null || !killer.getUniqueId().equals(ownerId)) {
            return;
        }

        plugin.getDungeonManager().handleEnemyDefeat(ownerId, entity);
        event.getDrops().clear();
        event.setDroppedExp(0);
    }

    @EventHandler
    public void onPlayerDeath(final PlayerDeathEvent event) {
        plugin.getDungeonManager().endDungeon(event.getEntity().getUniqueId(), true);
    }

    private Player resolvePlayerDamager(final Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }

        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player player) {
            return player;
        }

        return null;
    }

    private UUID getDungeonOwner(final Entity entity) {
        final String ownerRaw = entity.getPersistentDataContainer().get(
                plugin.getDungeonManager().getOwnerKey(), PersistentDataType.STRING);
        if (ownerRaw == null || ownerRaw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(ownerRaw);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}

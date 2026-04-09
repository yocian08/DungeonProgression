package com.dungeonprogression.commands;

import com.dungeonprogression.DungeonProgression;
import com.dungeonprogression.managers.PlayerProgressionManager.RankInfo;
import com.dungeonprogression.model.DungeonDefinition;
import com.dungeonprogression.model.PlayerData;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class ProgressionCommand implements CommandExecutor {

    private final DungeonProgression plugin;

    public ProgressionCommand(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        final PlayerData data = plugin.getProgressionManager().getPlayerData(player.getUniqueId());
        final int progressPercent = (int) ((data.getXp() / (double) data.getXpToNextLevel()) * 100.0);
        final RankInfo currentRank = plugin.getProgressionManager().getCurrentRank(data.getLevel());
        final RankInfo nextRank = plugin.getProgressionManager().getNextRank(data.getLevel());
        final DungeonDefinition bestUnlocked = plugin.getDungeonManager().getBestUnlockedDungeon(data.getLevel());
        final DungeonDefinition nextLocked = plugin.getDungeonManager().getNextLockedDungeon(data.getLevel());

        player.sendMessage(ChatColor.AQUA + "========== YOUR PROGRESSION ==========");
        player.sendMessage(ChatColor.YELLOW + "Level: " + ChatColor.GOLD + data.getLevel());
        player.sendMessage(ChatColor.YELLOW + "Rank: " + currentRank.display());
        if (nextRank != null) {
            player.sendMessage(ChatColor.YELLOW + "Next Rank: " + nextRank.display()
                    + ChatColor.GRAY + " at level " + nextRank.requiredLevel());
        }
        player.sendMessage(ChatColor.YELLOW + "XP: " + ChatColor.GOLD + data.getXp()
                + ChatColor.GRAY + " / " + ChatColor.GOLD + data.getXpToNextLevel()
                + ChatColor.GRAY + " (" + progressPercent + "%)");

        player.sendMessage(ChatColor.DARK_GRAY + "----- Combat Stats -----");
        player.sendMessage(ChatColor.YELLOW + "Max Health: " + ChatColor.GOLD + data.getMaxHealth());
        player.sendMessage(ChatColor.YELLOW + "Bonus Damage: " + ChatColor.GOLD + String.format("%.2f", data.getBonusDamage()) + "%");
        player.sendMessage(ChatColor.YELLOW + "Defense: " + ChatColor.GOLD + String.format("%.2f", data.getDefense()) + "%");
        player.sendMessage(ChatColor.YELLOW + "Crit Chance: " + ChatColor.GOLD + String.format("%.2f", data.getCritChance()) + "%");
        player.sendMessage(ChatColor.YELLOW + "Damage Multiplier: " + ChatColor.GOLD
                + String.format("%.2fx", plugin.getProgressionManager().getDamageMultiplier(player.getUniqueId())));
        player.sendMessage(ChatColor.YELLOW + "XP Multiplier: " + ChatColor.GOLD
                + String.format("%.2fx", plugin.getProgressionManager().getXpMultiplier(player.getUniqueId())));

        player.sendMessage(ChatColor.DARK_GRAY + "----- Economy -----");
        player.sendMessage(ChatColor.YELLOW + "Shards: " + ChatColor.AQUA + data.getShards());
        player.sendMessage(ChatColor.YELLOW + "Money: " + ChatColor.GREEN
                + "$" + String.format("%.2f", plugin.getProgressionManager().getMoney(player.getUniqueId())));
        player.sendMessage(ChatColor.YELLOW + "Active Tag: " + ChatColor.RESET
                + (plugin.getProgressionManager().getActiveTagDisplay(player.getUniqueId()).isBlank()
                ? ChatColor.GRAY + "None"
                : plugin.getProgressionManager().getActiveTagDisplay(player.getUniqueId())));

        player.sendMessage(ChatColor.DARK_GRAY + "----- BattlePass -----");
        player.sendMessage(ChatColor.YELLOW + "Tier: " + ChatColor.LIGHT_PURPLE + data.getBattlePassTier());
        player.sendMessage(ChatColor.YELLOW + "BP XP: " + ChatColor.LIGHT_PURPLE + data.getBattlePassXp());
        player.sendMessage(ChatColor.YELLOW + "Kills/Mines/Clears: " + ChatColor.LIGHT_PURPLE
                + data.getBattlePassKills() + "/" + data.getBattlePassMines() + "/" + data.getBattlePassCompletions());

        player.sendMessage(ChatColor.DARK_GRAY + "----- Dungeon Career -----");
        player.sendMessage(ChatColor.YELLOW + "Completions: " + ChatColor.GOLD + data.getDungeonCompletions());
        player.sendMessage(ChatColor.YELLOW + "Total Time: " + ChatColor.GOLD + formatDuration(data.getTotalDungeonTimeMs()));
        player.sendMessage(ChatColor.YELLOW + "Total Ores Mined: " + ChatColor.GOLD + data.getTotalOresMined());
        player.sendMessage(ChatColor.YELLOW + "Generator Charges: " + ChatColor.GOLD + data.getTotalGeneratorCharges());
        player.sendMessage(ChatColor.YELLOW + "Auto-chain: " + ChatColor.GOLD
                + (data.isAutoDungeonModeEnabled() ? "ENABLED" : "DISABLED"));

        player.sendMessage(ChatColor.DARK_GRAY + "----- Recommended Grind -----");
        if (bestUnlocked != null) {
            player.sendMessage(ChatColor.YELLOW + "Farm now: " + ChatColor.GOLD + bestUnlocked.getName()
                    + ChatColor.GRAY + " (Tier " + bestUnlocked.getTier() + ")");
        }
        if (nextLocked != null) {
            player.sendMessage(ChatColor.YELLOW + "Next unlock: " + ChatColor.GOLD + nextLocked.getName()
                    + ChatColor.GRAY + " at level " + nextLocked.getMinimumLevel());
        }
        player.sendMessage(ChatColor.YELLOW + "Use /dungeon for GUI, /shop for full store, /battlepass for pass.");
        player.sendMessage(ChatColor.AQUA + "======================================");
        return true;
    }

    private String formatDuration(final long ms) {
        final long seconds = ms / 1000L;
        final long minutes = seconds / 60L;
        final long remainingSeconds = seconds % 60L;
        return minutes + "m " + remainingSeconds + "s";
    }
}

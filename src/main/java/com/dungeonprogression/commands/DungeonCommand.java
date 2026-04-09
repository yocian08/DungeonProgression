package com.dungeonprogression.commands;

import com.dungeonprogression.DungeonProgression;
import com.dungeonprogression.model.DungeonDefinition;
import java.util.Comparator;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class DungeonCommand implements CommandExecutor {

    private final DungeonProgression plugin;

    public DungeonCommand(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args.length == 0) {
            plugin.getGuiManager().openDungeonMenu(player);
            return true;
        }

        final String action = args[0].toLowerCase();
        switch (action) {
            case "menu", "gui" -> plugin.getGuiManager().openDungeonMenu(player);
            case "list" -> listDungeons(player);
            case "start" -> startDungeon(player, args);
            case "info" -> showDungeonInfo(player, args);
            case "tasks" -> showActiveTasks(player);
            case "autochain", "loop" -> toggleAutoChain(player);
            case "shop" -> plugin.getGuiManager().openShopMain(player);
            case "battlepass", "bp" -> plugin.getGuiManager().openBattlePassMenu(player);
            case "leave" -> plugin.getDungeonManager().endDungeon(player.getUniqueId(), false);
            default -> showHelp(player);
        }
        return true;
    }

    private void showHelp(final Player player) {
        player.sendMessage(ChatColor.AQUA + "========== DUNGEONS ==========");
        player.sendMessage(ChatColor.YELLOW + "/dungeon " + ChatColor.GRAY + "- Open dungeon GUI");
        player.sendMessage(ChatColor.YELLOW + "/dungeon list " + ChatColor.GRAY + "- Show all dungeons");
        player.sendMessage(ChatColor.YELLOW + "/dungeon info <id> " + ChatColor.GRAY + "- Dungeon details");
        player.sendMessage(ChatColor.YELLOW + "/dungeon start <id> " + ChatColor.GRAY + "- Begin a run");
        player.sendMessage(ChatColor.YELLOW + "/dungeon tasks " + ChatColor.GRAY + "- Show objective progress");
        player.sendMessage(ChatColor.YELLOW + "/dungeon autochain " + ChatColor.GRAY + "- Toggle non-stop grind");
        player.sendMessage(ChatColor.YELLOW + "/dungeon shop " + ChatColor.GRAY + "- Open full shop");
        player.sendMessage(ChatColor.YELLOW + "/dungeon battlepass " + ChatColor.GRAY + "- Open battlepass");
        player.sendMessage(ChatColor.YELLOW + "/dungeon leave " + ChatColor.GRAY + "- Leave your current run");
        player.sendMessage(ChatColor.AQUA + "==============================");
    }

    private void listDungeons(final Player player) {
        final int playerLevel = plugin.getProgressionManager().getPlayerLevel(player.getUniqueId());
        final List<DungeonDefinition> sorted = plugin.getDungeonManager()
                .getAllDungeons()
                .stream()
                .sorted(Comparator.comparingInt(DungeonDefinition::getTier))
                .toList();

        player.sendMessage(ChatColor.AQUA + "========== AVAILABLE DUNGEONS ==========");
        for (DungeonDefinition dungeon : sorted) {
            final boolean unlocked = playerLevel >= dungeon.getMinimumLevel();
            final String marker = unlocked ? ChatColor.GREEN + "[OK] " : ChatColor.RED + "[LOCKED] ";
            player.sendMessage(marker
                    + ChatColor.YELLOW + dungeon.getId()
                    + ChatColor.GRAY + " - " + dungeon.getName()
                    + ChatColor.DARK_GRAY + " (Tier " + dungeon.getTier()
                    + ", Lvl " + dungeon.getMinimumLevel()
                    + ", K" + dungeon.getEnemyCount()
                    + " M" + dungeon.getMiningTarget()
                    + " G" + dungeon.getGeneratorTarget() + ")");
        }
        player.sendMessage(ChatColor.AQUA + "========================================");
    }

    private void startDungeon(final Player player, final String[] args) {
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Usage: /dungeon start <id>");
            return;
        }
        plugin.getDungeonManager().startDungeon(player, args[1].toLowerCase());
    }

    private void showDungeonInfo(final Player player, final String[] args) {
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Usage: /dungeon info <id>");
            return;
        }

        final String dungeonId = args[1].toLowerCase();
        final DungeonDefinition dungeon = plugin.getDungeonManager().getDungeon(dungeonId);
        if (dungeon == null) {
            player.sendMessage(ChatColor.RED + "Unknown dungeon: " + dungeonId);
            return;
        }

        player.sendMessage(ChatColor.AQUA + "========== " + dungeon.getName().toUpperCase() + " ==========");
        player.sendMessage(ChatColor.YELLOW + "ID: " + ChatColor.GOLD + dungeon.getId());
        player.sendMessage(ChatColor.YELLOW + "Description: " + ChatColor.WHITE + dungeon.getDescription());
        player.sendMessage(ChatColor.YELLOW + "Tier: " + ChatColor.GOLD + dungeon.getTier());
        player.sendMessage(ChatColor.YELLOW + "Level Requirement: " + ChatColor.GOLD + dungeon.getMinimumLevel());
        player.sendMessage(ChatColor.YELLOW + "Combat Objective: " + ChatColor.GOLD + dungeon.getEnemyCount() + " kills");
        player.sendMessage(ChatColor.YELLOW + "Mining Objective: " + ChatColor.GOLD + dungeon.getMiningTarget()
                + ChatColor.GRAY + " (" + dungeon.getOreMaterial().name() + ")");
        player.sendMessage(ChatColor.YELLOW + "Generator Objective: " + ChatColor.GOLD + dungeon.getGeneratorTarget() + " charges");
        player.sendMessage(ChatColor.YELLOW + "Enemy Types: " + ChatColor.GOLD + dungeon.getEnemyTypes());
        player.sendMessage(ChatColor.AQUA + "========================================");
    }

    private void showActiveTasks(final Player player) {
        final String tasks = plugin.getDungeonManager().getActiveObjectiveProgress(player.getUniqueId());
        for (String line : tasks.split("\n")) {
            player.sendMessage(line);
        }
    }

    private void toggleAutoChain(final Player player) {
        final boolean enabled = plugin.getDungeonManager().toggleAutoDungeonMode(player);
        if (enabled) {
            player.sendMessage(ChatColor.LIGHT_PURPLE + "[AUTO] Auto-chain enabled.");
        } else {
            player.sendMessage(ChatColor.LIGHT_PURPLE + "[AUTO] Auto-chain disabled.");
        }
    }
}

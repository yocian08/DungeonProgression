package com.dungeonprogression.commands;

import com.dungeonprogression.DungeonProgression;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class BattlePassCommand implements CommandExecutor {

    private final DungeonProgression plugin;

    public BattlePassCommand(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        plugin.getGuiManager().openBattlePassMenu(player);
        return true;
    }
}

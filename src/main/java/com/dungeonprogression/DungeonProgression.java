package com.dungeonprogression;

import com.dungeonprogression.commands.BattlePassCommand;
import com.dungeonprogression.commands.DungeonCommand;
import com.dungeonprogression.commands.HelpCommand;
import com.dungeonprogression.commands.LeaderboardCommand;
import com.dungeonprogression.commands.ProgressionCommand;
import com.dungeonprogression.commands.ShopCommand;
import com.dungeonprogression.listeners.CombatListener;
import com.dungeonprogression.listeners.DungeonObjectiveListener;
import com.dungeonprogression.listeners.GuiListener;
import com.dungeonprogression.listeners.PlayerListener;
import com.dungeonprogression.managers.DisplayManager;
import com.dungeonprogression.managers.DungeonManager;
import com.dungeonprogression.managers.GuiManager;
import com.dungeonprogression.managers.HookManager;
import com.dungeonprogression.managers.LeaderboardManager;
import com.dungeonprogression.managers.LootSystem;
import com.dungeonprogression.managers.PlayerProfileManager;
import com.dungeonprogression.managers.PlayerProgressionManager;
import java.util.Objects;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class DungeonProgression extends JavaPlugin {

    private static DungeonProgression instance;

    private HookManager hookManager;
    private DungeonManager dungeonManager;
    private PlayerProgressionManager progressionManager;
    private PlayerProfileManager playerProfileManager;
    private LeaderboardManager leaderboardManager;
    private LootSystem lootSystem;
    private GuiManager guiManager;
    private DisplayManager displayManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        hookManager = new HookManager(this);
        progressionManager = new PlayerProgressionManager(this);
        playerProfileManager = new PlayerProfileManager(this);
        leaderboardManager = new LeaderboardManager(this);
        lootSystem = new LootSystem(this);
        dungeonManager = new DungeonManager(this);
        guiManager = new GuiManager(this);
        displayManager = new DisplayManager(this);

        hookManager.initialize();
        dungeonManager.initializeDungeons();

        registerCommands();
        registerListeners();

        displayManager.start();
        getLogger().info("DungeonProgression enabled for Minecraft 1.21.x");
    }

    @Override
    public void onDisable() {
        if (displayManager != null) {
            displayManager.stop();
        }

        if (dungeonManager != null) {
            dungeonManager.shutdown();
        }

        if (progressionManager != null) {
            progressionManager.saveAllPlayerData();
        }

        if (leaderboardManager != null) {
            leaderboardManager.saveLeaderboard();
        }
    }

    private void registerCommands() {
        registerCommand("dungeon", new DungeonCommand(this));
        registerCommand("progression", new ProgressionCommand(this));
        registerCommand("leaderboard", new LeaderboardCommand(this));
        registerCommand("dungeonhelp", new HelpCommand());
        registerCommand("shop", new ShopCommand(this));
        registerCommand("battlepass", new BattlePassCommand(this));
    }

    private void registerCommand(final String commandName, final CommandExecutor executor) {
        Objects.requireNonNull(
                        getCommand(commandName),
                        "Command '" + commandName + "' missing from plugin.yml")
                .setExecutor(executor);
    }

    private void registerListeners() {
        final PluginManager pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(new PlayerListener(this), this);
        pluginManager.registerEvents(new CombatListener(this), this);
        pluginManager.registerEvents(new DungeonObjectiveListener(this), this);
        pluginManager.registerEvents(new GuiListener(this), this);
    }

    public static DungeonProgression getInstance() {
        return instance;
    }

    public HookManager getHookManager() {
        return hookManager;
    }

    public DungeonManager getDungeonManager() {
        return dungeonManager;
    }

    public PlayerProgressionManager getProgressionManager() {
        return progressionManager;
    }

    public PlayerProfileManager getPlayerProfileManager() {
        return playerProfileManager;
    }

    public LeaderboardManager getLeaderboardManager() {
        return leaderboardManager;
    }

    public LootSystem getLootSystem() {
        return lootSystem;
    }

    public GuiManager getGuiManager() {
        return guiManager;
    }

    public DisplayManager getDisplayManager() {
        return displayManager;
    }
}

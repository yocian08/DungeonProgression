package com.dungeonprogression.managers;

import com.dungeonprogression.DungeonProgression;
import java.lang.reflect.Method;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class HookManager {

    private final DungeonProgression plugin;

    private Object economyProvider;
    private Class<?> economyClass;
    private Method economyGetBalanceMethod;
    private Method economyHasMethod;
    private Method economyDepositMethod;
    private Method economyWithdrawMethod;

    private boolean placeholderApiEnabled;
    private Method placeholderSetMethod;

    public HookManager(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        setupPlaceholderApi();
        setupVaultEconomy();
    }

    public boolean hasEconomy() {
        return economyProvider != null;
    }

    public double getBalance(final Player player) {
        if (!hasEconomy() || player == null) {
            return 0.0;
        }
        try {
            final Object result = economyGetBalanceMethod.invoke(economyProvider, player);
            if (result instanceof Number number) {
                return number.doubleValue();
            }
        } catch (Exception ignored) {
            // Ignore and fallback to 0.
        }
        return 0.0;
    }

    public boolean deposit(final Player player, final double amount) {
        if (!hasEconomy() || player == null || amount <= 0.0) {
            return false;
        }
        try {
            final Object response = economyDepositMethod.invoke(economyProvider, player, amount);
            return isTransactionSuccess(response);
        } catch (Exception ignored) {
            return false;
        }
    }

    public boolean withdraw(final Player player, final double amount) {
        if (!hasEconomy() || player == null || amount <= 0.0) {
            return false;
        }
        try {
            final Object hasResult = economyHasMethod.invoke(economyProvider, player, amount);
            if (!(hasResult instanceof Boolean hasEnough) || !hasEnough) {
                return false;
            }
            final Object response = economyWithdrawMethod.invoke(economyProvider, player, amount);
            return isTransactionSuccess(response);
        } catch (Exception ignored) {
            return false;
        }
    }

    public String applyPlaceholders(final Player player, final String text) {
        String parsed = text == null ? "" : text;

        if (player != null) {
            parsed = parsed
                    .replace("%player_name%", player.getName())
                    .replace("%dp_level%", String.valueOf(plugin.getProgressionManager().getPlayerLevel(player.getUniqueId())))
                    .replace("%dp_rank%", plugin.getProgressionManager().getRankDisplay(player.getUniqueId()))
                    .replace("%dp_shards%", String.valueOf(plugin.getProgressionManager().getShards(player.getUniqueId())))
                    .replace("%dp_money%", String.format("%.2f", plugin.getProgressionManager().getMoney(player.getUniqueId())))
                    .replace("%dp_battlepass_tier%", String.valueOf(plugin.getProgressionManager().getPlayerData(player.getUniqueId()).getBattlePassTier()))
                    .replace("%dp_battlepass_xp%", String.valueOf(plugin.getProgressionManager().getPlayerData(player.getUniqueId()).getBattlePassXp()))
                    .replace("%dp_tag%", plugin.getProgressionManager().getActiveTagDisplay(player.getUniqueId()))
                    .replace("%dp_online%", String.valueOf(Bukkit.getOnlinePlayers().size()));
        } else {
            parsed = parsed.replace("%dp_online%", String.valueOf(Bukkit.getOnlinePlayers().size()));
        }

        if (placeholderApiEnabled && player != null && placeholderSetMethod != null) {
            try {
                final Object result = placeholderSetMethod.invoke(null, player, parsed);
                if (result instanceof String parsedByPapi) {
                    parsed = parsedByPapi;
                }
            } catch (Exception ignored) {
                // Keep internal placeholder result if PAPI call fails.
            }
        }

        return ChatColor.translateAlternateColorCodes('&', parsed);
    }

    private void setupPlaceholderApi() {
        placeholderApiEnabled = plugin.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI");
        if (!placeholderApiEnabled) {
            plugin.getLogger().info("PlaceholderAPI not found - using internal placeholders only.");
            return;
        }

        try {
            final Class<?> placeholderClass = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
            placeholderSetMethod = placeholderClass.getMethod("setPlaceholders", Player.class, String.class);
            plugin.getLogger().info("PlaceholderAPI detected - placeholders enabled.");
        } catch (Exception exception) {
            placeholderApiEnabled = false;
            placeholderSetMethod = null;
            plugin.getLogger().warning("PlaceholderAPI detected but hook failed: " + exception.getMessage());
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void setupVaultEconomy() {
        if (!plugin.getServer().getPluginManager().isPluginEnabled("Vault")) {
            plugin.getLogger().warning("Vault not found - plugin will use local money fallback.");
            return;
        }

        try {
            economyClass = Class.forName("net.milkbowl.vault.economy.Economy");
            final RegisteredServiceProvider provider = plugin.getServer()
                    .getServicesManager()
                    .getRegistration((Class) economyClass);
            if (provider == null) {
                plugin.getLogger().warning("Vault detected but no economy provider registered.");
                return;
            }

            economyProvider = provider.getProvider();
            if (economyProvider == null) {
                plugin.getLogger().warning("Vault economy provider was null.");
                return;
            }

            economyGetBalanceMethod = economyClass.getMethod("getBalance", org.bukkit.OfflinePlayer.class);
            economyHasMethod = economyClass.getMethod("has", org.bukkit.OfflinePlayer.class, double.class);
            economyDepositMethod = economyClass.getMethod("depositPlayer", org.bukkit.OfflinePlayer.class, double.class);
            economyWithdrawMethod = economyClass.getMethod("withdrawPlayer", org.bukkit.OfflinePlayer.class, double.class);
            plugin.getLogger().info("Vault economy hooked successfully.");
        } catch (Exception exception) {
            economyProvider = null;
            plugin.getLogger().warning("Vault hook failed. Using local fallback: " + exception.getMessage());
        }
    }

    private boolean isTransactionSuccess(final Object response) {
        if (response == null) {
            return true;
        }
        try {
            final Method transactionSuccessMethod = response.getClass().getMethod("transactionSuccess");
            final Object result = transactionSuccessMethod.invoke(response);
            return result instanceof Boolean bool && bool;
        } catch (Exception ignored) {
            return true;
        }
    }
}

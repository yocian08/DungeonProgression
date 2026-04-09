package com.dungeonprogression.listeners;

import com.dungeonprogression.DungeonProgression;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public final class GuiListener implements Listener {

    private final DungeonProgression plugin;

    public GuiListener(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(final InventoryClickEvent event) {
        plugin.getGuiManager().handleClick(event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryDrag(final InventoryDragEvent event) {
        plugin.getGuiManager().handleDrag(event);
    }
}

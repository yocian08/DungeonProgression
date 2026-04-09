package com.dungeonprogression.listeners;

import com.dungeonprogression.DungeonProgression;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public final class DungeonObjectiveListener implements Listener {

    private final DungeonProgression plugin;

    public DungeonObjectiveListener(final DungeonProgression plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(final BlockBreakEvent event) {
        if (plugin.getDungeonManager().mineVirtualOre(event.getPlayer(), event.getBlock().getLocation())) {
            event.setCancelled(true);
            event.setDropItems(false);
            event.setExpToDrop(0);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onGeneratorInteract(final PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }

        if (plugin.getDungeonManager().activateGenerator(event.getPlayer(), event.getClickedBlock().getLocation())) {
            event.setCancelled(true);
        }
    }
}

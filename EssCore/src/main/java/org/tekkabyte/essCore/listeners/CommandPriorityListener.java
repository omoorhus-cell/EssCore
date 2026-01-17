package org.tekkabyte.essCore.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.tekkabyte.essCore.EssCore;

public class CommandPriorityListener implements Listener {

    private final EssCore plugin;

    public CommandPriorityListener(EssCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onCmd(PlayerCommandPreprocessEvent e) {
        String msg = e.getMessage();
        if (msg == null || msg.isEmpty()) return;

        String lowered = msg.toLowerCase();

        if (lowered.equals("/god") || lowered.startsWith("/god ")) {
            if (!e.getPlayer().hasPermission("essentials.god")) return;
            e.setCancelled(true);
            String withoutSlash = msg.substring(1);
            plugin.getServer().dispatchCommand(e.getPlayer(), "esscore:" + withoutSlash);
        }
    }
}
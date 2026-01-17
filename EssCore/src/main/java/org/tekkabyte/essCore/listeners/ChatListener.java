package org.tekkabyte.essCore.listeners;

import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.tekkabyte.essCore.EssCore;

public class ChatListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onChat(AsyncPlayerChatEvent event) {
        var player = event.getPlayer();
        var dm = EssCore.getInstance().getDataManager();

        String nick = dm.getNick(player);
        if (nick != null && !nick.isBlank()) {
            player.setDisplayName(ChatColor.translateAlternateColorCodes('&', nick));
        } else {
            player.setDisplayName(player.getName());
        }

        String color = dm.getChatColor(player);
        if (color != null && !color.isBlank()) {
        }
    }
}
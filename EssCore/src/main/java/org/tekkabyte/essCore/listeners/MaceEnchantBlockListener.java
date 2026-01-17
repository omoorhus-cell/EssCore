package org.tekkabyte.essCore.listeners;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;

public class MaceEnchantBlockListener implements Listener {

    @EventHandler
    public void onEnchantPrepare(PrepareItemEnchantEvent event) {
        if (event.getItem().getType() == Material.MACE) {
            event.setCancelled(true);
            event.getEnchanter().sendMessage(ChatColor.RED + "You cannot enchant a Mace.");
        }
    }
}
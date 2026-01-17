package org.tekkabyte.essCore.listeners;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;

public class MaceAnvilBlockListener implements Listener {

    @EventHandler
    public void onAnvilPrepare(PrepareAnvilEvent event) {
        ItemStack left = event.getInventory().getItem(0);
        ItemStack right = event.getInventory().getItem(1);

        if ((left != null && left.getType() == Material.MACE)
                || (right != null && right.getType() == Material.MACE)) {
            event.setResult(null);
        }
    }
}
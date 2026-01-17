package org.tekkabyte.essCore.listeners;

import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;

public class EndTravelBlockListener implements Listener {

    private static final String MSG = ChatColor.RED + "Travel to The End is disabled.";

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        if (event.getTo() == null || event.getTo().getWorld() == null) return;

        if (event.getTo().getWorld().getEnvironment() == World.Environment.THE_END) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(MSG);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPortal(PlayerPortalEvent event) {
        if (event.getTo() == null || event.getTo().getWorld() == null) return;

        if (event.getTo().getWorld().getEnvironment() == World.Environment.THE_END) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(MSG);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onVehicleExit(VehicleExitEvent event) {
        if (!(event.getExited() instanceof Player player)) return;

        World world = player.getWorld();
        if (world.getEnvironment() == World.Environment.THE_END) {
            event.setCancelled(true);
            player.sendMessage(MSG);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onVehicleEnter(VehicleEnterEvent event) {
        if (!(event.getEntered() instanceof Player player)) return;

        if (player.getWorld().getEnvironment() == World.Environment.THE_END) {
            event.setCancelled(true);
            player.sendMessage(MSG);
        }
    }

    public static void enforce(Player player) {
        if (player.getWorld().getEnvironment() != World.Environment.THE_END) return;

        if (player.isInsideVehicle()) {
            Entity vehicle = player.getVehicle();
            if (vehicle != null) vehicle.eject();
        }

        player.sendMessage(MSG);
    }
}

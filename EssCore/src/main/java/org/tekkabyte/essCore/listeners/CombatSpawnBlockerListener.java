package org.tekkabyte.essCore.listeners;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;
import org.tekkabyte.essCore.utils.WorldGuardRegionUtil;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CombatSpawnBlockerListener implements Listener {

    private final EssCore plugin;
    private final Map<UUID, Location> lastOutside = new ConcurrentHashMap<>();
    private final Map<UUID, Long> msgCooldown = new ConcurrentHashMap<>();

    public CombatSpawnBlockerListener(EssCore plugin) {
        this.plugin = plugin;
    }

    private boolean isInCombat(Player p) {
        return p != null && p.hasMetadata("combat");
    }

    private String regionId() {
        return plugin.getConfig().getString("combat-spawn-block.region", "spawn");
    }

    private boolean isSpawn(Location loc) {
        return WorldGuardRegionUtil.isInRegion(loc, regionId());
    }

    private void maybeRememberLastOutside(Player p, Location loc) {
        if (p == null || loc == null) return;
        if (!isInCombat(p)) return;
        if (!isSpawn(loc)) lastOutside.put(p.getUniqueId(), loc.clone());
    }

    private void deny(Player p) {
        if (p == null) return;

        long now = System.currentTimeMillis();
        long cdMs = (long) (plugin.getConfig().getDouble("combat-spawn-block.message-cooldown-seconds", 0.75) * 1000.0);
        long last = msgCooldown.getOrDefault(p.getUniqueId(), 0L);
        if (now - last < cdMs) return;
        msgCooldown.put(p.getUniqueId(), now);

        String msg = plugin.getConfig().getString("combat-spawn-block.message",
                "&cYou cannot enter spawn while in combat!");
        MessageUtil.sendMessage(p, msg);
    }

    private void pushBack(Player p, Location from, Location to) {
        if (p == null || from == null || to == null) return;

        Vector move = to.toVector().subtract(from.toVector());
        move.setY(0);

        if (move.lengthSquared() < 0.0001) {
            move = p.getLocation().getDirection();
            move.setY(0);
        }
        if (move.lengthSquared() < 0.0001) return;

        Vector backwards = move.normalize().multiply(-1);

        double strength = plugin.getConfig().getDouble("combat-spawn-block.push-strength", 1.05);
        double up = plugin.getConfig().getDouble("combat-spawn-block.push-up", 0.08);

        Vector vel = backwards.multiply(strength);
        vel.setY(up);

        p.setVelocity(vel);
    }

    private Location getFallbackOutside(Player p, Location fallback) {
        Location saved = lastOutside.get(p.getUniqueId());
        if (saved != null && saved.getWorld() != null && !isSpawn(saved)) return saved.clone();
        return fallback == null ? null : fallback.clone();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        Location from = e.getFrom();
        Location to = e.getTo();
        if (to == null) return;

        maybeRememberLastOutside(p, from);

        if (!isInCombat(p)) return;

        if (!isSpawn(from) && isSpawn(to)) {
            Location safe = getFallbackOutside(p, from);
            if (safe != null) e.setTo(safe);
            pushBack(p, from, to);
            deny(p);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent e) {
        Player p = e.getPlayer();
        Location from = e.getFrom();
        Location to = e.getTo();
        if (to == null) return;

        maybeRememberLastOutside(p, from);

        if (!isInCombat(p)) return;

        if (isSpawn(to) && !isSpawn(from)) {
            e.setCancelled(true);
            pushBack(p, from, to);
            deny(p);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
    public void onTeleportFailsafe(PlayerTeleportEvent e) {
        Player p = e.getPlayer();
        if (!isInCombat(p)) return;

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!p.isOnline()) return;

            Location now = p.getLocation();
            if (!isSpawn(now)) return;

            Location safe = getFallbackOutside(p, now);
            if (safe != null) {
                p.teleport(safe);
                pushBack(p, safe, now);
                deny(p);
            }
        });
    }
}
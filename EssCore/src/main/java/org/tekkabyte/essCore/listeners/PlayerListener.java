package org.tekkabyte.essCore.listeners;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.commands.Vanish;
import org.tekkabyte.essCore.utils.MessageUtil;
import org.tekkabyte.essCore.utils.TeleportUtil;
import org.tekkabyte.essCore.utils.WarmupTimer;

import java.util.Map;

public class PlayerListener implements Listener {

    private static final String SEE_PERM = "essentials.vanish.see";

    @EventHandler
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (EssCore.getInstance().getDataManager().isInGodMode(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        WarmupTimer.cancelIfMoved(e.getPlayer());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joiner = event.getPlayer();
        EssCore plugin = EssCore.getInstance();

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (!plugin.getDataManager().isVanished(online)) continue;

            if (joiner.hasPermission(SEE_PERM)) {
                joiner.showPlayer(plugin, online);
            } else {
                joiner.hidePlayer(plugin, online);
            }
        }

        if (plugin.getDataManager().isVanished(joiner)) {
            if (plugin.getConfig().getBoolean("settings.vanish.hide-join-message", true)) {
                event.setJoinMessage(null);
            }
            Vanish.setVanish(plugin, joiner, true);
        }

        if (!joiner.hasPlayedBefore() && plugin.getConfig().getBoolean("settings.first-join.teleport", true)) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                Location dest = resolveSafeBedOrSpawn(plugin, joiner);
                TeleportUtil.teleportRetainingRideStack(plugin, joiner, dest);
                MessageUtil.sendMessage(joiner, "first-join.teleported");
            });
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        EssCore plugin = EssCore.getInstance();
        if (!plugin.getConfig().getBoolean("settings.respawn.teleport", true)) return;

        Player player = event.getPlayer();
        Location dest = resolveSafeBedOrSpawn(plugin, player);
        event.setRespawnLocation(dest);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        EssCore plugin = EssCore.getInstance();
        if (!plugin.getConfig().getBoolean("settings.pvp-reward.enabled", true)) return;

        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;

        if (plugin.getEconomyHook() == null || !plugin.getEconomyHook().isReady()) return;
        Economy econ = plugin.getEconomyHook().getEconomy();
        if (econ == null) return;

        int divisor = plugin.getConfig().getInt("settings.pvp-reward.divisor", 10);
        if (divisor <= 0) divisor = 10;

        boolean takeFromVictim = plugin.getConfig().getBoolean("settings.pvp-reward.take-from-victim", true);

        double networth = econ.getBalance(victim);
        if (networth <= 0.0) return;

        double payout = networth / divisor;

        double min = plugin.getConfig().getDouble("settings.pvp-reward.min", 0.0);
        double max = plugin.getConfig().getDouble("settings.pvp-reward.max", -1.0);

        if (payout < min) payout = min;
        if (max >= 0.0 && payout > max) payout = max;

        if (payout <= 0.0) return;

        if (takeFromVictim) {
            if (!econ.has(victim, payout)) return;
            econ.withdrawPlayer(victim, payout);
        }

        econ.depositPlayer(killer, payout);

        MessageUtil.sendMessage(killer, "pvp-reward.killer", Map.of(
                "amount", econ.format(payout),
                "player", victim.getName()
        ));

        if (plugin.getConfig().getBoolean("settings.pvp-reward.notify-victim", true)) {
            MessageUtil.sendMessage(victim, "pvp-reward.victim", Map.of(
                    "amount", econ.format(payout),
                    "player", killer.getName()
            ));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        EssCore plugin = EssCore.getInstance();

        plugin.getDataManager().removeTpaRequest(player.getUniqueId());
        WarmupTimer.clear(player);

        if (plugin.getDataManager().isVanished(player)) {
            if (plugin.getConfig().getBoolean("settings.vanish.hide-quit-message", true)) {
                event.setQuitMessage(null);
            }
        }

        Vanish.stopActionbar(player);
        plugin.getDataManager().clearVanished(player);
    }


    private static Location resolveSafeBedOrSpawn(EssCore plugin, Player player) {
        Location bed = player.getRespawnLocation();
        if (bed != null) {
            Location safeBed = findSafeNear(plugin, bed, 3);
            if (safeBed != null) return safeBed;
        }

        Location spawn = plugin.getDataManager().getSpawn();
        if (spawn == null) spawn = player.getWorld().getSpawnLocation();

        Location safeSpawn = findSafeNear(plugin, spawn, 6);
        return safeSpawn != null ? safeSpawn : spawn;
    }

    private static Location findSafeNear(EssCore plugin, Location base, int radius) {
        if (base == null || base.getWorld() == null) return null;

        World w = base.getWorld();

        if (!w.isChunkLoaded(base.getBlockX() >> 4, base.getBlockZ() >> 4)) {
            w.getChunkAt(base).load();
        }

        Location exact = base.clone();
        exact.setYaw(base.getYaw());
        exact.setPitch(base.getPitch());
        if (isSafeStandLocation(exact)) return center(exact);

        int baseY = base.getBlockY();
        for (int r = 1; r <= radius; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) continue;

                    for (int dy = -2; dy <= 2; dy++) {
                        Location test = new Location(w,
                                base.getBlockX() + dx,
                                baseY + dy,
                                base.getBlockZ() + dz,
                                base.getYaw(),
                                base.getPitch()
                        );

                        if (isSafeStandLocation(test)) return center(test);
                    }
                }
            }
        }

        return null;
    }

    private static Location center(Location l) {
        return new Location(
                l.getWorld(),
                l.getBlockX() + 0.5,
                l.getBlockY(),
                l.getBlockZ() + 0.5,
                l.getYaw(),
                l.getPitch()
        );
    }

    private static boolean isSafeStandLocation(Location loc) {
        if (loc == null || loc.getWorld() == null) return false;

        World w = loc.getWorld();

        if (!w.getWorldBorder().isInside(loc)) return false;

        Block feet = w.getBlockAt(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
        Block head = w.getBlockAt(loc.getBlockX(), loc.getBlockY() + 1, loc.getBlockZ());
        Block below = w.getBlockAt(loc.getBlockX(), loc.getBlockY() - 1, loc.getBlockZ());

        if (!below.getType().isSolid()) return false;

        if (!isPassableSafe(feet.getType())) return false;
        if (!isPassableSafe(head.getType())) return false;

        Material floor = below.getType();
        if (isDangerous(floor)) return false;

        if (isDangerous(feet.getType())) return false;
        if (isDangerous(head.getType())) return false;

        return true;
    }

    private static boolean isPassableSafe(Material m) {
        return m.isAir() || !m.isSolid();
    }

    private static boolean isDangerous(Material m) {
        if (m == null) return true;

        if (m == Material.LAVA) return true;
        if (m == Material.WATER) return true;

        if (m == Material.FIRE || m == Material.SOUL_FIRE) return true;
        if (m == Material.CAMPFIRE || m == Material.SOUL_CAMPFIRE) return true;
        if (m == Material.MAGMA_BLOCK) return true;

        if (m == Material.CACTUS) return true;
        if (m == Material.SWEET_BERRY_BUSH) return true;

        if (m == Material.WITHER_ROSE) return true;
        if (m == Material.POWDER_SNOW) return true;

        return false;
    }
}

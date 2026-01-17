package org.tekkabyte.essCore.commands;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;
import org.tekkabyte.essCore.utils.WarmupTimer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class Rtp implements CommandExecutor {

    private static final Map<UUID, Long> COOLDOWNS = new ConcurrentHashMap<>();

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("essentials.rtp")) {
            MessageUtil.sendMessage(player, "rtp.no-permission");
            return true;
        }

        EssCore plugin = EssCore.getInstance();
        World world = player.getWorld();

        var allowed = plugin.getConfig().getStringList("settings.rtp.allowed-worlds");
        if (allowed != null && !allowed.isEmpty()
                && allowed.stream().noneMatch(w -> w.equalsIgnoreCase(world.getName()))) {
            MessageUtil.sendMessage(player, "rtp.bad-world");
            return true;
        }

        int minR = plugin.getConfig().getInt("settings.rtp.min-radius", 500);
        int maxR = plugin.getConfig().getInt("settings.rtp.max-radius", 5000);
        int attempts = plugin.getConfig().getInt("settings.rtp.max-attempts", 30);

        int radius = maxR;
        if (args.length >= 1) {
            try {
                radius = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                MessageUtil.sendMessage(player, "rtp.usage");
                return true;
            }
        }
        if (radius < minR) radius = minR;
        if (radius > maxR) radius = maxR;

        int cdSeconds = plugin.getConfig().getInt("settings.rtp.cooldown", 60);
        if (cdSeconds > 0) {
            long now = System.currentTimeMillis();
            long next = COOLDOWNS.getOrDefault(player.getUniqueId(), 0L);
            if (next > now) {
                long remaining = (next - now + 999) / 1000;
                MessageUtil.sendMessage(player, "rtp.cooldown", Map.of("time", String.valueOf(remaining)));
                return true;
            }
        }

        int warmupSeconds = plugin.getConfig().getInt("settings.rtp.warmup", 3);
        final int finalRadius = radius;
        final int finalAttempts = attempts;

        if (warmupSeconds > 0) {
            MessageUtil.sendMessage(player, "rtp.warmup", Map.of("time", String.valueOf(warmupSeconds)));

            WarmupTimer.start(
                    player,
                    warmupSeconds,
                    "actionbar.rtp-countdown",
                    "actionbar.teleport-cancelled",
                    (p) -> {
                        boolean ok = doTeleport(plugin, p, finalRadius, finalAttempts);
                        if (ok) setCooldown(plugin, p);
                    }
            );
            return true;
        }

        boolean ok = doTeleport(plugin, player, radius, attempts);
        if (ok) setCooldown(plugin, player);
        return true;
    }

    private void setCooldown(EssCore plugin, Player player) {
        int cdSeconds = plugin.getConfig().getInt("settings.rtp.cooldown", 60);
        if (cdSeconds <= 0) return;
        COOLDOWNS.put(player.getUniqueId(), System.currentTimeMillis() + (cdSeconds * 1000L));
    }

    private boolean doTeleport(EssCore plugin, Player player, int radius, int attempts) {
        World world = player.getWorld();
        MessageUtil.sendMessage(player, "rtp.searching");

        Location center = getCenter(plugin, world);
        Location found = findSafe(world, center, radius, attempts);

        if (found == null) {
            MessageUtil.sendMessage(player, "rtp.failed");
            return false;
        }

        found.setX(found.getBlockX() + 0.5);
        found.setZ(found.getBlockZ() + 0.5);

        teleportRetainingRideStack(plugin, player, found);
        MessageUtil.sendMessage(player, "rtp.success");
        MessageUtil.sendActionBar(player, "actionbar.teleport-done");
        return true;
    }

    private Location getCenter(EssCore plugin, World world) {
        boolean override = plugin.getConfig().getBoolean("settings.rtp.center.enabled", false);
        boolean useWorldSpawn = plugin.getConfig().getBoolean("settings.rtp.use-world-spawn-center", true);

        if (override) {
            String wName = plugin.getConfig().getString("settings.rtp.center.world", world.getName());
            World w = plugin.getServer().getWorld(wName);
            if (w != null) {
                double x = plugin.getConfig().getDouble("settings.rtp.center.x", 0);
                double z = plugin.getConfig().getDouble("settings.rtp.center.z", 0);
                return new Location(w, x, w.getSpawnLocation().getY(), z);
            }
        }

        if (useWorldSpawn) {
            Location sp = world.getSpawnLocation();
            return new Location(world, sp.getX(), sp.getY(), sp.getZ());
        }

        return new Location(world, 0, world.getSpawnLocation().getY(), 0);
    }

    private Location findSafe(World world, Location center, int radius, int attempts) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        for (int i = 0; i < attempts; i++) {
            int dx = rng.nextInt(-radius, radius + 1);
            int dz = rng.nextInt(-radius, radius + 1);

            int x = center.getBlockX() + dx;
            int z = center.getBlockZ() + dz;

            Block top = world.getHighestBlockAt(x, z);
            if (top == null) continue;

            Material ground = top.getType();
            if (!ground.isSolid()) continue;

            if (ground == Material.LAVA || ground == Material.MAGMA_BLOCK
                    || ground == Material.CAMPFIRE || ground == Material.SOUL_CAMPFIRE
                    || ground == Material.FIRE || ground == Material.SOUL_FIRE) {
                continue;
            }

            Block head = top.getRelative(0, 1, 0);
            Block above = top.getRelative(0, 2, 0);
            if (!isBreathable(head.getType()) || !isBreathable(above.getType())) continue;

            if (head.getType() == Material.WATER || head.getType() == Material.LAVA) continue;

            return top.getLocation().add(0, 1, 0);
        }
        return null;
    }

    private boolean isBreathable(Material m) {
        return m == Material.AIR || m == Material.CAVE_AIR || m == Material.VOID_AIR;
    }

    private static void teleportRetainingRideStack(EssCore plugin, Player player, Location dest) {
        Entity root = getTopVehicle(player);
        RideNode tree = captureRideTree(root);

        detachRideTree(tree);
        root.teleport(dest);

        plugin.getServer().getScheduler().runTask(plugin, () -> reattachRideTree(tree));
    }

    private static Entity getTopVehicle(Entity e) {
        Entity cur = e;
        while (cur.getVehicle() != null) cur = cur.getVehicle();
        return cur;
    }

    private static RideNode captureRideTree(Entity root) {
        RideNode node = new RideNode(root);
        for (Entity passenger : new ArrayList<>(root.getPassengers())) {
            node.passengers.add(captureRideTree(passenger));
        }
        return node;
    }

    private static void detachRideTree(RideNode node) {
        for (RideNode child : node.passengers) detachRideTree(child);
        node.entity.eject();
    }

    private static void reattachRideTree(RideNode node) {
        for (RideNode child : node.passengers) {
            if (!node.entity.isValid() || !child.entity.isValid()) continue;
            node.entity.addPassenger(child.entity);
            reattachRideTree(child);
        }
    }

    private static final class RideNode {
        private final Entity entity;
        private final List<RideNode> passengers = new ArrayList<>();
        private RideNode(Entity entity) { this.entity = entity; }
    }
}
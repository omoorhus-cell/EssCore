package org.tekkabyte.essCore.commands;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Tp implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("essentials.tp")) {
            MessageUtil.sendMessage(player, "tp.no-permission");
            return true;
        }

        if (args.length == 0) {
            MessageUtil.sendMessage(player, "usage", Map.of("usage",
                    "/tp <player>\n" +
                            "/tp <player1> <player2>\n" +
                            "/tp <x> <y> <z>\n" +
                            "/tp <player> <x> <y> <z>"));
            return true;
        }

        EssCore plugin = EssCore.getInstance();

        if (args.length == 3 && isNumber(args[0]) && isNumber(args[1]) && isNumber(args[2])) {
            double x = Double.parseDouble(args[0]);
            double y = Double.parseDouble(args[1]);
            double z = Double.parseDouble(args[2]);

            Location dest = new Location(player.getWorld(), x, y, z, player.getLocation().getYaw(), player.getLocation().getPitch());
            teleportRetainingRideStack(plugin, player, dest);

            MessageUtil.sendMessage(player, "tp.teleported-coords", Map.of(
                    "x", trim(x), "y", trim(y), "z", trim(z)
            ));
            return true;
        }

        if (args.length == 4 && isNumber(args[1]) && isNumber(args[2]) && isNumber(args[3])) {
            Player targetPlayer = plugin.getServer().getPlayer(args[0]);
            if (targetPlayer == null) {
                MessageUtil.sendMessage(player, "tp.player-not-found", Map.of("player", args[0]));
                return true;
            }

            double x = Double.parseDouble(args[1]);
            double y = Double.parseDouble(args[2]);
            double z = Double.parseDouble(args[3]);

            World w = targetPlayer.getWorld();
            Location dest = new Location(w, x, y, z, targetPlayer.getLocation().getYaw(), targetPlayer.getLocation().getPitch());
            teleportRetainingRideStack(plugin, targetPlayer, dest);

            MessageUtil.sendMessage(player, "tp.teleported-other-coords", Map.of(
                    "player", targetPlayer.getName(),
                    "x", trim(x), "y", trim(y), "z", trim(z)
            ));
            return true;
        }

        if (args.length == 1) {
            Player target = plugin.getServer().getPlayer(args[0]);
            if (target == null) {
                MessageUtil.sendMessage(player, "tp.player-not-found", Map.of("player", args[0]));
                return true;
            }

            if (target.getUniqueId().equals(player.getUniqueId())) {
                Location snapped = snapToBlockCenter(player.getLocation());
                teleportRetainingRideStack(plugin, player, snapped);

                MessageUtil.sendMessage(player, "tp.teleported-self-center");
                return true;
            }

            Location dest = target.getLocation();
            teleportRetainingRideStack(plugin, player, dest);

            MessageUtil.sendMessage(player, "tp.teleported", Map.of("player", target.getName()));
            return true;
        }

        if (args.length == 2) {
            Player requester = plugin.getServer().getPlayer(args[0]);
            Player target = plugin.getServer().getPlayer(args[1]);

            if (requester == null) {
                MessageUtil.sendMessage(player, "tp.player-not-found", Map.of("player", args[0]));
                return true;
            }
            if (target == null) {
                MessageUtil.sendMessage(player, "tp.player-not-found", Map.of("player", args[1]));
                return true;
            }

            teleportRetainingRideStack(plugin, requester, target.getLocation());

            MessageUtil.sendMessage(player, "tp.teleported-other", Map.of(
                    "player", requester.getName(),
                    "target", target.getName()
            ));
            return true;
        }

        MessageUtil.sendMessage(player, "usage", Map.of("usage",
                "/tp <player>\n" +
                        "/tp <player1> <player2>\n" +
                        "/tp <x> <y> <z>\n" +
                        "/tp <player> <x> <y> <z>"));
        return true;
    }

    private static void teleportRetainingRideStack(EssCore plugin, Player player, Location dest) {
        Entity root = getTopVehicle(player);
        RideNode tree = captureRideTree(root);

        detachRideTree(tree);

        root.teleport(dest);

        Bukkit.getScheduler().runTask(plugin, () -> reattachRideTree(tree));
    }

    private static Entity getTopVehicle(Entity e) {
        Entity cur = e;
        while (cur.getVehicle() != null) {
            cur = cur.getVehicle();
        }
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
        for (RideNode child : node.passengers) {
            detachRideTree(child);
        }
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

    private static boolean isNumber(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    private static Location snapToBlockCenter(Location loc) {
        Location out = loc.clone();
        out.setX(loc.getBlockX() + 0.5);
        out.setZ(loc.getBlockZ() + 0.5);
        out.setY(loc.getY());
        return out;
    }

    private static String trim(double d) {
        if (d == (long) d) return String.valueOf((long) d);
        return String.valueOf(d);
    }
}
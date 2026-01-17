package org.tekkabyte.essCore.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TpHere implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("essentials.tphere")) {
            MessageUtil.sendMessage(player, "tphere.no-permission");
            return true;
        }

        if (args.length == 0) {
            MessageUtil.sendMessage(player, "usage", new HashMap<String, String>() {{
                put("usage", "/tphere <player>");
            }});
            return true;
        }

        EssCore plugin = EssCore.getInstance();

        Player target = plugin.getServer().getPlayer(args[0]);
        if (target == null) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", args[0]);
            MessageUtil.sendMessage(player, "tphere.player-not-found", placeholders);
            return true;
        }

        teleportRetainingRideStack(plugin, target, player.getLocation());

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", player.getName());
        MessageUtil.sendMessage(target, "tphere.teleported-msg", placeholders);
        placeholders.put("player", target.getName());
        MessageUtil.sendMessage(player, "tphere.teleported", placeholders);

        return true;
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

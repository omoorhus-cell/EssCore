package org.tekkabyte.essCore.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;
import org.tekkabyte.essCore.utils.WarmupTimer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Home implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("essentials.home")) {
            MessageUtil.sendMessage(player, "home.no-permission");
            return true;
        }

        EssCore plugin = EssCore.getInstance();
        List<String> homes = plugin.getDataManager().getHomes(player);

        if (homes.isEmpty()) {
            MessageUtil.sendMessage(player, "home.no-homes");
            return true;
        }

        String homeName = args.length > 0 ? args[0] : "home";

        Location home = plugin.getDataManager().getHome(player, homeName);
        if (home == null) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("home", homeName);
            MessageUtil.sendMessage(player, "home.home-not-found", placeholders);
            return true;
        }

        int delay = MessageUtil.getHomeDelay();

        if (delay > 0) {
            Map<String, String> ph = new HashMap<>();
            ph.put("time", String.valueOf(delay));
            MessageUtil.sendMessage(player, "home.home-delay", ph);

            WarmupTimer.start(
                    player,
                    delay,
                    "actionbar.home-countdown",
                    "actionbar.teleport-cancelled",
                    (p) -> {
                        teleportRetainingRideStack(plugin, p, home);

                        Map<String, String> placeholders = new HashMap<>();
                        placeholders.put("home", homeName);
                        MessageUtil.sendMessage(p, "home.teleported", placeholders);
                        MessageUtil.sendActionBar(p, "actionbar.teleport-done");
                    }
            );
            return true;
        }

        teleportRetainingRideStack(plugin, player, home);

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("home", homeName);
        MessageUtil.sendMessage(player, "home.teleported", placeholders);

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
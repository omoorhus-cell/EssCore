package org.tekkabyte.essCore.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;
import org.tekkabyte.essCore.utils.TeleportUtil;
import org.tekkabyte.essCore.utils.WarmupTimer;

import java.util.HashMap;
import java.util.Map;

public class Spawn implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("essentials.spawn")) {
            MessageUtil.sendMessage(player, "spawn.no-permission");
            return true;
        }

        EssCore plugin = EssCore.getInstance();

        Player target = (args.length > 0 && player.hasPermission("essentials.spawn.others"))
                ? plugin.getServer().getPlayer(args[0])
                : player;

        if (args.length > 0 && target == null) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", args[0]);
            MessageUtil.sendMessage(player, "spawn.player-not-found", placeholders);
            return true;
        }

        Location spawnLocation = plugin.getDataManager().getSpawn();

        if (spawnLocation == null) {
            MessageUtil.sendMessage(player, "spawn.not-set");
            return true;
        }

        int delay = MessageUtil.getSpawnDelay();

        if (delay > 0) {
            MessageUtil.sendMessage(target, "spawn.spawn-delay",
                    Map.of("time", String.valueOf(delay)));

            WarmupTimer.start(
                    target,
                    delay,
                    "actionbar.spawn-countdown",
                    "actionbar.teleport-cancelled",
                    (p) -> {
                        TeleportUtil.teleportRetainingRideStack(plugin, p, spawnLocation);
                        MessageUtil.sendMessage(p, "spawn.teleported");
                        MessageUtil.sendActionBar(p, "actionbar.teleport-done");
                    }
            );
            return true;
        }

        TeleportUtil.teleportRetainingRideStack(plugin, target, spawnLocation);

        if (args.length > 0) {
            MessageUtil.sendMessage(player, "spawn.teleported-other",
                    Map.of("player", target.getName()));
        } else {
            MessageUtil.sendMessage(player, "spawn.teleported");
        }

        return true;
    }
}
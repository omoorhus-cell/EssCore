package org.tekkabyte.essCore.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.HashMap;
import java.util.Map;

public class Fly implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("essentials.fly")) {
            MessageUtil.sendMessage(player, "fly.no-permission");
            return true;
        }

        EssCore plugin = EssCore.getInstance();

        if (args.length == 0) {
            plugin.getDataManager().toggleFlyMode(player);
            boolean isFlying = plugin.getDataManager().isInFlyMode(player);

            String messageKey = isFlying ? "fly.enabled" : "fly.disabled";
            MessageUtil.sendMessage(player, messageKey);
        } else {
            if (!player.hasPermission("essentials.fly.others")) {
                MessageUtil.sendMessage(player, "fly.no-permission");
                return true;
            }

            Player target = plugin.getServer().getPlayer(args[0]);
            if (target == null) {
                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("player", args[0]);
                MessageUtil.sendMessage(player, "fly.player-not-found", placeholders);
                return true;
            }

            plugin.getDataManager().toggleFlyMode(target);
            boolean isFlying = plugin.getDataManager().isInFlyMode(target);

            String messageKey = isFlying ? "fly.enabled-other" : "fly.disabled-other";
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", target.getName());
            MessageUtil.sendMessage(player, messageKey, placeholders);
        }

        return true;
    }
}
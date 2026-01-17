package org.tekkabyte.essCore.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.HashMap;
import java.util.Map;

public class Heal implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("essentials.heal")) {
            MessageUtil.sendMessage(player, "heal.no-permission");
            return true;
        }

        if (args.length == 0) {
            player.setHealth(player.getMaxHealth());
            player.setFoodLevel(20);
            MessageUtil.sendMessage(player, "heal.success");
        } else {
            if (!player.hasPermission("essentials.heal.others")) {
                MessageUtil.sendMessage(player, "heal.no-permission");
                return true;
            }

            Player target = EssCore.getInstance().getServer().getPlayer(args[0]);
            if (target == null) {
                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("player", args[0]);
                MessageUtil.sendMessage(player, "heal.player-not-found", placeholders);
                return true;
            }

            target.setHealth(target.getMaxHealth());
            target.setFoodLevel(20);

            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", target.getName());
            MessageUtil.sendMessage(player, "heal.success-other", placeholders);
        }

        return true;
    }
}
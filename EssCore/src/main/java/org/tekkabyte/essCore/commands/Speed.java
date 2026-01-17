package org.tekkabyte.essCore.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.HashMap;
import java.util.Map;

public class Speed implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("essentials.speed")) {
            MessageUtil.sendMessage(player, "speed.no-permission");
            return true;
        }

        if (args.length == 0) {
            MessageUtil.sendMessage(player, "usage", new HashMap<String, String>() {{
                put("usage", "/speed <1-10> [player]");
            }});
            return true;
        }

        try {
            int speed = Integer.parseInt(args[0]) + 1;

            if (speed < 1 || speed > 10) {
                MessageUtil.sendMessage(player, "speed.invalid-speed");
                return true;
            }

            float speedValue = speed / 10.0f;

            if (args.length == 1) {
                player.setWalkSpeed(speedValue);
                player.setFlySpeed(speedValue);

                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("speed", String.valueOf(speed));
                MessageUtil.sendMessage(player, "speed.success", placeholders);
            } else {
                if (!player.hasPermission("essentials.speed.others")) {
                    MessageUtil.sendMessage(player, "speed.no-permission");
                    return true;
                }

                Player target = EssCore.getInstance().getServer().getPlayer(args[1]);
                if (target == null) {
                    Map<String, String> placeholders = new HashMap<>();
                    placeholders.put("player", args[1]);
                    MessageUtil.sendMessage(player, "speed.player-not-found", placeholders);
                    return true;
                }

                target.setWalkSpeed(speedValue);
                target.setFlySpeed(speedValue);

                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("player", target.getName());
                placeholders.put("speed", String.valueOf(speed));
                MessageUtil.sendMessage(player, "speed.success-other", placeholders);
            }
        } catch (NumberFormatException e) {
            MessageUtil.sendMessage(player, "speed.invalid-speed");
        }

        return true;
    }
}
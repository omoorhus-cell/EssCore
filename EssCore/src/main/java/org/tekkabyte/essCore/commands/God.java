package org.tekkabyte.essCore.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.HashMap;
import java.util.Map;

public class God implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("essentials.god")) {
            MessageUtil.sendMessage(player, "god.no-permission");
            return true;
        }

        EssCore plugin = EssCore.getInstance();

        if (args.length == 0) {
            plugin.getDataManager().toggleGodMode(player);
            boolean isGod = plugin.getDataManager().isInGodMode(player);

            String messageKey = isGod ? "god.enabled" : "god.disabled";
            MessageUtil.sendMessage(player, messageKey);
        } else {
            if (!player.hasPermission("essentials.god.others")) {
                MessageUtil.sendMessage(player, "god.no-permission");
                return true;
            }

            Player target = plugin.getServer().getPlayer(args[0]);
            if (target == null) {
                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("player", args[0]);
                MessageUtil.sendMessage(player, "god.player-not-found", placeholders);
                return true;
            }

            plugin.getDataManager().toggleGodMode(target);
            boolean isGod = plugin.getDataManager().isInGodMode(target);

            String messageKey = isGod ? "god.enabled-other" : "god.disabled-other";
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", target.getName());
            MessageUtil.sendMessage(player, messageKey, placeholders);
        }

        return true;
    }
}

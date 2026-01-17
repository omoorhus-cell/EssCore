package org.tekkabyte.essCore.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.data.DataManager;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.HashMap;
import java.util.Map;

public class Tpa implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("essentials.tpa")) {
            MessageUtil.sendMessage(player, "tpa.no-permission");
            return true;
        }

        if (args.length == 0) {
            MessageUtil.sendMessage(player, "usage", new HashMap<String, String>() {{
                put("usage", "/tpa <player>");
            }});
            return true;
        }

        EssCore plugin = EssCore.getInstance();

        Player target = plugin.getServer().getPlayer(args[0]);
        if (target == null) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", args[0]);
            MessageUtil.sendMessage(player, "tpa.player-not-found", placeholders);
            return true;
        }

        if (player.equals(target)) {
            MessageUtil.sendMessage(player, "tpa.cannot-request-self");
            return true;
        }

        plugin.getDataManager().addTpaRequest(player.getUniqueId(), target.getUniqueId(), false);

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("player", target.getName());
        MessageUtil.sendMessage(player, "tpa.request-sent", placeholders);

        placeholders.put("player", player.getName());
        MessageUtil.sendMessage(target, "tpa.request-received", placeholders);

        MessageUtil.sendActionBar(player, "actionbar.request-sent");

        long timeoutMillis = MessageUtil.getTpaTimeout();
        long ticks = Math.max(1L, timeoutMillis / 50L);

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (plugin.getDataManager().hasTpaRequest(target.getUniqueId())) {
                DataManager.TeleportRequest request = plugin.getDataManager().getTpaRequest(target.getUniqueId());
                if (request != null && request.requester.equals(player.getUniqueId()) && request.isExpired(timeoutMillis)) {
                    plugin.getDataManager().removeTpaRequest(target.getUniqueId());
                    Map<String, String> expire = new HashMap<>();
                    expire.put("player", target.getName());
                    MessageUtil.sendMessage(player, "tpa.request-timeout", expire);
                }
            }
        }, ticks);

        return true;
    }
}
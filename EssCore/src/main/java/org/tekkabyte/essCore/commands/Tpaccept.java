package org.tekkabyte.essCore.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.data.DataManager;
import org.tekkabyte.essCore.utils.MessageUtil;
import org.tekkabyte.essCore.utils.TeleportUtil;
import org.tekkabyte.essCore.utils.WarmupTimer;

import java.util.HashMap;
import java.util.Map;

public class Tpaccept implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("essentials.tpaccept")) {
            MessageUtil.sendMessage(player, "tpaccept.no-permission");
            return true;
        }

        EssCore plugin = EssCore.getInstance();
        DataManager data = plugin.getDataManager();

        if (!data.hasTpaRequest(player.getUniqueId())) {
            MessageUtil.sendMessage(player, "tpaccept.no-pending-request");
            return true;
        }

        DataManager.TeleportRequest request = data.getTpaRequest(player.getUniqueId());
        if (request == null) {
            MessageUtil.sendMessage(player, "tpaccept.no-pending-request");
            return true;
        }

        Player requester = plugin.getServer().getPlayer(request.requester);
        if (requester == null) {
            data.removeTpaRequest(player.getUniqueId());
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("player", "Unknown");
            MessageUtil.sendMessage(player, "tpaccept.request-not-found", placeholders);
            return true;
        }
        final Player teleporter;
        final Location destination;
        final int delay;
        final String countdownKey;

        if (request.tpaHere) {
            teleporter = player;
            destination = requester.getLocation();
            delay = MessageUtil.getTpaHereDelay();
            countdownKey = "actionbar.tpahere-countdown";
        } else {
            teleporter = requester;
            destination = player.getLocation();
            delay = MessageUtil.getTpaDelay();
            countdownKey = "actionbar.tpa-countdown";
        }

        data.removeTpaRequest(player.getUniqueId());

        MessageUtil.sendMessage(player, "tpaccept.accepted");

        WarmupTimer.start(
                teleporter,
                delay,
                countdownKey,
                "actionbar.teleport-cancelled",
                (p) -> TeleportUtil.teleportRetainingRideStack(plugin, p, destination)
        );

        MessageUtil.sendMessage(requester, "tpaccept.teleported");
        return true;
    }
}
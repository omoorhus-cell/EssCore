package org.tekkabyte.essCore.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

public class SetSpawn implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("essentials.setspawn")) {
            MessageUtil.sendMessage(player, "setspawn.no-permission");
            return true;
        }

        Location loc = player.getLocation().clone();
        EssCore.getInstance().getDataManager().setSpawn(loc);

        MessageUtil.sendMessage(player, "setspawn.success");
        return true;
    }
}
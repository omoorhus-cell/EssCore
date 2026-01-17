package org.tekkabyte.essCore.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

public class Reload implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!sender.hasPermission("essentials.reload")) {
            MessageUtil.sendMessage(sender, "reload.no-permission");
            return true;
        }

        EssCore plugin = EssCore.getInstance();

        plugin.reloadConfig();

        MessageUtil.sendMessage(sender, "reload.success");
        return true;
    }
}

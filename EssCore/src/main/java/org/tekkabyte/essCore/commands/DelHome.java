package org.tekkabyte.essCore.commands;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.HashMap;
import java.util.Map;

public class DelHome implements CommandExecutor {

    private static final String PERM = "essentials.delhome";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission(PERM)) {
            MessageUtil.sendMessage(player, "delhome.no-permission");
            return true;
        }

        String homeName = args.length > 0 ? args[0] : "home";

        EssCore plugin = EssCore.getInstance();
        Location home = plugin.getDataManager().getHome(player, homeName);

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("home", homeName);

        if (home == null) {
            MessageUtil.sendMessage(player, "delhome.not-found", placeholders);
            return true;
        }

        plugin.getDataManager().deleteHome(player, homeName);
        MessageUtil.sendMessage(player, "delhome.success", placeholders);
        return true;
    }
}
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

public class SetHome implements CommandExecutor {

    private static final String PERM_USE = "essentials.sethome";
    private static final String PERM_UNLIMITED = "essentials.homes.unlimited";
    private static final String PERM_PREFIX = "essentials.homes.";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission(PERM_USE)) {
            MessageUtil.sendMessage(player, "sethome.no-permission");
            return true;
        }

        EssCore plugin = EssCore.getInstance();
        String homeName = args.length > 0 ? args[0] : "home";

        int homeCount = plugin.getDataManager().getHomeCount(player);
        int maxHomes = getMaxHomesFor(player);

        Location existing = plugin.getDataManager().getHome(player, homeName);

        if (existing == null && maxHomes != -1 && homeCount >= maxHomes) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("max", String.valueOf(maxHomes));
            MessageUtil.sendMessage(player, "sethome.limit-reached", placeholders);
            return true;
        }

        plugin.getDataManager().setHome(player, homeName, player.getLocation());

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("home", homeName);

        if (existing != null) {
            MessageUtil.sendMessage(player, "sethome.home-already-exists", placeholders);
        } else {
            MessageUtil.sendMessage(player, "sethome.success", placeholders);
        }

        return true;
    }

    private int getMaxHomesFor(Player player) {
        if (player.hasPermission(PERM_UNLIMITED)) return -1;

        int best = MessageUtil.getMaxHomes();

        for (int i = 1; i <= 100; i++) {
            if (player.hasPermission(PERM_PREFIX + i)) {
                if (i > best) best = i;
            }
        }

        return best;
    }
}
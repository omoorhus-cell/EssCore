package org.tekkabyte.essCore.commands;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.Map;

public class Bal implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        EssCore plugin = EssCore.getInstance();
        if (plugin.getEconomyHook() == null || !plugin.getEconomyHook().isReady()) {
            MessageUtil.sendMessage(sender, "bal.vault-missing");
            return true;
        }
        Economy eco = plugin.getEconomyHook().getEconomy();

        if (args.length == 0) {
            if (!(sender instanceof Player p)) {
                MessageUtil.sendMessage(sender, "player-only");
                return true;
            }
            if (!p.hasPermission("essentials.bal")) {
                MessageUtil.sendMessage(p, "bal.no-permission");
                return true;
            }
            double bal = eco.getBalance(p);
            MessageUtil.sendMessage(p, "bal.self", Map.of("bal", format(bal)));
            return true;
        }

        if (!sender.hasPermission("essentials.bal.others")) {
            MessageUtil.sendMessage(sender, "bal.no-permission");
            return true;
        }

        Player target = plugin.getServer().getPlayer(args[0]);
        if (target == null) {
            MessageUtil.sendMessage(sender, "bal.player-not-found", Map.of("player", args[0]));
            return true;
        }

        double bal = eco.getBalance(target);
        MessageUtil.sendMessage(sender, "bal.other", Map.of("player", target.getName(), "bal", format(bal)));
        return true;
    }

    private static String format(double d) {
        if (d == (long) d) return String.valueOf((long) d);
        return String.format(java.util.Locale.US, "%.2f", d);
    }
}
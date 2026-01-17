package org.tekkabyte.essCore.commands;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.Locale;
import java.util.Map;

public class Eco implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!sender.hasPermission("essentials.eco")) {
            MessageUtil.sendMessage(sender, "eco.no-permission");
            return true;
        }

        EssCore plugin = EssCore.getInstance();
        if (plugin.getEconomyHook() == null || !plugin.getEconomyHook().isReady()) {
            MessageUtil.sendMessage(sender, "eco.vault-missing");
            return true;
        }
        Economy eco = plugin.getEconomyHook().getEconomy();

        if (args.length != 3) {
            MessageUtil.sendMessage(sender, "eco.usage");
            return true;
        }

        String mode = args[0].toLowerCase(Locale.ROOT);
        Player target = plugin.getServer().getPlayer(args[1]);
        if (target == null) {
            MessageUtil.sendMessage(sender, "eco.player-not-found", Map.of("player", args[1]));
            return true;
        }

        Double amount = parseAmount(args[2]);
        if (amount == null || amount < 0) {
            MessageUtil.sendMessage(sender, "eco.invalid-amount");
            return true;
        }

        switch (mode) {
            case "give" -> {
                EconomyResponse r = eco.depositPlayer(target, amount);
                if (!r.transactionSuccess()) {
                    sender.sendMessage("§cEconomy error: " + r.errorMessage);
                    return true;
                }
                MessageUtil.sendMessage(sender, "eco.success-give",
                        Map.of("player", target.getName(), "amount", fmt(amount)));
            }
            case "take" -> {
                EconomyResponse r = eco.withdrawPlayer(target, amount);
                if (!r.transactionSuccess()) {
                    sender.sendMessage("§cEconomy error: " + r.errorMessage);
                    return true;
                }
                MessageUtil.sendMessage(sender, "eco.success-take",
                        Map.of("player", target.getName(), "amount", fmt(amount)));
            }
            case "set" -> {
                double cur = eco.getBalance(target);
                EconomyResponse r;
                if (amount > cur) r = eco.depositPlayer(target, amount - cur);
                else r = eco.withdrawPlayer(target, cur - amount);

                if (!r.transactionSuccess()) {
                    sender.sendMessage("§cEconomy error: " + r.errorMessage);
                    return true;
                }
                MessageUtil.sendMessage(sender, "eco.success-set",
                        Map.of("player", target.getName(), "amount", fmt(amount)));
            }
            default -> MessageUtil.sendMessage(sender, "eco.usage");
        }

        return true;
    }

    private static Double parseAmount(String s) {
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static String fmt(double d) {
        if (d == (long) d) return String.valueOf((long) d);
        return String.format(Locale.US, "%.2f", d);
    }
}
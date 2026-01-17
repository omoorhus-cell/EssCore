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

public class Pay implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("essentials.pay")) {
            MessageUtil.sendMessage(player, "pay.no-permission");
            return true;
        }

        EssCore plugin = EssCore.getInstance();
        if (plugin.getEconomyHook() == null || !plugin.getEconomyHook().isReady()) {
            MessageUtil.sendMessage(player, "pay.vault-missing");
            return true;
        }
        Economy eco = plugin.getEconomyHook().getEconomy();

        if (args.length != 2) {
            MessageUtil.sendMessage(player, "usage", Map.of("usage", "/pay <player> <amount>"));
            return true;
        }

        Player target = plugin.getServer().getPlayer(args[0]);
        if (target == null) {
            MessageUtil.sendMessage(player, "pay.player-not-found", Map.of("player", args[0]));
            return true;
        }

        if (target.getUniqueId().equals(player.getUniqueId())) {
            MessageUtil.sendMessage(player, "pay.cannot-pay-self");
            return true;
        }

        Double amount = parseAmount(args[1]);
        if (amount == null || amount <= 0) {
            MessageUtil.sendMessage(player, "pay.invalid-amount");
            return true;
        }

        double balance = eco.getBalance(player);
        if (balance < amount) {
            MessageUtil.sendMessage(player, "pay.not-enough", Map.of(
                    "amount", fmt(amount),
                    "bal", fmt(balance)
            ));
            return true;
        }

        EconomyResponse w = eco.withdrawPlayer(player, amount);
        if (!w.transactionSuccess()) {
            player.sendMessage("§cEconomy error: " + w.errorMessage);
            return true;
        }

        EconomyResponse d = eco.depositPlayer(target, amount);
        if (!d.transactionSuccess()) {
            eco.depositPlayer(player, amount);
            player.sendMessage("§cEconomy error: " + d.errorMessage);
            return true;
        }

        MessageUtil.sendMessage(player, "pay.sent", Map.of(
                "player", target.getName(),
                "amount", fmt(amount)
        ));

        MessageUtil.sendMessage(target, "pay.received", Map.of(
                "player", player.getName(),
                "amount", fmt(amount)
        ));

        return true;
    }

    private static Double parseAmount(String s) {
        try {
            double v = Double.parseDouble(s);
            if (Double.isNaN(v) || Double.isInfinite(v)) return null;
            return Math.round(v * 100.0) / 100.0;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static String fmt(double d) {
        if (d == (long) d) return String.valueOf((long) d);
        return String.format(Locale.US, "%.2f", d);
    }
}
package org.tekkabyte.essCore.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.Map;

public class Nick implements CommandExecutor {

    private static final int MAX_LEN = 24;

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        EssCore plugin = EssCore.getInstance();

        if (args.length == 0) {
            MessageUtil.sendMessage(sender, "nick.usage");
            return true;
        }

        if (args.length == 1) {
            if (!(sender instanceof Player player)) {
                MessageUtil.sendMessage(sender, "player-only");
                return true;
            }
            if (!player.hasPermission("essentials.nick")) {
                MessageUtil.sendMessage(player, "nick.no-permission");
                return true;
            }

            String in = args[0];
            if (isReset(in)) {
                plugin.getDataManager().setNick(player, null);
                applyNick(player, null);
                MessageUtil.sendMessage(player, "nick.reset");
                return true;
            }

            String nick = sanitize(in);
            if (nick.length() > MAX_LEN) {
                MessageUtil.sendMessage(player, "nick.too-long", Map.of("max", String.valueOf(MAX_LEN)));
                return true;
            }

            plugin.getDataManager().setNick(player, nick);
            applyNick(player, nick);
            MessageUtil.sendMessage(player, "nick.set", Map.of("nick", nick));
            return true;
        }

        if (args.length >= 2) {
            if (!sender.hasPermission("essentials.nick.others")) {
                MessageUtil.sendMessage(sender, "nick.no-permission");
                return true;
            }

            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                MessageUtil.sendMessage(sender, "nick.player-not-found", Map.of("player", args[0]));
                return true;
            }

            String in = args[1];
            if (isReset(in)) {
                plugin.getDataManager().setNick(target, null);
                applyNick(target, null);
                MessageUtil.sendMessage(sender, "nick.reset-other", Map.of("player", target.getName()));
                return true;
            }

            String nick = sanitize(in);
            if (nick.length() > MAX_LEN) {
                MessageUtil.sendMessage(sender, "nick.too-long", Map.of("max", String.valueOf(MAX_LEN)));
                return true;
            }

            plugin.getDataManager().setNick(target, nick);
            applyNick(target, nick);

            MessageUtil.sendMessage(sender, "nick.set-other", Map.of("player", target.getName(), "nick", nick));
            MessageUtil.sendMessage(target, "nick.set", Map.of("nick", nick));
            return true;
        }

        MessageUtil.sendMessage(sender, "nick.usage");
        return true;
    }

    public static void applyNick(Player player, String nick) {
        if (nick == null || nick.isBlank()) {
            player.setDisplayName(player.getName());
            player.setPlayerListName(player.getName());
            player.setCustomName(null);
            player.setCustomNameVisible(false);
            return;
        }

        String colored = ChatColor.translateAlternateColorCodes('&', nick);

        player.setDisplayName(colored);
        player.setPlayerListName(colored);
        player.setCustomName(colored);
        player.setCustomNameVisible(false);
    }


    private static boolean isReset(String s) {
        String t = s.toLowerCase();
        return t.equals("reset") || t.equals("off") || t.equals("clear");
    }

    private static String sanitize(String s) {
        // basic trim; you can add stricter filtering if you want
        return s.trim();
    }
}
package org.tekkabyte.essCore.commands;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.Locale;
import java.util.Map;

public class ChatColor implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("essentials.chatcolor")) {
            MessageUtil.sendMessage(player, "chatcolor.no-permission");
            return true;
        }

        if (args.length != 1) {
            MessageUtil.sendMessage(player, "chatcolor.usage");
            return true;
        }

        String in = args[0].toLowerCase(Locale.ROOT);
        EssCore plugin = EssCore.getInstance();

        if (in.equals("reset") || in.equals("off") || in.equals("clear")) {
            plugin.getDataManager().setChatColor(player, null);
            MessageUtil.sendMessage(player, "chatcolor.reset");
            return true;
        }

        String code = parseColorCode(in);
        if (code == null) {
            MessageUtil.sendMessage(player, "chatcolor.invalid");
            return true;
        }

        plugin.getDataManager().setChatColor(player, code);
        MessageUtil.sendMessage(player, "chatcolor.set", Map.of("color", "&" + code));
        return true;
    }

    private String parseColorCode(String in) {
        if (in.length() == 1 && isColorChar(in.charAt(0))) return in;
        if (in.length() == 2 && in.charAt(0) == '&' && isColorChar(in.charAt(1))) return String.valueOf(in.charAt(1));

        return switch (in) {
            case "black" -> "0";
            case "dark_blue" , "darkblue" -> "1";
            case "dark_green", "darkgreen" -> "2";
            case "dark_aqua", "darkaqua" -> "3";
            case "dark_red", "darkred" -> "4";
            case "dark_purple", "darkpurple", "purple" -> "5";
            case "gold", "orange" -> "6";
            case "gray", "grey" -> "7";
            case "dark_gray", "darkgrey", "darkgray" -> "8";
            case "blue" -> "9";
            case "green" -> "a";
            case "aqua", "cyan" -> "b";
            case "red" -> "c";
            case "light_purple", "pink" -> "d";
            case "yellow" -> "e";
            case "white" -> "f";
            default -> null;
        };
    }

    private boolean isColorChar(char c) {
        c = Character.toLowerCase(c);
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f');
    }
}
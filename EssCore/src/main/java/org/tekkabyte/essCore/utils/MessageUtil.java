package org.tekkabyte.essCore.utils;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;

import java.util.Map;

public class MessageUtil {


    public static String getMessage(String key) {
        FileConfiguration config = EssCore.getInstance().getConfig();
        String message = config.getString("messages." + key, "");
        return colorize(applyPrefix(message));
    }

    public static String getMessage(String key, Map<String, String> placeholders) {
        String message = getMessage(key);
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        return message;
    }

    public static void sendMessage(CommandSender sender, String key) {
        sender.sendMessage(getMessage(key));
    }

    public static void sendMessage(CommandSender sender, String key, Map<String, String> placeholders) {
        sender.sendMessage(getMessage(key, placeholders));
    }


    public static void sendActionBar(Player player, String key) {
        sendActionBar(player, key, null);
    }

    public static void sendActionBar(Player player, String key, Map<String, String> placeholders) {
        String msg = getRawMessage(key, placeholders);
        if (msg == null || msg.isEmpty()) return;

        player.spigot().sendMessage(
                ChatMessageType.ACTION_BAR,
                TextComponent.fromLegacyText(colorize(msg))
        );
    }

    private static String getRawMessage(String key, Map<String, String> placeholders) {
        FileConfiguration config = EssCore.getInstance().getConfig();
        String message = config.getString("messages." + key, "");
        if (message == null) message = "";

        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        return message;
    }

    private static String applyPrefix(String message) {
        if (message == null || message.isEmpty()) return message;

        FileConfiguration config = EssCore.getInstance().getConfig();
        String prefix = config.getString("messages.prefix", "");
        if (prefix == null || prefix.isEmpty()) return message;

        return prefix + message;
    }

    public static String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }


    public static int getMaxHomes() {
        return EssCore.getInstance().getConfig().getInt("settings.max-homes", 3);
    }

    public static long getTpaTimeout() {
        return EssCore.getInstance().getConfig().getInt("settings.tpa-request-timeout", 60) * 1000L;
    }

    public static int getSpawnDelay() {
        return EssCore.getInstance().getConfig().getInt("settings.spawn-delay", 3);
    }

    public static int getHomeDelay() {
        return EssCore.getInstance().getConfig().getInt("settings.home-delay", 3);
    }

    public static int getTpaDelay() {
        return EssCore.getInstance().getConfig().getInt("settings.tpa-delay", 3);
    }

    public static int getTpaHereDelay() {
        return EssCore.getInstance().getConfig().getInt("settings.tpahere-delay", 3);
    }
}
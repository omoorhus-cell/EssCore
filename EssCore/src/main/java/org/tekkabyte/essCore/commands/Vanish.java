package org.tekkabyte.essCore.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Vanish implements CommandExecutor {

    private static final Map<UUID, BukkitTask> ACTIONBARS = new HashMap<>();
    private static final String SEE_PERM = "essentials.vanish.see";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        EssCore plugin = EssCore.getInstance();

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                MessageUtil.sendMessage(sender, "player-only");
                return true;
            }
            if (!player.hasPermission("essentials.vanish")) {
                MessageUtil.sendMessage(player, "vanish.no-permission");
                return true;
            }

            boolean now = !plugin.getDataManager().isVanished(player);
            setVanish(plugin, player, now);

            if (now) {
                Bukkit.broadcastMessage(rawMessage("vanish.fake-quit", Map.of("player", player.getName())));
                MessageUtil.sendMessage(player, "vanish.enabled");
            } else {
                Bukkit.broadcastMessage(rawMessage("vanish.fake-join", Map.of("player", player.getName())));
                MessageUtil.sendMessage(player, "vanish.disabled");
            }
            return true;
        }

        if (!sender.hasPermission("essentials.vanish.others")) {
            MessageUtil.sendMessage(sender, "vanish.no-permission");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            MessageUtil.sendMessage(sender, "vanish.player-not-found", Map.of("player", args[0]));
            return true;
        }

        boolean now = !plugin.getDataManager().isVanished(target);
        setVanish(plugin, target, now);

        if (now) {
            Bukkit.broadcastMessage(rawMessage("vanish.fake-quit", Map.of("player", target.getName())));
            MessageUtil.sendMessage(sender, "vanish.enabled-other", Map.of("player", target.getName()));
            MessageUtil.sendMessage(target, "vanish.enabled");
        } else {
            Bukkit.broadcastMessage(rawMessage("vanish.fake-join", Map.of("player", target.getName())));
            MessageUtil.sendMessage(sender, "vanish.disabled-other", Map.of("player", target.getName()));
            MessageUtil.sendMessage(target, "vanish.disabled");
        }

        return true;
    }

    public static void setVanish(EssCore plugin, Player target, boolean vanished) {
        plugin.getDataManager().setVanished(target, vanished);

        target.setCollidable(!vanished);
        target.setCanPickupItems(!vanished);

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (viewer.getUniqueId().equals(target.getUniqueId())) continue;

            boolean canSeeVanished = viewer.hasPermission(SEE_PERM);

            if (vanished) {
                if (canSeeVanished) {
                    viewer.showPlayer(plugin, target);
                } else {
                    viewer.hidePlayer(plugin, target);
                }
            } else {
                viewer.showPlayer(plugin, target);
            }
        }

        if (vanished) startActionbar(plugin, target);
        else stopActionbar(target);
    }

    public static void startActionbar(EssCore plugin, Player player) {
        stopActionbar(player);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline()) {
                stopActionbar(player);
                return;
            }
            if (!plugin.getDataManager().isVanished(player)) {
                stopActionbar(player);
                return;
            }
            MessageUtil.sendActionBar(player, "actionbar.vanish-status");
        }, 0L, 40L);

        ACTIONBARS.put(player.getUniqueId(), task);
    }

    public static void stopActionbar(Player player) {
        BukkitTask t = ACTIONBARS.remove(player.getUniqueId());
        if (t != null) t.cancel();
    }

    private static String rawMessage(String key, Map<String, String> placeholders) {
        String msg = EssCore.getInstance().getConfig().getString("messages." + key, "");
        if (msg == null) msg = "";

        if (placeholders != null) {
            for (var e : placeholders.entrySet()) {
                msg = msg.replace("{" + e.getKey() + "}", e.getValue());
            }
        }
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
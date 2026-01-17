package org.tekkabyte.essCore.commands;

import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.tekkabyte.essCore.EssCore;
import org.tekkabyte.essCore.utils.MessageUtil;

import java.util.Map;

public class Gamemode implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            MessageUtil.sendMessage(sender, "player-only");
            return true;
        }

        Player player = (Player) sender;
        String cmd = command.getName().toLowerCase();

        if (cmd.equals("gmc")) {
            return handle(player, args, "gmc", GameMode.CREATIVE);
        }

        if (cmd.equals("gms")) {
            return handle(player, args, "gms", GameMode.SURVIVAL);
        }

        if (cmd.equals("gmsp")) {
            return handle(player, args, "gmsp", GameMode.SPECTATOR);
        }

        if (cmd.equals("gma")) {
            return handle(player, args, "gma", GameMode.ADVENTURE);
        }

        MessageUtil.sendMessage(player, "usage", Map.of("usage", "/" + label + " [player]"));
        return true;
    }

    private boolean handle(Player sender, String[] args, String key, GameMode mode) {
        if (!sender.hasPermission("essentials." + key)) {
            MessageUtil.sendMessage(sender, key + ".no-permission");
            return true;
        }

        if (args.length == 0) {
            sender.setGameMode(mode);
            MessageUtil.sendMessage(sender, key + ".success");
            return true;
        }

        if (!sender.hasPermission("essentials." + key + ".others")) {
            MessageUtil.sendMessage(sender, key + ".no-permission");
            return true;
        }

        Player target = EssCore.getInstance().getServer().getPlayer(args[0]);
        if (target == null) {
            MessageUtil.sendMessage(sender, key + ".player-not-found", Map.of("player", args[0]));
            return true;
        }

        target.setGameMode(mode);

        MessageUtil.sendMessage(sender, key + ".success-other", Map.of("player", target.getName()));

        return true;
    }
}
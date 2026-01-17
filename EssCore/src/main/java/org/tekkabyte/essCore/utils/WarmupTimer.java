package org.tekkabyte.essCore.utils;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.tekkabyte.essCore.EssCore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public final class WarmupTimer {

    private WarmupTimer() {}

    private static final Map<UUID, Warmup> warmups = new HashMap<>();
    private static final AtomicLong IDS = new AtomicLong(0);

    public static boolean hasWarmup(Player player) {
        return warmups.containsKey(player.getUniqueId());
    }

    public static void cancel(Player player) {
        Warmup w = warmups.remove(player.getUniqueId());
        if (w != null) {
            if (w.task != null) w.task.cancel();
            if (w.cancelActionbarKey != null && !w.cancelActionbarKey.isEmpty()) {
                MessageUtil.sendActionBar(player, w.cancelActionbarKey);
            }
        }
    }

    public static void clear(Player player) {
        Warmup w = warmups.remove(player.getUniqueId());
        if (w != null && w.task != null) w.task.cancel();
    }

    public static void start(Player player,
                             int seconds,
                             String countdownActionbarKey,
                             String cancelActionbarKey,
                             Consumer<Player> onComplete) {

        cancel(player);

        if (seconds <= 0) {
            onComplete.accept(player);
            return;
        }

        final UUID uuid = player.getUniqueId();
        final long id = IDS.incrementAndGet();

        Warmup warmup = new Warmup();
        warmup.id = id;
        warmup.startLocation = player.getLocation().clone();
        warmup.cancelActionbarKey = cancelActionbarKey;
        warmup.remainingSeconds = seconds;

        warmups.put(uuid, warmup);

        MessageUtil.sendActionBar(player, countdownActionbarKey, Map.of("time", String.valueOf(seconds)));

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(EssCore.getInstance(), () -> {
            Player p = Bukkit.getPlayer(uuid);
            if (p == null || !p.isOnline()) {
                Warmup removed = warmups.remove(uuid);
                if (removed != null && removed.task != null) removed.task.cancel();
                return;
            }

            Warmup current = warmups.get(uuid);

            if (current == null || current.id != id) {
                BukkitTask t = warmup.task;
                if (t != null) t.cancel();
                return;
            }

            current.remainingSeconds--;

            if (current.remainingSeconds <= 0) {
                warmups.remove(uuid);
                BukkitTask t = current.task;
                if (t != null) t.cancel();

                try {
                    onComplete.accept(p);
                } catch (Throwable t2) {
                    t2.printStackTrace();
                }
                return;
            }

            MessageUtil.sendActionBar(p, countdownActionbarKey,
                    Map.of("time", String.valueOf(current.remainingSeconds)));

        }, 20L, 20L);

        warmup.task = task;
    }

    public static void cancelIfMoved(Player player) {
        Warmup w = warmups.get(player.getUniqueId());
        if (w == null) return;

        Location now = player.getLocation();
        Location start = w.startLocation;

        if (now.getWorld() == null || start.getWorld() == null) return;

        boolean moved =
                !now.getWorld().equals(start.getWorld())
                        || now.getBlockX() != start.getBlockX()
                        || now.getBlockY() != start.getBlockY()
                        || now.getBlockZ() != start.getBlockZ();

        if (moved) cancel(player);
    }

    private static final class Warmup {
        long id;
        Location startLocation;
        String cancelActionbarKey;
        int remainingSeconds;
        BukkitTask task;
    }
}
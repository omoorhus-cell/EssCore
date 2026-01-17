package org.tekkabyte.essCore.utils;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;

import java.util.Locale;

public final class WorldGuardRegionUtil {

    private WorldGuardRegionUtil() {}

    public static boolean isInRegion(Location loc, String regionId) {
        if (loc == null || loc.getWorld() == null) return false;
        if (regionId == null || regionId.isBlank()) return false;

        Plugin wgPlugin = Bukkit.getPluginManager().getPlugin("WorldGuard");
        if (wgPlugin == null) return false;

        try {
            Class<?> wgClass = Class.forName("com.sk89q.worldguard.WorldGuard");
            Object wg = wgClass.getMethod("getInstance").invoke(null);
            Object platform = wgClass.getMethod("getPlatform").invoke(wg);
            Object regionContainer = platform.getClass().getMethod("getRegionContainer").invoke(platform);
            Object query = regionContainer.getClass().getMethod("createQuery").invoke(regionContainer);

            Class<?> bukkitAdapter = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter");
            Object weLoc = bukkitAdapter.getMethod("adapt", Location.class).invoke(null, loc);

            Object applicable = query.getClass()
                    .getMethod("getApplicableRegions", weLoc.getClass())
                    .invoke(query, weLoc);

            Object regionsSet = applicable.getClass().getMethod("getRegions").invoke(applicable);

            for (Object region : (Iterable<?>) regionsSet) {
                String id = (String) region.getClass().getMethod("getId").invoke(region);
                if (id != null && id.toLowerCase(Locale.ROOT).equals(regionId.toLowerCase(Locale.ROOT))) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }

        return false;
    }
}
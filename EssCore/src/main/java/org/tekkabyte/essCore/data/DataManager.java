package org.tekkabyte.essCore.data;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.tekkabyte.essCore.EssCore;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DataManager {

    private final EssCore plugin;
    private final File dataFile;
    private FileConfiguration data;
    private final Map<UUID, TeleportRequest> tpaRequests = new HashMap<>();
    private final Map<UUID, Long> godMode = new HashMap<>();
    private final Map<UUID, Boolean> flyMode = new HashMap<>();

    public DataManager(EssCore plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
        loadData();
    }

    private final Map<UUID, Boolean> vanished = new HashMap<>();

    public void setVanished(Player player, boolean value) {
        if (value) vanished.put(player.getUniqueId(), true);
        else vanished.remove(player.getUniqueId());
    }

    public boolean isVanished(Player player) {
        return vanished.containsKey(player.getUniqueId());
    }

    public Location getSpawn() {
        String worldName = data.getString("spawn-world");
        if (worldName == null || worldName.isEmpty()) return null;

        return getSpawn(worldName);
    }

    public void clearVanished(Player player) {
        vanished.remove(player.getUniqueId());
    }

    private void loadData() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Could not create data file!");
            }
        }

        data = YamlConfiguration.loadConfiguration(dataFile);
    }
    public void setNick(Player player, String nick) {
        String key = "nicknames." + player.getUniqueId();
        if (nick == null || nick.isBlank()) data.set(key, null);
        else data.set(key, nick);
        save();
    }

    public String getNick(Player player) {
        return data.getString("nicknames." + player.getUniqueId(), null);
    }

    public void setChatColor(Player player, String code) {
        String key = "chatcolor." + player.getUniqueId();
        if (code == null || code.isBlank()) data.set(key, null);
        else data.set(key, code.toLowerCase());
        save();
    }

    public String getChatColor(Player player) {
        return data.getString("chatcolor." + player.getUniqueId(), null);
    }

    public void setSpawn(Location location) {
        if (location == null || location.getWorld() == null) return;

        String worldName = location.getWorld().getName();
        String key = "spawns." + worldName;

        data.set(key + ".world", worldName);
        data.set(key + ".x", location.getX());
        data.set(key + ".y", location.getY());
        data.set(key + ".z", location.getZ());
        data.set(key + ".yaw", location.getYaw());
        data.set(key + ".pitch", location.getPitch());
        data.set("spawn-world", worldName);

        save();
    }

    public Location getSpawn(String worldName) {
        String key = "spawns." + worldName;

        String w = data.getString(key + ".world");
        if (w == null) return null;

        org.bukkit.World world = org.bukkit.Bukkit.getWorld(w);
        if (world == null) return null;

        double x = data.getDouble(key + ".x");
        double y = data.getDouble(key + ".y");
        double z = data.getDouble(key + ".z");
        float yaw = (float) data.getDouble(key + ".yaw");
        float pitch = (float) data.getDouble(key + ".pitch");

        return new Location(world, x, y, z, yaw, pitch);
    }

    public void save() {
        try {
            data.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save data file!");
        }
    }

    public void setHome(Player player, String homeName, Location location) {
        String key = "homes." + player.getUniqueId() + "." + homeName;
        data.set(key + ".world", location.getWorld().getName());
        data.set(key + ".x", location.getX());
        data.set(key + ".y", location.getY());
        data.set(key + ".z", location.getZ());
        data.set(key + ".yaw", location.getYaw());
        data.set(key + ".pitch", location.getPitch());
        save();
    }

    public Location getHome(Player player, String homeName) {
        String key = "homes." + player.getUniqueId() + "." + homeName;
        if (!data.contains(key)) {
            return null;
        }

        String world = data.getString(key + ".world");
        double x = data.getDouble(key + ".x");
        double y = data.getDouble(key + ".y");
        double z = data.getDouble(key + ".z");
        float yaw = (float) data.getDouble(key + ".yaw");
        float pitch = (float) data.getDouble(key + ".pitch");

        org.bukkit.World w = plugin.getServer().getWorld(world);
        if (w == null) return null;

        return new Location(w, x, y, z, yaw, pitch);
    }

    public List<String> getHomes(Player player) {
        String key = "homes." + player.getUniqueId();
        if (!data.contains(key)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(data.getConfigurationSection(key).getKeys(false));
    }

    public int getHomeCount(Player player) {
        return getHomes(player).size();
    }

    public void deleteHome(Player player, String homeName) {
        String key = "homes." + player.getUniqueId() + "." + homeName;
        data.set(key, null);
        save();
    }

    public void addTpaRequest(UUID requester, UUID target, boolean tpaHere) {
        tpaRequests.put(target, new TeleportRequest(requester, target, tpaHere, System.currentTimeMillis()));
    }

    public TeleportRequest getTpaRequest(UUID player) {
        return tpaRequests.get(player);
    }

    public void removeTpaRequest(UUID player) {
        tpaRequests.remove(player);
    }

    public boolean hasTpaRequest(UUID player) {
        return tpaRequests.containsKey(player);
    }

    public void toggleGodMode(Player player) {
        UUID uuid = player.getUniqueId();
        if (godMode.containsKey(uuid)) {
            godMode.remove(uuid);
        } else {
            godMode.put(uuid, System.currentTimeMillis());
        }
    }

    public boolean isInGodMode(Player player) {
        return godMode.containsKey(player.getUniqueId());
    }

    public void toggleFlyMode(Player player) {
        UUID uuid = player.getUniqueId();
        if (flyMode.containsKey(uuid)) {
            flyMode.remove(uuid);
            player.setAllowFlight(false);
        } else {
            flyMode.put(uuid, true);
            player.setAllowFlight(true);
        }
    }

    public boolean isInFlyMode(Player player) {
        return flyMode.containsKey(player.getUniqueId());
    }

    public static class TeleportRequest {
        public UUID requester;
        public UUID target;
        public boolean tpaHere;
        public long timestamp;

        public TeleportRequest(UUID requester, UUID target, boolean tpaHere, long timestamp) {
            this.requester = requester;
            this.target = target;
            this.tpaHere = tpaHere;
            this.timestamp = timestamp;
        }

        public boolean isExpired(long timeout) {
            return System.currentTimeMillis() - timestamp > timeout;
        }
    }
}
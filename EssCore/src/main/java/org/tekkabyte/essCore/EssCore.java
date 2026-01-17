package org.tekkabyte.essCore;

import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.java.JavaPlugin;
import org.tekkabyte.essCore.commands.*;
import org.tekkabyte.essCore.data.DataManager;
import org.tekkabyte.essCore.economy.EconomyHook;
import org.tekkabyte.essCore.listeners.*;

public class EssCore extends JavaPlugin {

    private static EssCore instance;
    private DataManager dataManager;
    private EconomyHook economyHook;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        dataManager = new DataManager(this);

        economyHook = new EconomyHook(this);
        if (economyHook.setup()) {
            getLogger().info("Vault economy hooked: " + economyHook.getEconomy().getName());
        } else {
            getLogger().warning("Vault economy not found. /bal and /eco disabled.");
        }

        registerCommands();
        registerListeners();

        getLogger().info("EssCore enabled!");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.save();
        }
        getLogger().info("EssCore disabled!");
    }

    private void registerCommands() {
        reg("fly", new Fly());
        reg("speed", new Speed());

        reg("gmc", new Gamemode());
        reg("gms", new Gamemode());
        reg("gma", new Gamemode());
        reg("gmsp", new Gamemode());

        reg("god", new God());
        reg("heal", new Heal());
        reg("feed", new Feed());

        reg("tpa", new Tpa());
        reg("tpahere", new TpaHere());
        reg("tpaccept", new Tpaccept());

        reg("tp", new Tp());
        reg("tphere", new TpHere());
        reg("rtp", new Rtp());
        reg("home", new Home());
        reg("sethome", new SetHome());
        reg("delhome", new DelHome());

        reg("spawn", new Spawn());
        reg("setspawn", new SetSpawn());

        reg("vanish", new Vanish());

        reg("bal", new Bal());
        reg("eco", new Eco());
        reg("pay", new Pay());

        reg("essreload", new Reload());
    }

    private void reg(String name, CommandExecutor exec) {
        var cmd = getCommand(name);
        if (cmd == null) {
            getLogger().severe("Command '" + name + "' missing from plugin.yml!");
            return;
        }
        cmd.setExecutor(exec);
    }

    private void registerListeners() {
        new NexusAhPrefixRewriter(this).register();
        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
        getServer().getPluginManager().registerEvents(new CommandPriorityListener(this), this);
        getServer().getPluginManager().registerEvents(new org.tekkabyte.essCore.listeners.ChatListener(), this);
        getServer().getPluginManager().registerEvents(new CombatSpawnBlockerListener(this), this);
        getServer().getPluginManager().registerEvents(new EndTravelBlockListener(), this);
        getServer().getPluginManager().registerEvents(new MaceEnchantBlockListener(), this);
        getServer().getPluginManager().registerEvents(new MaceAnvilBlockListener(), this);
    }

    public static EssCore getInstance() {
        return instance;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public EconomyHook getEconomyHook() {
        return economyHook;
    }
}
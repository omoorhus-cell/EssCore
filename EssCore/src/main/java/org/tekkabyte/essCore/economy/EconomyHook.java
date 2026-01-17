package org.tekkabyte.essCore.economy;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.tekkabyte.essCore.EssCore;

public final class EconomyHook {

    private final EssCore plugin;
    private Economy economy;

    public EconomyHook(EssCore plugin) {
        this.plugin = plugin;
    }

    public boolean setup() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            economy = null;
            return false;
        }

        RegisteredServiceProvider<Economy> rsp =
                Bukkit.getServicesManager().getRegistration(Economy.class);

        if (rsp == null) {
            economy = null;
            return false;
        }

        economy = rsp.getProvider();
        return economy != null;
    }

    public boolean isReady() {
        return economy != null;
    }

    public Economy getEconomy() {
        return economy;
    }
}
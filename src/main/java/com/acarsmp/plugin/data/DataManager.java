package com.acarsmp.plugin.data;

import com.acarsmp.plugin.AcarSmpPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DataManager {
    private final AcarSmpPlugin plugin;
    private final File file;
    private FileConfiguration config;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();

    public DataManager(AcarSmpPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException ignored) {}
        }
        this.config = YamlConfiguration.loadConfiguration(file);
        loadAll();
    }

    public PlayerData get(UUID uuid) {
        return cache.computeIfAbsent(uuid, k -> new PlayerData(plugin.getConfig().getDouble("starting-balance", 100.0)));
    }

    private void loadAll() {
        ConfigurationSection players = config.getConfigurationSection("players");
        if (players == null) return;
        for (String key : players.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                ConfigurationSection sec = players.getConfigurationSection(key);
                if (sec == null) continue;
                PlayerData data = new PlayerData(sec.getDouble("balance", 100.0));
                for (int i = 0; i < sec.getInt("kills", 0); i++) data.addKill();
                for (int i = 0; i < sec.getInt("deaths", 0); i++) data.addDeath();
                data.setBounty(sec.getDouble("bounty", 0.0));
                data.setDeathBanUntil(sec.getLong("deathBanUntil", 0L));
                data.setTpaEnabled(sec.getBoolean("tpaEnabled", true));
                data.setPayEnabled(sec.getBoolean("payEnabled", true));
                data.setActionbarEnabled(sec.getBoolean("actionbarEnabled", true));
                data.setBountyAlerts(sec.getBoolean("bountyAlerts", true));

                ConfigurationSection homesSec = sec.getConfigurationSection("homes");
                if (homesSec != null) {
                    for (String homeName : homesSec.getKeys(false)) {
                        String wName = homesSec.getString(homeName + ".world");
                        World world = wName != null ? Bukkit.getWorld(wName) : null;
                        if (world != null) {
                            double x = homesSec.getDouble(homeName + ".x");
                            double y = homesSec.getDouble(homeName + ".y");
                            double z = homesSec.getDouble(homeName + ".z");
                            float yaw = (float) homesSec.getDouble(homeName + ".yaw");
                            float pitch = (float) homesSec.getDouble(homeName + ".pitch");
                            data.getHomes().put(homeName, new Location(world, x, y, z, yaw, pitch));
                        }
                    }
                }
                cache.put(uuid, data);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void saveAll() {
        for (Map.Entry<UUID, PlayerData> entry : cache.entrySet()) {
            String path = "players." + entry.getKey();
            PlayerData d = entry.getValue();
            config.set(path + ".balance", d.getBalance());
            config.set(path + ".kills", d.getKills());
            config.set(path + ".deaths", d.getDeaths());
            config.set(path + ".bounty", d.getBounty());
            config.set(path + ".deathBanUntil", d.getDeathBanUntil());
            config.set(path + ".tpaEnabled", d.isTpaEnabled());
            config.set(path + ".payEnabled", d.isPayEnabled());
            config.set(path + ".actionbarEnabled", d.isActionbarEnabled());
            config.set(path + ".bountyAlerts", d.isBountyAlerts());
            config.set(path + ".homes", null);
            for (Map.Entry<String, Location> h : d.getHomes().entrySet()) {
                Location l = h.getValue();
                if (l.getWorld() == null) continue;
                String hp = path + ".homes." + h.getKey();
                config.set(hp + ".world", l.getWorld().getName());
                config.set(hp + ".x", l.getX());
                config.set(hp + ".y", l.getY());
                config.set(hp + ".z", l.getZ());
                config.set(hp + ".yaw", l.getYaw());
                config.set(hp + ".pitch", l.getPitch());
            }
        }
        try {
            config.save(file);
        } catch (IOException ignored) {}
    }
}

package com.acarsmp.plugin.tab;

import com.acarsmp.plugin.AcarSmpPlugin;
import com.acarsmp.plugin.data.PlayerData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class TabManager {
    private final AcarSmpPlugin plugin;
    private final LegacyComponentSerializer legacy = LegacyComponentSerializer.legacyAmpersand();

    public TabManager(AcarSmpPlugin plugin) {
        this.plugin = plugin;
    }

    public void updateAll() {
        int online = Bukkit.getOnlinePlayers().size();
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerData data = plugin.getDataManager().get(player.getUniqueId());
            int ping = player.getPing();

            String header = "\n&c&lACARSMP &7| &fHardcore Donut SMP\n"
                    + "&7Oyuncular: &f" + online + " &7| &7Ping: &f" + ping + "ms\n";

            String footer = "\n&7Bakiye: &f" + String.format("%.1f", data.getBalance()) + "$ &7| "
                    + "&7Öldürme: &c" + data.getKills() + " &7| "
                    + "&7Ölüm: &f" + data.getDeaths() + "\n"
                    + "&7Menü: &f/menu &7| &7Ayarlar: &f/ayarlar\n";

            player.sendPlayerListHeaderAndFooter(
                    legacy.deserialize(header),
                    legacy.deserialize(footer)
            );

            Component listName = legacy.deserialize(
                    "&7[&c" + data.getKills() + "&7] &f" + player.getName() + " &7" + String.format("%.0f$", data.getBalance())
            );
            player.playerListName(listName);
        }
    }
}

package com.acarsmp.plugin.listeners;

import com.acarsmp.plugin.AcarSmpPlugin;
import com.acarsmp.plugin.data.PlayerData;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public class GameListener implements Listener {
    private final AcarSmpPlugin plugin;
    private final LegacyComponentSerializer legacy = LegacyComponentSerializer.legacyAmpersand();

    public GameListener(AcarSmpPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        PlayerData data = plugin.getDataManager().get(event.getUniqueId());
        long now = System.currentTimeMillis();
        if (data.getDeathBanUntil() > now) {
            long remMin = ((data.getDeathBanUntil() - now) / 60000L) + 1;
            event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                    legacy.deserialize("&cÖlüm banın devam ediyor!\n&7Kalan süre: &f" + remMin + " dakika")
            );
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.joinMessage(null);
        Player player = event.getPlayer();
        plugin.getTabManager().updateAll();
        plugin.actionbar(player, "&7Hoş geldin &f" + player.getName() + " &7— Menü için &c/menu");
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        event.deathMessage(null);
        Player victim = event.getEntity();
        PlayerData vData = plugin.getDataManager().get(victim.getUniqueId());
        vData.addDeath();

        Player killer = victim.getKiller();
        if (killer != null && !killer.equals(victim)) {
            PlayerData kData = plugin.getDataManager().get(killer.getUniqueId());
            kData.addKill();
            double bounty = vData.getBounty();
            if (bounty > 0) {
                kData.addBalance(bounty);
                vData.setBounty(0);
                plugin.actionbar(killer, "&f" + victim.getName() + " &7ödülü alındı: &c+" + bounty + "$");
            } else {
                plugin.actionbar(killer, "&f" + victim.getName() + " &7öldürüldü. &c+1 kill");
            }
        }

        int banMin = plugin.getConfig().getInt("death-ban-minutes", 30);
        if (banMin > 0) {
            vData.setDeathBanUntil(System.currentTimeMillis() + (banMin * 60_000L));
            victim.kick(legacy.deserialize("&cÖldün! &f" + banMin + " dakika &7boyunca sunucuya giremezsin."));
        }
        plugin.getTabManager().updateAll();
    }
}

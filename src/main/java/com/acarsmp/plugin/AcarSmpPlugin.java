package com.acarsmp.plugin;

import com.acarsmp.plugin.data.DataManager;
import com.acarsmp.plugin.data.PlayerData;
import com.acarsmp.plugin.dialog.DialogMenuManager;
import com.acarsmp.plugin.listeners.GameListener;
import com.acarsmp.plugin.tab.TabManager;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AcarSmpPlugin extends JavaPlugin {

    private static AcarSmpPlugin instance;
    private DataManager dataManager;
    private DialogMenuManager dialogManager;
    private TabManager tabManager;

    private final Map<UUID, UUID> tpaRequests = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.dataManager = new DataManager(this);
        this.dialogManager = new DialogMenuManager(this);
        this.tabManager = new TabManager(this);

        getServer().getPluginManager().registerEvents(new GameListener(this), this);
        getServer().getPluginManager().registerEvents(dialogManager, this);

        long tabTicks = getConfig().getLong("tab-update-ticks", 20L);
        Bukkit.getScheduler().runTaskTimer(this, () -> tabManager.updateAll(), 20L, tabTicks);

        getLogger().info("AcarSmp aktif edildi! Tüm menüler diyalog tabanlıdır.");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.saveAll();
        }
        getLogger().info("AcarSmp devre dışı bırakıldı.");
    }

    public static AcarSmpPlugin getInstance() {
        return instance;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public DialogMenuManager getDialogManager() {
        return dialogManager;
    }

    public TabManager getTabManager() {
        return tabManager;
    }

    public Map<UUID, UUID> getTpaRequests() {
        return tpaRequests;
    }

    public void actionbar(Player player, String legacyMessage) {
        player.sendActionBar(LegacyComponentSerializer.legacyAmpersand().deserialize(legacyMessage));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Bu komutlar sadece oyuncular içindir.");
            return true;
        }

        String cmd = command.getName().toLowerCase();
        switch (cmd) {
            case "menu" -> dialogManager.openMainMenu(player);
            case "ayarlar" -> dialogManager.openSettingsDialog(player);
            case "shop" -> dialogManager.openShopDialog(player);
            case "sell" -> dialogManager.openSellDialog(player);
            case "stats" -> dialogManager.openStatsDialog(player);
            case "home" -> dialogManager.openHomesDialog(player);
            case "sethome" -> dialogManager.openSetHomeDialog(player);
            case "tpa" -> dialogManager.openTpaDialog(player);
            case "rtp" -> dialogManager.openRtpDialog(player);
            case "bounty" -> dialogManager.openBountyDialog(player);
            case "pay" -> dialogManager.openPayDialog(player);
            case "bal" -> {
                PlayerData data = dataManager.get(player.getUniqueId());
                actionbar(player, "&7Bakiye: &f" + String.format("%.1f", data.getBalance()) + " &c$");
            }
            case "tpaccept" -> {
                UUID senderId = tpaRequests.remove(player.getUniqueId());
                if (senderId == null) {
                    actionbar(player, "&cBekleyen TPA isteğin yok.");
                    return true;
                }
                Player requester = Bukkit.getPlayer(senderId);
                if (requester == null || !requester.isOnline()) {
                    actionbar(player, "&cİsteği gönderen oyuncu çevrimdışı.");
                    return true;
                }
                requester.teleport(player.getLocation());
                actionbar(requester, "&f" + player.getName() + " &7yanına ışınlandın.");
                actionbar(player, "&f" + requester.getName() + " &7isteği kabul edildi.");
            }
            default -> dialogManager.openMainMenu(player);
        }
        return true;
    }

    public void performRtp(Player player) {
        int range = getConfig().getInt("rtp-range", 5000);
        int x = (int) ((Math.random() * range * 2) - range);
        int z = (int) ((Math.random() * range * 2) - range);
        int y = player.getWorld().getHighestBlockYAt(x, z) + 1;
        Location loc = new Location(player.getWorld(), x + 0.5, y, z + 0.5);
        player.teleport(loc);
        actionbar(player, "&7Rastgele konuma ışınlandın: &f" + x + ", " + y + ", " + z);
    }
}

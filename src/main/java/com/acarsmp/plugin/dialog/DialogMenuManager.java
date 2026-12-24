package com.acarsmp.plugin.dialog;

import com.acarsmp.plugin.AcarSmpPlugin;
import com.acarsmp.plugin.data.PlayerData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AcarSmp Diyalog Menü Yöneticisi.
 * Tüm etkileşimler (Ana Menü, Market, Satış, Evler, TPA, RTP, Bounty, Ödeme, Ayarlar, İstatistik)
 * minimalist &7 / &f / &c temalı diyalog panelleri üzerinden yürütülür.
 */
public class DialogMenuManager implements Listener {

    private final AcarSmpPlugin plugin;
    private final LegacyComponentSerializer legacy = LegacyComponentSerializer.legacyAmpersand();

    private static final String TITLE_MAIN = "&c&lACARSMP &8» &7Ana Diyalog";
    private static final String TITLE_SETTINGS = "&c&lACARSMP &8» &7Ayarlar";
    private static final String TITLE_SHOP = "&c&lACARSMP &8» &7Market";
    private static final String TITLE_SELL = "&c&lACARSMP &8» &7Satış";
    private static final String TITLE_STATS = "&c&lACARSMP &8» &7İstatistik";
    private static final String TITLE_HOMES = "&c&lACARSMP &8» &7Evler";
    private static final String TITLE_SETHOME = "&c&lACARSMP &8» &7Ev Kaydet";
    private static final String TITLE_TPA = "&c&lACARSMP &8» &7TPA";
    private static final String TITLE_RTP = "&c&lACARSMP &8» &7RTP";
    private static final String TITLE_BOUNTY = "&c&lACARSMP &8» &7Ödül Avı";
    private static final String TITLE_PAY = "&c&lACARSMP &8» &7Para Gönder";

    public DialogMenuManager(AcarSmpPlugin plugin) {
        this.plugin = plugin;
    }

    private Component c(String s) {
        return legacy.deserialize(s);
    }

    private ItemStack item(Material mat, String name, String... loreLines) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(c(name));
            List<Component> lore = new ArrayList<>();
            for (String line : loreLines) {
                lore.add(c(line));
            }
            meta.lore(lore);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private Inventory createDialog(String title, int rows) {
        Inventory inv = Bukkit.createInventory(null, rows * 9, c(title));
        ItemStack filler = item(Material.GRAY_STAINED_GLASS_PANE, "&7 ");
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, filler);
        }
        return inv;
    }

    public void openMainMenu(Player p) {
        Inventory inv = createDialog(TITLE_MAIN, 3);
        inv.setItem(10, item(Material.EMERALD, "&fMarket", "&7Eşya satın al"));
        inv.setItem(11, item(Material.GOLD_INGOT, "&fSatış", "&7Envanterden eşya sat"));
        inv.setItem(12, item(Material.RED_BED, "&fEvler", "&73 adet /home slotu"));
        inv.setItem(13, item(Material.ENDER_PEARL, "&fTPA", "&7Oyunculara ışınlan"));
        inv.setItem(14, item(Material.COMPASS, "&fRTP", "&7Rastgele ışınlan"));
        inv.setItem(15, item(Material.NETHERITE_SWORD, "&cÖdül Avı", "&7Bounty koy / incele"));
        inv.setItem(16, item(Material.PAPER, "&fİstatistik", "&7Kill, ölüm, bakiye"));
        inv.setItem(22, item(Material.COMPARATOR, "&cAyarlar", "&7Tüm kişisel tercihler"));
        p.openInventory(inv);
    }

    public void openSettingsDialog(Player p) {
        PlayerData d = plugin.getDataManager().get(p.getUniqueId());
        Inventory inv = createDialog(TITLE_SETTINGS, 3);
        inv.setItem(10, item(d.isTpaEnabled() ? Material.LIME_DYE : Material.GRAY_DYE,
                "&fTPA İstekleri: " + (d.isTpaEnabled() ? "&fAçık" : "&cKapalı"), "&7Tıkla değiştir"));
        inv.setItem(12, item(d.isPayEnabled() ? Material.LIME_DYE : Material.GRAY_DYE,
                "&fPara Alma: " + (d.isPayEnabled() ? "&fAçık" : "&cKapalı"), "&7Tıkla değiştir"));
        inv.setItem(14, item(d.isActionbarEnabled() ? Material.LIME_DYE : Material.GRAY_DYE,
                "&fActionbar Bildirimleri: " + (d.isActionbarEnabled() ? "&fAçık" : "&cKapalı"), "&7Tıkla değiştir"));
        inv.setItem(16, item(d.isBountyAlerts() ? Material.LIME_DYE : Material.GRAY_DYE,
                "&fBounty Uyarıları: " + (d.isBountyAlerts() ? "&fAçık" : "&cKapalı"), "&7Tıkla değiştir"));
        inv.setItem(22, item(Material.ARROW, "&7Geri", "&7Ana menüye dön"));
        p.openInventory(inv);
    }

    public void openShopDialog(Player p) {
        Inventory inv = createDialog(TITLE_SHOP, 4);
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("shop-prices");
        int slot = 10;
        if (sec != null) {
            for (String key : sec.getKeys(false)) {
                Material mat = Material.matchMaterial(key.toUpperCase());
                if (mat == null) continue;
                double price = sec.getDouble(key);
                inv.setItem(slot++, item(mat, "&f" + key, "&7Fiyat: &c" + price + "$", "&7Tıkla: 1 adet satın al"));
                if (slot == 17) slot = 19;
                if (slot >= 26) break;
            }
        }
        inv.setItem(31, item(Material.ARROW, "&7Geri"));
        p.openInventory(inv);
    }

    public void openSellDialog(Player p) {
        Inventory inv = createDialog(TITLE_SELL, 3);
        inv.setItem(13, item(Material.GOLD_BLOCK, "&fSatılabilir Eşyaları Sat", "&7Envanterdeki tüm market eşyalarını satar"));
        inv.setItem(22, item(Material.ARROW, "&7Geri"));
        p.openInventory(inv);
    }

    public void openStatsDialog(Player p) {
        PlayerData d = plugin.getDataManager().get(p.getUniqueId());
        Inventory inv = createDialog(TITLE_STATS, 3);
        inv.setItem(11, item(Material.PAPER, "&fBakiye", "&7" + String.format("%.1f", d.getBalance()) + " &c$"));
        inv.setItem(13, item(Material.IRON_SWORD, "&fÖldürme", "&c" + d.getKills()));
        inv.setItem(15, item(Material.SKELETON_SKULL, "&fÖlüm", "&f" + d.getDeaths()));
        inv.setItem(22, item(Material.ARROW, "&7Geri"));
        p.openInventory(inv);
    }

    public void openHomesDialog(Player p) {
        PlayerData d = plugin.getDataManager().get(p.getUniqueId());
        Inventory inv = createDialog(TITLE_HOMES, 3);
        for (int i = 1; i <= 3; i++) {
            String key = "home" + i;
            boolean exists = d.getHomes().containsKey(key);
            inv.setItem(10 + (i - 1) * 3, item(
                    exists ? Material.RED_BED : Material.WHITE_BED,
                    "&fEv #" + i,
                    exists ? "&7Tıkla: Işınlan" : "&cKayıtlı değil",
                    "&7Kaydetmek için: /sethome"
            ));
        }
        inv.setItem(22, item(Material.ARROW, "&7Geri"));
        p.openInventory(inv);
    }

    public void openSetHomeDialog(Player p) {
        Inventory inv = createDialog(TITLE_SETHOME, 3);
        for (int i = 1; i <= 3; i++) {
            inv.setItem(10 + (i - 1) * 3, item(Material.LIME_BED, "&fEv #" + i + " Kaydet", "&7Bulunduğun konumu kaydeder"));
        }
        inv.setItem(22, item(Material.ARROW, "&7Geri"));
        p.openInventory(inv);
    }

    public void openTpaDialog(Player p) {
        Inventory inv = createDialog(TITLE_TPA, 4);
        int slot = 0;
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (target.equals(p)) continue;
            if (slot >= 27) break;
            inv.setItem(slot++, item(Material.PLAYER_HEAD, "&f" + target.getName(), "&7Tıkla: TPA gönder"));
        }
        inv.setItem(31, item(Material.ARROW, "&7Geri"));
        p.openInventory(inv);
    }

    public void openRtpDialog(Player p) {
        Inventory inv = createDialog(TITLE_RTP, 3);
        inv.setItem(13, item(Material.COMPASS, "&cRastgele Işınlan", "&7Tıkla ve güvenli bir bölgeye git"));
        inv.setItem(22, item(Material.ARROW, "&7Geri"));
        p.openInventory(inv);
    }

    public void openBountyDialog(Player p) {
        Inventory inv = createDialog(TITLE_BOUNTY, 4);
        int slot = 0;
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (slot >= 27) break;
            PlayerData td = plugin.getDataManager().get(target.getUniqueId());
            inv.setItem(slot++, item(Material.NETHERITE_SWORD, "&f" + target.getName(),
                    "&7Ödül: &c" + td.getBounty() + "$", "&7Tıkla: +100$ ödül koy"));
        }
        inv.setItem(31, item(Material.ARROW, "&7Geri"));
        p.openInventory(inv);
    }

    public void openPayDialog(Player p) {
        Inventory inv = createDialog(TITLE_PAY, 4);
        int slot = 0;
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (target.equals(p)) continue;
            if (slot >= 27) break;
            inv.setItem(slot++, item(Material.GOLD_INGOT, "&f" + target.getName(), "&7Tıkla: 100$ gönder"));
        }
        inv.setItem(31, item(Material.ARROW, "&7Geri"));
        p.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String title = legacy.serialize(e.getView().title());
        if (!title.startsWith("&c&lACARSMP &8»")) return;
        e.setCancelled(true);

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.GRAY_STAINED_GLASS_PANE) return;

        if (clicked.getType() == Material.ARROW) {
            openMainMenu(p);
            return;
        }

        PlayerData data = plugin.getDataManager().get(p.getUniqueId());

        if (title.equals(TITLE_MAIN)) {
            switch (e.getSlot()) {
                case 10 -> openShopDialog(p);
                case 11 -> openSellDialog(p);
                case 12 -> openHomesDialog(p);
                case 13 -> openTpaDialog(p);
                case 14 -> openRtpDialog(p);
                case 15 -> openBountyDialog(p);
                case 16 -> openStatsDialog(p);
                case 22 -> openSettingsDialog(p);
            }
        } else if (title.equals(TITLE_SETTINGS)) {
            switch (e.getSlot()) {
                case 10 -> data.setTpaEnabled(!data.isTpaEnabled());
                case 12 -> data.setPayEnabled(!data.isPayEnabled());
                case 14 -> data.setActionbarEnabled(!data.isActionbarEnabled());
                case 16 -> data.setBountyAlerts(!data.isBountyAlerts());
            }
            openSettingsDialog(p);
        } else if (title.equals(TITLE_SHOP)) {
            String key = clicked.getType().name().toLowerCase();
            double price = plugin.getConfig().getDouble("shop-prices." + key, -1);
            if (price > 0) {
                if (data.getBalance() >= price) {
                    data.addBalance(-price);
                    p.getInventory().addItem(new ItemStack(clicked.getType(), 1));
                    plugin.actionbar(p, "&f" + key + " &7satın alındı. &c-" + price + "$");
                } else {
                    plugin.actionbar(p, "&cYetersiz bakiye!");
                }
            }
        } else if (title.equals(TITLE_SELL) && e.getSlot() == 13) {
            double total = 0;
            ConfigurationSection sec = plugin.getConfig().getConfigurationSection("shop-prices");
            if (sec != null) {
                for (int i = 0; i < p.getInventory().getSize(); i++) {
                    ItemStack is = p.getInventory().getItem(i);
                    if (is == null) continue;
                    String key = is.getType().name().toLowerCase();
                    if (sec.contains(key)) {
                        double price = sec.getDouble(key) * is.getAmount();
                        total += price;
                        p.getInventory().setItem(i, null);
                    }
                }
            }
            if (total > 0) {
                data.addBalance(total);
                plugin.actionbar(p, "&7Satış tamamlandı: &f+" + String.format("%.1f", total) + "$");
            } else {
                plugin.actionbar(p, "&cSatılabilir eşya bulunamadı.");
            }
            p.closeInventory();
        } else if (title.equals(TITLE_HOMES)) {
            int idx = (e.getSlot() == 10) ? 1 : (e.getSlot() == 13) ? 2 : (e.getSlot() == 16) ? 3 : -1;
            if (idx != -1 && data.getHomes().containsKey("home" + idx)) {
                p.teleport(data.getHomes().get("home" + idx));
                plugin.actionbar(p, "&7Ev #" + idx + " &fkonumuna ışınlandın.");
                p.closeInventory();
            }
        } else if (title.equals(TITLE_SETHOME)) {
            int idx = (e.getSlot() == 10) ? 1 : (e.getSlot() == 13) ? 2 : (e.getSlot() == 16) ? 3 : -1;
            if (idx != -1) {
                data.getHomes().put("home" + idx, p.getLocation());
                plugin.actionbar(p, "&fEv #" + idx + " &7kaydedildi.");
                p.closeInventory();
            }
        } else if (title.equals(TITLE_TPA) && clicked.getType() == Material.PLAYER_HEAD) {
            String targetName = strip(clicked);
            Player target = Bukkit.getPlayerExact(targetName);
            if (target != null) {
                plugin.getTpaRequests().put(target.getUniqueId(), p.getUniqueId());
                plugin.actionbar(p, "&f" + target.getName() + " &7oyuncusuna TPA gönderildi.");
                plugin.actionbar(target, "&f" + p.getName() + " &7TPA gönderdi. &c/tpaccept");
                p.closeInventory();
            }
        } else if (title.equals(TITLE_RTP) && e.getSlot() == 13) {
            p.closeInventory();
            plugin.performRtp(p);
        } else if (title.equals(TITLE_BOUNTY) && clicked.getType() == Material.NETHERITE_SWORD) {
            String targetName = strip(clicked);
            Player target = Bukkit.getPlayerExact(targetName);
            if (target != null && data.getBalance() >= 100.0) {
                data.addBalance(-100.0);
                PlayerData td = plugin.getDataManager().get(target.getUniqueId());
                td.setBounty(td.getBounty() + 100.0);
                plugin.actionbar(p, "&f" + target.getName() + " &7başına &c100$ &7ödül kondu.");
                openBountyDialog(p);
            } else {
                plugin.actionbar(p, "&cYetersiz bakiye (100$ gerekli).");
            }
        } else if (title.equals(TITLE_PAY) && clicked.getType() == Material.GOLD_INGOT) {
            String targetName = strip(clicked);
            Player target = Bukkit.getPlayerExact(targetName);
            if (target != null && data.getBalance() >= 100.0) {
                data.addBalance(-100.0);
                plugin.getDataManager().get(target.getUniqueId()).addBalance(100.0);
                plugin.actionbar(p, "&f" + target.getName() + " &7oyuncusuna &c100$ &7gönderildi.");
                plugin.actionbar(target, "&f" + p.getName() + " &7sana &f100$ &7gönderdi.");
                p.closeInventory();
            } else {
                plugin.actionbar(p, "&cYetersiz bakiye (100$ gerekli).");
            }
        }
    }

    private String strip(ItemStack is) {
        ItemMeta meta = is.getItemMeta();
        if (meta == null || meta.displayName() == null) return "";
        return legacy.serialize(meta.displayName()).replace("&f", "").replace("&c", "").trim();
    }
}

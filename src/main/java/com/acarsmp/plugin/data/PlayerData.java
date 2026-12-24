package com.acarsmp.plugin.data;

import org.bukkit.Location;

import java.util.HashMap;
import java.util.Map;

public class PlayerData {
    private double balance;
    private int kills;
    private int deaths;
    private double bounty;
    private long deathBanUntil;
    private final Map<String, Location> homes = new HashMap<>();

    // Ayarlar (Diyalog menüsünden açılıp kapatılabilir)
    private boolean tpaEnabled = true;
    private boolean payEnabled = true;
    private boolean actionbarEnabled = true;
    private boolean bountyAlerts = true;

    public PlayerData(double startingBalance) {
        this.balance = startingBalance;
    }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = Math.max(0, balance); }
    public void addBalance(double amount) { this.balance = Math.max(0, this.balance + amount); }

    public int getKills() { return kills; }
    public void addKill() { this.kills++; }

    public int getDeaths() { return deaths; }
    public void addDeath() { this.deaths++; }

    public double getBounty() { return bounty; }
    public void setBounty(double bounty) { this.bounty = Math.max(0, bounty); }

    public long getDeathBanUntil() { return deathBanUntil; }
    public void setDeathBanUntil(long deathBanUntil) { this.deathBanUntil = deathBanUntil; }

    public Map<String, Location> getHomes() { return homes; }

    public boolean isTpaEnabled() { return tpaEnabled; }
    public void setTpaEnabled(boolean tpaEnabled) { this.tpaEnabled = tpaEnabled; }

    public boolean isPayEnabled() { return payEnabled; }
    public void setPayEnabled(boolean payEnabled) { this.payEnabled = payEnabled; }

    public boolean isActionbarEnabled() { return actionbarEnabled; }
    public void setActionbarEnabled(boolean actionbarEnabled) { this.actionbarEnabled = actionbarEnabled; }

    public boolean isBountyAlerts() { return bountyAlerts; }
    public void setBountyAlerts(boolean bountyAlerts) { this.bountyAlerts = bountyAlerts; }
}

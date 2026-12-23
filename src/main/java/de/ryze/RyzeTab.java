package de.ryze;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class RyzeTab extends JavaPlugin {
    @Override
    public void onEnable() {
        saveDefaultConfig();
        // jede Sekunde aktualisieren
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers())
                p.setPlayerListHeaderFooter(text("header", p), text("footer", p));
        }, 20, 20);
    }

    private String text(String key, Player p) {
        String s = String.join("\n", getConfig().getStringList(key))
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("%ping%", String.valueOf(p.getPing()));
        return ChatColor.translateAlternateColorCodes('&', s);
    }
}

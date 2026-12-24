package de.ryze;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.cacheddata.CachedMetaData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.regex.Pattern;

public class RyzeTab extends JavaPlugin {
    private static final Pattern HEX = Pattern.compile("&#([0-9a-fA-F]{6})");
    private LuckPerms luckPerms;
    private int frame;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        luckPerms = Bukkit.getServicesManager().load(LuckPerms.class);
        getServer().getScheduler().runTaskTimer(this, this::update, 10, 4);
    }

    private void update() {
        frame++;
        String title = wave(getConfig().getString("titel", "Ryze SMP"));
        for (Player p : Bukkit.getOnlinePlayers()) {
            CachedMetaData meta = luckPerms.getPlayerAdapter(Player.class).getMetaData(p);
            String prefix = meta.getPrefix() == null ? "" : meta.getPrefix();
            // hoeherer Prefix-Wert = weiter oben in der Liste
            int order = meta.getPrefixes().isEmpty() ? 0 : Math.max(0, Collections.max(meta.getPrefixes().keySet()));
            String rank = prefix.isBlank() ? getConfig().getString("ohne-rang", "") : prefix.trim();

            p.setPlayerListOrder(order);
            p.setPlayerListName(color(getConfig().getString("name", "%prefix%%player%")
                    .replace("%prefix%", prefix).replace("%player%", p.getName())));
            p.setPlayerListHeaderFooter(text("header", p, title, rank), text("footer", p, title, rank));
        }
    }

    private String text(String key, Player p, String title, String rank) {
        return color(String.join("\n", getConfig().getStringList(key))
                .replace("%title%", title)
                .replace("%rank%", rank)
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("%max%", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("%ping%", String.valueOf(p.getPing())));
    }

    /** Titel mit wanderndem Farbverlauf von Lila zu Pink. */
    private String wave(String text) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            double t = (Math.sin((i - frame) * 0.45) + 1) / 2;
            out.append(String.format("&#%02x%02x%02x&l", (int) (123 + 132 * t), (int) (47 + 123 * t),
                    (int) (247 + 8 * t))).append(text.charAt(i));
        }
        return out.toString();
    }

    private static String color(String s) {
        s = HEX.matcher(s).replaceAll(m -> {
            StringBuilder hex = new StringBuilder("§x");
            for (char c : m.group(1).toCharArray()) hex.append('§').append(c);
            return hex.toString();
        });
        return ChatColor.translateAlternateColorCodes('&', s);
    }
}

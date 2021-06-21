package rip.mine.brawl.koth;

import rip.mine.brawl.Brawl;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class KothManager {
    private final JavaPlugin plugin;
    private final List<Koth> koths;
    private final List<Koth> runningKoths;
    public static final String prefix;

    public KothManager(final JavaPlugin main) {
        this.plugin = main;
        this.koths = new ArrayList<Koth>();
        this.runningKoths = new ArrayList<Koth>();
    }

    public Koth getKoth(final String name) {
        for (final Koth koth : this.koths) {
            if (koth.getName().equalsIgnoreCase("name")) {
                return koth;
            }
        }
        return null;
    }

    public void saveKoths() {
        for (final Koth koth : this.koths) {
            this.plugin.getConfig().set("koth." + koth.getName() + ".name", koth.getName());
            this.plugin.getConfig().set("koth." + koth.getName() + ".capRegion", koth.getCapRegion().getName());
            this.plugin.getConfig().set("koth." + koth.getName() + ".region", koth.getRegion().getName());
            this.plugin.getConfig().set("koth." + koth.getName() + ".reward", koth.getReward());
            this.plugin.getConfig().set("koth." + koth.getName() + ".capTime", koth.getCapTime());
            this.plugin.saveConfig();
        }
    }

    public void loadKoths() {
        this.koths.clear();
        if (Brawl.getInstance().getConfig().getConfigurationSection("koth") != null) {
            for (final String section : Brawl.getInstance().getConfig().getConfigurationSection("koth").getKeys(false)) {
                if (section != null) {
                    try {
                        final Koth koth = new Koth(this.plugin.getConfig().getString("koth." + section + ".name"));
                        koth.setReward(this.plugin.getConfig().getInt("koth." + section + ".reward"));
                        koth.setRegion(Brawl.getInstance().getRegionHandler().getRegion(this.plugin.getConfig().getString("koth." + section + ".region")));
                        koth.setCapRegion(Brawl.getInstance().getRegionHandler().getRegion(this.plugin.getConfig().getString("koth." + section + ".capRegion")));
                        koth.setCapTime(this.plugin.getConfig().getLong("koth." + section + ".capTime"));
                        koth.setStartTime(System.currentTimeMillis());
                        this.koths.add(koth);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    public JavaPlugin getPlugin() {
        return this.plugin;
    }

    public List<Koth> getKoths() {
        return this.koths;
    }

    public List<Koth> getRunningKoths() {
        return this.runningKoths;
    }

    static {
        prefix = String.valueOf(ChatColor.GREEN.toString()) + ChatColor.BOLD + "KOTH" + ChatColor.GRAY.toString() + " \u2758 " + ChatColor.WHITE;
    }
}

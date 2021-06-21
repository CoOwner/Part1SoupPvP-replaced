package rip.mine.brawl.timer;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.timer.cont.EnderpearlTimer;
import rip.mine.brawl.timer.cont.PvPTagTimer;
import rip.mine.brawl.timer.cont.SpawnTimer;
import rip.mine.brawl.timer.utils.PlayerTimer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

/**
 * Created by Chris
 * Date: 05/04/2020
 * Time: 23:31
 */
public class TimerManager {

    private final Brawl plugin;

    public TimerManager(Brawl plugin) {
        this.plugin = plugin;

        this.registerTimers();
    }

    private void registerTimers() {
        PlayerTimer.createCooldown("pvpTag");
        PlayerTimer.createCooldown("enderpearl");

        new SpawnTimer(plugin);

        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(new PvPTagTimer(), plugin);
        pm.registerEvents(new EnderpearlTimer(), plugin);
    }
}

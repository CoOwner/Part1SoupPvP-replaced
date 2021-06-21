package rip.mine.brawl.leaderboards;

import com.mongodb.BasicDBObject;
import rip.mine.brawl.Brawl;
import org.bson.Document;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Created by Chris
 * Date: 17/04/2020
 * Time: 23:03
 */
public class LeaderboardManager {

    private final Brawl plugin;

    public LeaderboardManager(Brawl plugin) {
        this.plugin = plugin;

        this.initLeaderboardHolograms();
    }

    private void initLeaderboardHolograms() {
        new BukkitRunnable() {
            @Override
            public void run() {
                plugin.getNpcHandler().update();
            }
        }.runTaskTimer(this.plugin, 0L, 20L * 60); // every 60 seconds
    }
}

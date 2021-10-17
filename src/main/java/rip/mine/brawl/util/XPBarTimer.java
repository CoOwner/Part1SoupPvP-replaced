package rip.mine.brawl.util;

import rip.mine.brawl.Brawl;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

//CREDIT: NV6
public class XPBarTimer {

    private static final Map<Player, BukkitTask> runnables = new HashMap<>();

    public static void runXpBar(Player player, int cooldown) {
        if (player.getLevel() < cooldown) {
            if (runnables.get(player) != null)
                runnables.get(player).cancel();

            player.setLevel(cooldown);

            runnables.put(player, new BukkitRunnable() {

                int cd = cooldown - 1;
                long change = System.currentTimeMillis() + 1000L;

                public void run() {
                    player.setExp((float) (int) Math.round((double) cd / 1000.0D) / cooldown * 1000F);

                    if (System.currentTimeMillis() > change) {
                        player.setLevel(cd);
                        change = System.currentTimeMillis() + 1000L;
                        cd--;
                    }
                }

            }.runTaskTimerAsynchronously(Brawl.getInstance(), 1L, 1L));
        }
    }

    public static void remove(Player player) {
        player.setLevel(-1);
        player.setExp(0);
    }
}

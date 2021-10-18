package rip.mine.brawl.util;

import rip.mine.brawl.Brawl;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import rip.mine.brawl.commands.GameCommand;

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

                final long time = System.currentTimeMillis() + cooldown * 1000L;

                @Override
                public void run() {
                    if(System.currentTimeMillis() > this.time) {
                        cancel();

                        player.setLevel(0);
                        player.setExp(0);
                        return;
                    }

                    long remaining = this.time - System.currentTimeMillis();

                    player.setLevel(Math.round(remaining) / 1000);
                    player.setExp(remaining / (cooldown * 1000F));
                }

            }.runTaskTimerAsynchronously(Brawl.getInstance(), 1L, 1L));
        }
    }

    public static void remove(Player player) {
        player.setLevel(-1);
        player.setExp(0);
    }
}

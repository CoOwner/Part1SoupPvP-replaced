package rip.mine.brawl.kit.timer;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.brawl.util.CC_SOUP;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;


public class Timer {

    public static HashMap<UUID, TimerType> timerPlayersMap = new HashMap<UUID, TimerType>();

    /*
     * Add Timer begins
     */
    public static void addTimer(UUID uuid, String ability, long time) {
        if (!timerPlayersMap.containsKey(uuid)) {
            timerPlayersMap.put(uuid, new TimerType(uuid, System.currentTimeMillis() + time, false));
        }

        if (hasTimer(uuid, ability)) return;
        timerPlayersMap.get(uuid).timerMap.put(ability, new TimerType(uuid, System.currentTimeMillis() + time, false));
    }

    public static void addTimer(UUID uuid, String ability, long time, boolean announce) {
        if (!timerPlayersMap.containsKey(uuid)) {
            timerPlayersMap.put(uuid, new TimerType(uuid, System.currentTimeMillis() + time, announce));
        }

        if (hasTimer(uuid, ability)) return;
        timerPlayersMap.get(uuid).timerMap.put(ability, new TimerType(uuid, System.currentTimeMillis() + time, announce));
    }

    public static void addTimer(Player player, String ability, long time) {
        UUID uuid = player.getUniqueId();
        if (!timerPlayersMap.containsKey(uuid)) {
            timerPlayersMap.put(uuid, new TimerType(uuid, System.currentTimeMillis() + time, false));
        }

        if (hasTimer(uuid, ability)) return;
        timerPlayersMap.get(uuid).timerMap.put(ability, new TimerType(uuid, System.currentTimeMillis() + time, false));
    }

    public static void addTimer(Player player, String ability, long time, boolean announce) {
        UUID uuid = player.getUniqueId();
        if (!timerPlayersMap.containsKey(uuid)) {
            timerPlayersMap.put(uuid, new TimerType(uuid, System.currentTimeMillis() + time, announce));
        }

        if (hasTimer(uuid, ability)) return;
        timerPlayersMap.get(uuid).timerMap.put(ability, new TimerType(uuid, System.currentTimeMillis() + time, announce));
    }

    /*
     * Add Timer ends
     */

    /*
     * Contains Timer starts
     */
    public static boolean hasTimer(UUID uuid, String ability) {
        if (!timerPlayersMap.containsKey(uuid)) {
            return false;
        }

        if (!timerPlayersMap.get(uuid).timerMap.containsKey(ability)) {
            return false;
        }

        if (Timer.getRemaining(uuid, ability) <= 0L) {
            Timer.removeTimer(uuid, ability);
            return false;
        }
        return true;
    }

    public static boolean has(Player player, String ability) {
        if (hasTimer(player, ability)) {
            if (player != null) {
                player.sendMessage(ChatColor.RED + "You must wait before using this again.");
            }
            return true;
        }
        return false;
    }

    public static boolean hasTimer(Player player, String ability) {
        UUID uuid = player.getUniqueId();
        if (!timerPlayersMap.containsKey(uuid)) {
            return false;
        }

        if (!timerPlayersMap.get(uuid).timerMap.containsKey(ability)) {
            return false;
        }

        if (Timer.getRemaining(uuid, ability) <= 0L) {
            Timer.removeTimer(uuid, ability);
            return false;
        }
        return true;
    }
    /*
     * Contains Timer ends
     */

    /*
     * Remove Timer starts
     */

    public static void removeAllTimers(UUID uuid) {

        if (!timerPlayersMap.containsKey(uuid)) {
            return;
        }

        TimerType timerType = timerPlayersMap.get(uuid);

        for (TimerType timer : timerPlayersMap.values()) {
            if (!timerPlayersMap.get(uuid).timerMap.containsKey(timer.toString())) {
                return;
            }

            if (timer.getPlayer() == uuid) {
                continue;
            }

            timerType.getTimerMap().remove(timer.ability);
        }
    }


    public static void removeTimer(UUID uuid, String ability) {
        if (!timerPlayersMap.containsKey(uuid)) {
            return;
        }
        if (!timerPlayersMap.get(uuid).timerMap.containsKey(ability)) {
            return;
        }
        TimerType timerType = timerPlayersMap.get(uuid);
        if (!timerType.getAbility().equalsIgnoreCase("Invincibility")) {
            if (timerType.isAnnounce()) {
                Player player = Bukkit.getPlayer(uuid);
                if (player != null) {
                    player.sendMessage(CC_SOUP.getMENU_BAR());
                    player.sendMessage(ChatColor.GREEN + "You can now use " + ChatColor.BOLD + ability + ChatColor.GREEN + " again.");
                    player.sendMessage(CC_SOUP.getMENU_BAR());
                }
            }
        }

        timerType.getTimerMap().remove(ability);

    }

    public static void removeTimer(Player player, String ability) {
        UUID uuid = player.getUniqueId();
        if (!timerPlayersMap.containsKey(uuid)) {
            return;
        }
        if (!timerPlayersMap.get(uuid).timerMap.containsKey(ability)) {
            return;
        }
        TimerType timerType = timerPlayersMap.get(uuid);
        if (!timerType.getAbility().equalsIgnoreCase("Invincibility")) {
            if (timerType.isAnnounce()) {
                if (player != null) {
                    player.sendMessage(CC_SOUP.getMENU_BAR());
                    player.sendMessage(ChatColor.GREEN + "You can now use " + ChatColor.BOLD + ability + ChatColor.GREEN + " again.");
                    player.sendMessage(CC_SOUP.getMENU_BAR());
                }
            }
        }

        timerType.getTimerMap().remove(ability);
    }

    /*
        Check for all active timers.
     */
    public static Map<String, TimerType> getActiveTimers(UUID uuid) {
        Map<String, TimerType> timerTypes = new HashMap<>();
        if(timerPlayersMap.get(uuid) == null || timerPlayersMap.get(uuid).timerMap.isEmpty()) return timerTypes;

        Iterator<Map.Entry<String, TimerType>> iterator = timerPlayersMap.get(uuid).timerMap.entrySet().iterator();

        iterator.forEachRemaining(entry -> {
            if(hasTimer(uuid, entry.getKey())) timerTypes.put(entry.getKey(), entry.getValue());
        });

        /*
        forEach((ability, timerType) -> {
            if(hasTimer(uuid, ability)) timerTypes.put(ability, timerType);
        });
         */

        return timerTypes;
    }

    /*
     * Remove Timer ends
     */

    public static long getRemaining(UUID key, String ability) {
        if (!timerPlayersMap.containsKey(key)) return 0L;
        if (!timerPlayersMap.get(key).timerMap.containsKey(ability)) return 0L;
        return (timerPlayersMap.get(key).timerMap.get(ability)).getTime() - System.currentTimeMillis();
    }

    public static void clearCacheCooldown() {
        if (timerPlayersMap.isEmpty()) {
            return;
        }
        for (Iterator<UUID> it = timerPlayersMap.keySet().iterator(); it.hasNext(); ) {
            UUID key = it.next();
            for (Iterator<String> iter = timerPlayersMap.get(key).timerMap.keySet().iterator(); iter.hasNext(); ) {
                String name = iter.next();
                if (getRemaining(key, name) < 0.0) {
                    removeTimer(key, name);
                }
            }
        }
    }
}

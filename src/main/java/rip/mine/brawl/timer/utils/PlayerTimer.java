package rip.mine.brawl.timer.utils;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

/**
 * Created by Chris
 * Date: 29/03/2020
 * Time: 20:55
 */
public class PlayerTimer {
    public static HashMap<String, HashMap<UUID, Long>> cooldown;

    static {
        PlayerTimer.cooldown = new HashMap<>();
    }

    public static void createCooldown(String k) {
        if (PlayerTimer.cooldown.containsKey(k)) {
            throw new IllegalArgumentException("Cooldown already exists.");
        }
        PlayerTimer.cooldown.put(k, new HashMap<>());
    }

    public static HashMap<UUID, Long> getCooldownMap(String k) {
        if (PlayerTimer.cooldown.containsKey(k)) {
            return PlayerTimer.cooldown.get(k);
        }
        return null;
    }

    public static void addCooldown(String k, Player p, int seconds) {
        if (!PlayerTimer.cooldown.containsKey(k)) {
            throw new IllegalArgumentException(k + " does not exist");
        }
        long next = System.currentTimeMillis() + seconds * 1000L;
        PlayerTimer.cooldown.get(k).put(p.getUniqueId(), next);
    }

    public static boolean isOnCooldown(String k, Player p) {
        return PlayerTimer.cooldown.containsKey(k) && PlayerTimer.cooldown.get(k).containsKey(p.getUniqueId()) && System.currentTimeMillis() <= PlayerTimer.cooldown.get(k).get(p.getUniqueId());
    }

    public static boolean isOnCooldown(String k, UUID uuid) {
        return PlayerTimer.cooldown.containsKey(k) && PlayerTimer.cooldown.get(k).containsKey(uuid) && System.currentTimeMillis() <= PlayerTimer.cooldown.get(k).get(uuid);
    }

    public static int getCooldownForPlayerInt(String k, Player p) {
        return (int) (PlayerTimer.cooldown.get(k).get(p.getUniqueId()) - System.currentTimeMillis()) / 1000;
    }

    public static long getCooldownForPlayerLong(String k, Player p) {
        return PlayerTimer.cooldown.get(k).get(p.getUniqueId()) - System.currentTimeMillis();
    }

    public static void removeCooldown(String k, Player p) {
        if (!PlayerTimer.cooldown.containsKey(k)) {
            throw new IllegalArgumentException(k + " does not exist");
        }
        PlayerTimer.cooldown.get(k).remove(p.getUniqueId());
    }

    public static void removeCooldown(String k, UUID uuid) {
        if (!PlayerTimer.cooldown.containsKey(k)) {
            throw new IllegalArgumentException(k + " does not exist");
        }
        PlayerTimer.cooldown.get(k).remove(uuid);
    }
}

package rip.mine.brawl.region;

import org.bukkit.Location;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;

/**
 * Created by Chris
 * Date: 08/10/2020
 * Time: 22:42
 */
public class RegionUtil {

    public static boolean inSpawn(Player player) {
        boolean check = false;

        if (Tag.SPAWN.isTagged(player.getLocation())) {
            check = true;
        }

        final Horse horse = player.getWorld().spawn(player.getLocation(), Horse.class);
        horse.remove(); //untested


        final EnderPearl pearl = player.getWorld().spawn(player.getLocation(), EnderPearl.class);
        pearl.remove(); //untested

        return check;
    }

    public static boolean inSpawn(Location loc) {
        boolean check = false;

        if (Tag.SPAWN.isTagged(loc)) {
            check = true;
        }

        return check;
    }
}

package rip.mine.brawl.listener;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

/**
 * Created by Chris
 * Date: 20/09/2020
 * Time: 23:22
 */
public class LaunchPadListener implements Listener {

    @EventHandler
    public void onPlayerLaunch(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        if (e.getTo().getBlock().getRelative(BlockFace.SELF).getType() == Material.GOLD_PLATE) {
            p.setVelocity(p.getLocation().getDirection().multiply(1.5));
            p.setVelocity(new Vector(p.getVelocity().getX(), 2.5, p.getVelocity().getZ()));
        }

        if (p != null) {
            if ((e.getTo().getBlock().getRelative(0, -1, 0).getType() == Material.IRON_BLOCK && e.getTo().getBlock().getType() == Material.IRON_PLATE) && !(e.getFrom().getBlock().getRelative(0, -1, 0).getType() == Material.IRON_BLOCK && e.getFrom().getBlock().getType() == Material.IRON_PLATE)) {
                p.setVelocity(p.getLocation().getDirection().multiply(4.5));
                p.setVelocity(new Vector(p.getVelocity().getX(), 1.0, p.getVelocity().getZ()));
                p.playSound(p.getLocation(), Sound.PISTON_EXTEND, 10.0f, 1.0f);
            }
        }
    }
}

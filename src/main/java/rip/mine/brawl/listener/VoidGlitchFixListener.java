package rip.mine.brawl.listener;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import rip.mine.pivot.util.CC;

public class VoidGlitchFixListener implements Listener {

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player entity = e.getPlayer();

        if(entity.isDead()) {
            return;
        }

//        if (e.getTo().getBlockY() < -2) {
        if (e.getTo().getBlockY() < 20) {
            if (entity.getWorld().getEnvironment() == World.Environment.THE_END || entity.getGameMode() == GameMode.CREATIVE || entity.hasMetadata("build")) {
                return;
            }
            Location destination = Bukkit.getWorld("world").getSpawnLocation();
            if (destination == null) {
                return;
            }

            entity.damage(10000);
        }
    }
}

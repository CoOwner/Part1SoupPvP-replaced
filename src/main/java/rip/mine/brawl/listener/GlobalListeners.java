package rip.mine.brawl.listener;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import rip.mine.brawl.region.RegionUtil;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Created by Chris
 * Date: 19/09/2020
 * Time: 21:48
 */
public class GlobalListeners implements Listener {

    @EventHandler
    public void onFlow(BlockFromToEvent event) {
        int id = event.getBlock().getTypeId();
        if (id == 8 || id == 9) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPotionSplash(PotionSplashEvent event) {
        Player shooter = (Player) event.getPotion().getShooter();

        if (RegionUtil.inSpawn(shooter.getLocation())) {
            shooter.updateInventory();
            shooter.sendMessage(ChatColor.RED + "You cannot launch debuffs from inside spawn!");
            event.setCancelled(true);
        }
    }

}

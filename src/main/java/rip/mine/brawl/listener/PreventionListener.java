package rip.mine.brawl.listener;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.inventory.ItemStack;
import rip.mine.pivot.util.CC;

import java.util.EnumSet;


/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/18/2020.
 */
public class PreventionListener implements Listener {

    private static final EnumSet<Material> DISALLOWED_MATERIALS = EnumSet.of(
            Material.WHEAT, Material.SOIL, Material.MELON_SEEDS
    );

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() == Action.PHYSICAL && DISALLOWED_MATERIALS.contains(event.getClickedBlock().getType())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onVehicleExitEvent(VehicleExitEvent event) {
        if (event.getVehicle() instanceof Horse) {
            Horse horse = (Horse) event.getVehicle();
            if (horse.getPassenger() instanceof Player) {
                Player player = (Player) horse.getPassenger();
                player.sendMessage(ChatColor.RED + "Your horse has been removed as you have left it.");
                horse.remove();
            }
        }
    }

    @EventHandler
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if(event.getEntityType() == EntityType.FIREBALL) return;
        if (event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.CUSTOM) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockIgnite(BlockIgniteEvent event) {
        if (event.getCause() == BlockIgniteEvent.IgniteCause.LIGHTNING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (!event.getPlayer().hasPermission("build.access") || !event.getPlayer().hasMetadata("build") || event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
//            player.sendMessage(CC.B_RED + "Hey! " + CC.GRAY + "Sorry, but you can't break that block here.");
            player.sendMessage(CC.D_RED + "Error: " + CC.RED + "You have build mode disabled, enable it with /build.");
        }
    }

    @EventHandler
    public void onPlayerBucketEmpty(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        Material bucket = event.getBucket();

        if (bucket.toString().contains("LAVA")) {
            if (!event.getPlayer().hasPermission("build.access") || !event.getPlayer().hasMetadata("build") || event.getPlayer().getGameMode() != GameMode.CREATIVE) {
                event.setCancelled(true);
//            player.sendMessage(CC.B_RED + "Hey! " + CC.GRAY + "Sorry, but you can't break that block here.");
                player.sendMessage(CC.D_RED + "Error: " + CC.RED + "You have build mode disabled, enable it with /build.");
            }
        }

        if (bucket.toString().contains("WATER")) {
            if (!event.getPlayer().hasPermission("build.access") || !event.getPlayer().hasMetadata("build") || event.getPlayer().getGameMode() != GameMode.CREATIVE) {
                event.setCancelled(true);
//            player.sendMessage(CC.B_RED + "Hey! " + CC.GRAY + "Sorry, but you can't break that block here.");
                player.sendMessage(CC.D_RED + "Error: " + CC.RED + "You have build mode disabled, enable it with /build.");
            }
        }

    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        if (!event.getPlayer().hasPermission("build.access") || !event.getPlayer().hasMetadata("build") || event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
//            player.sendMessage(CC.B_RED + "Hey! " + CC.GRAY + "Sorry, but you can't use that here");
//            player.sendMessage(CC.B_RED + "Hey! " + CC.GRAY + "Sorry, but you can't place that block here.");
            player.sendMessage(CC.D_RED + "Error: " + CC.RED + "You have build mode disabled, enable it with /build.");
        }
    }

    @EventHandler
    public void onBlockBurn(BlockBurnEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) || event.getEntity().getType() != EntityType.ITEM_FRAME) {
            return;
        }


        event.setCancelled(true);
    }

    @EventHandler
    public void onBlockFade(BlockFadeEvent event) {
        event.setCancelled(true);
    }

    /* REGEN SHIT
    @EventHandler
    public void onEntityRegainHealth(EntityRegainHealthEvent e) {
        if (e.getRegainReason() != EntityRegainHealthEvent.RegainReason.MAGIC
                && e.getRegainReason() != EntityRegainHealthEvent.RegainReason.MAGIC_REGEN
                && e.getRegainReason() != EntityRegainHealthEvent.RegainReason.REGEN)
            e.setCancelled(true);
    }
     */

    @EventHandler
    public void craftItem(PrepareItemCraftEvent event) {
        if(event.getView().getPlayer() instanceof Player) {
            event.getInventory().setResult(new ItemStack(Material.AIR));
        }
    }

    @EventHandler
    public void onArrowStrike(ProjectileHitEvent event) {
        if (event.getEntity() instanceof Arrow) {
            event.getEntity().remove();
        }
    }

    @EventHandler
    public void onBlockForm(BlockFormEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onExplosionPrime(ExplosionPrimeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onLeavesDecay(LeavesDecayEvent event) {
        event.setCancelled(true);
    }

}
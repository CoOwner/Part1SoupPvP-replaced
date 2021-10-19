package rip.mine.brawl.listener;

import org.bukkit.ChatColor;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.region.Tag;
import rip.mine.brawl.util.PlayerSoupEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Created by Chris
 * Date: 29/03/2020
 * Time: 03:47
 */
public class KitListener implements Listener {

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent e) {
        Player player = e.getPlayer();
        ItemStack item = player.getItemInHand();
        Material mat = item.getType();
        if ((e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) || mat != Material.MUSHROOM_SOUP) {
            return;
        }

        if(item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            // Disallow eating soups with display names
            return;
        }

        ItemStack bowl = new ItemStack(Material.BOWL, 1);
        double health = player.getHealth();

        if(health > 20.0 && player.getMaxHealth() == 80) {
            e.setCancelled(true);
            return;
        }

        if (health != 20.0) {
            double nhealth = health + 7.0;
            if (nhealth > 20.0) {
                nhealth = 20.0;
            }
            Bukkit.getPluginManager().callEvent(new PlayerSoupEvent(player, nhealth));
            player.setHealth(nhealth);
            e.setCancelled(true);

            if (player.hasMetadata("kitpvp.nobowls")) { //autodrop
                player.getInventory().setItem(player.getInventory().getHeldItemSlot(), new ItemStack(Material.AIR));
            } else {
                player.getInventory().setItem(player.getInventory().getHeldItemSlot(), bowl);
            }

            return;
        }
        int food = player.getFoodLevel();
        if (food == 20) {
            return;
        }
        int nfood = food + 7;
        player.setFoodLevel(Math.min(nfood, 20));
        e.setCancelled(true);
        Bukkit.getPluginManager().callEvent(new PlayerSoupEvent(player, health));

        if (player.hasMetadata("kitpvp.nobowls")) { //autodrop
            player.getInventory().setItem(player.getInventory().getHeldItemSlot(), new ItemStack(Material.AIR));
        } else {
            player.getInventory().setItem(player.getInventory().getHeldItemSlot(), bowl);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        KitPvPProfile pd = KitPvPProfile.getByPlayer(e.getPlayer());
        pd.setCurrentKit(null);
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent e) {
        e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    public void onItemDamage(PlayerItemDamageEvent e) {
        if (30 < ThreadLocalRandom.current().nextInt(100)) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onWeather(WeatherChangeEvent e) {
        e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if (event.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL) {
            if (Tag.SPAWN.isTagged(event.getTo()) && !Tag.SPAWN.isTagged(event.getFrom())) {
                Player player = event.getPlayer();
                player.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "Invalid Pearl! " + ChatColor.YELLOW + "You cannot Enderpearl into spawn!");
                player.getInventory().addItem(new ItemStack(Material.ENDER_PEARL, 1));
                player.updateInventory();
                event.setCancelled(true);
            }
        }
    }


    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDropItemEvent(PlayerDropItemEvent e) {
        Material type = e.getItemDrop().getItemStack().getType();
        if (type == Material.BOWL || type == Material.GLASS_BOTTLE) {
//            e.getItemDrop().remove();
            new BukkitRunnable() {
                @Override
                public void run() {
                    for (int i = 0; i < 4; ++i) {
                        e.getItemDrop().remove();
                    }
                }
//            }.runTaskLater(Brawl.getInstance(), 2L);
            }.runTaskLater(Brawl.getInstance(), 2L);
        } else if (type == Material.MUSHROOM_SOUP) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    for (int i = 0; i < 4; ++i) {
                        e.getItemDrop().remove();
                    }
                }
            }.runTaskLater(Brawl.getInstance(), 250L);
        } else if(type.name().endsWith("_HELMET") || type.name().endsWith("_CHESTPLATE") || type.name().endsWith("_LEGGINGS") || type.name().endsWith("_BOOTS")) {
            e.getItemDrop().remove();
        } else {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemPickup(PlayerPickupItemEvent e) {
        Material type = e.getItem().getItemStack().getType();
        KitPvPProfile pd = KitPvPProfile.getByPlayer(e.getPlayer());

        if (pd.getCurrentKit() != null && (pd.getCurrentKit().getName().equalsIgnoreCase("Barbarian") || pd.getCurrentKit().getName().equalsIgnoreCase("Tank"))) {
            if (type != Material.MUSHROOM_SOUP) {
                e.setCancelled(true);
            }
        }

        if (type == Material.MUSHROOM_SOUP
                || type.name().endsWith("_HELMET")
                || type.name().endsWith("_BOOTS")) {
            return;
        }

        e.setCancelled(true);
    }
}

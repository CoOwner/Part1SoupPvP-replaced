package rip.mine.brawl.killstreak.impl;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.util.Vector;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.spartan.util.ItemBuilder;

import java.util.UUID;

public class EggStrikeKillStreak extends KillStreak implements Listener {

    private static final int[] CHUNK_OFFSET = {
            -1, 0, 1
    };

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            ItemStack item = player.getItemInHand();

            if(this.isSame(item, this.getItem())) {
                event.setCancelled(true);

                if(item.getAmount() <= 1) {
                    player.setItemInHand(null);
                } else {
                    item.setAmount(item.getAmount() - 1);
                }

                player.updateInventory();

                Location playerLoc = player.getLocation().clone().add(0, 40, 0);

                for(int x : CHUNK_OFFSET) {
                    for(int z : CHUNK_OFFSET) {
                        Location loc = playerLoc.clone();
                        loc.setX(playerLoc.getBlockX() + x);
                        loc.setZ(playerLoc.getZ() + z);

                        Entity entity = player.getWorld().spawnEntity(loc, EntityType.EGG);
                        entity.setMetadata("owner", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId().toString()));
                        entity.setVelocity(new Vector(0, 0.5, 0));
                    }
                }
            }
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        if(projectile.hasMetadata("owner")) {
            UUID uuid = UUID.fromString(event.getEntity().getMetadata("owner").get(0).asString());
            Player hitter = Bukkit.getPlayer(uuid);

            for(Entity entity : projectile.getLocation().getWorld().getNearbyEntities(projectile.getLocation(), 2, 2, 2)) {
                if(entity instanceof Player) {
                    Player player = (Player) entity;

                    if(player.getUniqueId().equals(uuid)) {
                        continue;
                    }

                    player.damage(4.0, hitter);
                }
            }
        }
    }

    @Override
    public ItemStack getItem() {
        return ItemBuilder.of(Material.EGG)
                .name(ChatColor.GOLD + "Egg Strike" + ChatColor.GRAY + " (Right Click)")
                .build();
    }

    @Override
    public String getDisplayMessage() {
        return "Egg Strike";
    }

    @Override
    public int getStreak() {
        return 30;
    }
}

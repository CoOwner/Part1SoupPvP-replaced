package rip.mine.brawl.killstreak.impl;

import com.google.common.collect.Lists;
import org.bukkit.*;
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
import rip.mine.brawl.region.RegionUtil;
import rip.mine.spartan.util.ItemBuilder;

import java.util.List;
import java.util.UUID;

public class EggStrikeKillStreak extends KillStreak implements Listener {

    private static final int[] OFFSET = {
            -3, -2, -1, 0, 1, 2, 3
    };

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            ItemStack item = player.getItemInHand();

            if(this.isSame(item, this.getItem()) && !RegionUtil.inSpawn(player)) {
                player.setMetadata("egg_strike", new FixedMetadataValue(Brawl.getInstance(), null));
            }
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        if(projectile.hasMetadata("owner")) {
            UUID uuid = UUID.fromString(event.getEntity().getMetadata("owner").get(0).asString());
            Player hitter = Bukkit.getPlayer(uuid);
            List<UUID> hit = Lists.newArrayList();

            for(Entity entity : projectile.getLocation().getWorld().getNearbyEntities(projectile.getLocation(), 2, 2, 2)) {
                if(entity instanceof Player) {
                    Player player = (Player) entity;

                    if (RegionUtil.inSpawn(hitter) || hitter.getGameMode() == GameMode.CREATIVE) {
                        return;
                    }

                    if(hit.contains(player.getUniqueId()) || player.getUniqueId().equals(uuid)) {
                        continue;
                    }

                    player.damage(0);
                    player.setHealth(Math.min(player.getHealth() - 4.0, 0));

                    hit.add(player.getUniqueId());
                }
            }
        } else if(projectile.getShooter() != null && projectile.getShooter() instanceof Player) {
            Player player = (Player) projectile.getShooter();

            if(player.hasMetadata("egg_strike")) {
                player.removeMetadata("egg_strike", Brawl.getInstance());

                Location landLoc = projectile.getLocation().clone().add(0, 40, 0);

                for(int x : OFFSET) {
                    for(int z : OFFSET) {
                        Location loc = landLoc.clone();
                        loc.setX(landLoc.getBlockX() + x);
                        loc.setZ(landLoc.getBlockZ() + z);

                        Entity entity = projectile.getWorld().spawnEntity(loc, EntityType.EGG);
                        entity.setMetadata("owner", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId().toString()));
                        entity.setVelocity(new Vector(0, 0.5, 0));
                    }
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
        return 35;
    }
}

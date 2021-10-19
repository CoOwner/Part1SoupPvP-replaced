package rip.mine.brawl.killstreak.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.spartan.util.ItemBuilder;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class SnowBombsKillStreak extends KillStreak implements Listener {

    private static final int SIZE = 4;

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            ItemStack item = player.getItemInHand();

            if(this.isSame(item, this.getItem()) && !RegionUtil.inSpawn(player)) {
                player.setMetadata("snow_bombs", new FixedMetadataValue(Brawl.getInstance(), null));
            }
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        if(projectile.getShooter() != null && projectile.getShooter() instanceof Player) {
            Player player = (Player) projectile.getShooter();

            if(player.hasMetadata("snow_bombs")) {
                player.removeMetadata("snow_bombs", Brawl.getInstance());

                Location landLoc = projectile.getLocation();

                int orgX = landLoc.getBlockX();
                int orgY = landLoc.getBlockY();
                int orgZ = landLoc.getBlockZ();

                List<Block> blocks = Lists.newArrayList();

                for(int x = orgX - SIZE; x <= orgX + SIZE; x++) {
                    for(int y = orgY; y <= orgY + SIZE; y++) {
                        for(int z = orgZ - SIZE; z <= orgZ + SIZE; z++) {
                            Block block = landLoc.getWorld().getBlockAt(x, y, z);

                            if(block.getType() == Material.AIR && ThreadLocalRandom.current().nextInt(100) > 70) {
                                block.setTypeIdAndData(Material.WEB.getId(), (byte) 0, true);
                                block.setMetadata("damage", new FixedMetadataValue(Brawl.getInstance(), null));

                                blocks.add(block);
                            }
                        }
                    }
                }

                new BukkitRunnable() {

                    int time = 0;

                    @Override
                    public void run() {
                        if(this.time >= 5) {
                            blocks.forEach(block -> {
                                block.setType(Material.AIR);
                                block.removeMetadata("damage", Brawl.getInstance());
                            });

                            cancel();
                            return;
                        }

                        for(Player online : Bukkit.getOnlinePlayers()) {
                            if(online.getUniqueId().equals(player.getUniqueId())) {
                                continue;
                            }

                            Block below = online.getLocation().getBlock();
                            Block above = below.getLocation().clone().add(0, 1, 0).getBlock();

                            if(below.hasMetadata("damage") && below.getType() == Material.WEB
                                    || above.hasMetadata("damage") && above.getType() == Material.WEB) {
                                player.damage(0); // hit animation
                                player.setHealth(Math.min(player.getHealth() - 6.0, 0));
                            }
                        }

                        this.time++;
                    }
                }.runTaskTimer(Brawl.getInstance(), 20L, 20L);
            }
        }
    }

    @Override
    public ItemStack getItem() {
        return ItemBuilder.of(Material.SNOW_BALL)
                .name(ChatColor.GOLD + "Snow Bomb" + ChatColor.GRAY + " (Right Click)")
                .build();
    }

    @Override
    public String getDisplayMessage() {
        return "Snow Bomb";
    }

    @Override
    public int getStreak() {
        return 60;
    }
}

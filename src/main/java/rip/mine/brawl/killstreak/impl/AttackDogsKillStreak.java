package rip.mine.brawl.killstreak.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.util.ItemBuilder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AttackDogsKillStreak extends KillStreak implements Listener {

    private final Map<UUID, List<Wolf>> wolfs = Maps.newHashMap();

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() == Action.RIGHT_CLICK_BLOCK) {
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

                Player closest = null;
                double lastDistance = 0;

                for(Entity entity : player.getNearbyEntities(10, 10, 10)) {
                    if(!(entity instanceof Player)) {
                        continue;
                    }

                    Player possiblePlayer = (Player) entity;

                    if(player.getUniqueId().equals(possiblePlayer.getUniqueId())) {
                        continue;
                    }

                    double possibleNewDistance = player.getLocation().distance(possiblePlayer.getLocation());

                    if(closest == null) {
                        closest = possiblePlayer;
                        lastDistance = possibleNewDistance;
                        continue;
                    }

                    if(possibleNewDistance < lastDistance) {
                        closest = possiblePlayer;
                        lastDistance = possibleNewDistance;
                    }
                }

                for(int i = 0; i < 5; i++) {
                    Entity entity = player.getWorld().spawnEntity(player.getLocation(), EntityType.WOLF);
                    entity.setMetadata("owner", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId().toString()));
                    entity.setCustomName(CC.BLUE + player.getName() + "'s Dog");

                    ((Wolf) entity).addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2));
                    ((Wolf) entity).addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 3));

                    if(closest != null) {
                        ((Wolf) entity).setTarget(closest);
                    }

                    this.wolfs.computeIfAbsent(player.getUniqueId(), key -> Lists.newArrayList()).add((Wolf) entity);
                }

                new BukkitRunnable() {

                    @Override
                    public void run() {
                        List<Wolf> wolfList = wolfs.get(player.getUniqueId());

                        if(wolfList == null || wolfList.isEmpty()) {
                            cancel();
                            return;
                        }

                        for(Wolf wolf : wolfList) {
                            if(wolf.getTarget() == null) {
                                Player closest = null;
                                double lastDistance = 0;

                                for(Entity entity : player.getNearbyEntities(10, 10, 10)) {
                                    if(!(entity instanceof Player)) {
                                        continue;
                                    }

                                    Player possiblePlayer = (Player) entity;

                                    if(player.getUniqueId().equals(possiblePlayer.getUniqueId())) {
                                        continue;
                                    }

                                    double possibleNewDistance = player.getLocation().distance(possiblePlayer.getLocation());

                                    if(closest == null) {
                                        closest = possiblePlayer;
                                        lastDistance = possibleNewDistance;
                                        continue;
                                    }

                                    if(possibleNewDistance < lastDistance) {
                                        closest = possiblePlayer;
                                        lastDistance = possibleNewDistance;
                                    }
                                }

                                if(closest != null) {
                                    wolf.setTarget(closest);
                                }
                            }
                        }
                    }
                }.runTaskTimer(Brawl.getInstance(), 60L, 60L);
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof Wolf && event.getDamager() instanceof Player) {
            Wolf wolf = (Wolf) event.getEntity();
            Player player = (Player) event.getDamager();

            if(wolf.hasMetadata("owner") && UUID.fromString(wolf.getMetadata("owner").get(0).asString()).equals(player.getUniqueId())) {
                event.setCancelled(true);
                player.sendMessage(ChatColor.RED + "You cannot damage your own creatures.");
            }
        } else if(event.getEntity() instanceof Player && event.getDamager() instanceof Wolf) {
            Player player = (Player) event.getEntity();
            Wolf wolf = (Wolf) event.getDamager();

            event.setCancelled(true);

            if(wolf.hasMetadata("owner")) {
                Player owner = Bukkit.getPlayer(UUID.fromString(wolf.getMetadata("owner").get(0).asString()));

                if(owner != null) {
                    player.damage(4, owner);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        this.removeDogs(event.getEntity());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.removeDogs(event.getPlayer());
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        Entity entity = event.getEntity();

        if(event.getEntity() instanceof Wolf && event.getEntity().hasMetadata("owner")) {
            Player player = Bukkit.getPlayer(UUID.fromString(event.getEntity().getMetadata("owner").get(0).asString()));
            Player killer = ((Wolf) entity).getKiller();

            if(player != null && killer != null) {
                List<Wolf> wolfList = this.wolfs.get(player.getUniqueId());

                if(wolfList != null) {
                    wolfList.removeIf(wolf -> wolf.getEntityId() == event.getEntity().getEntityId());
                }

                player.sendMessage(CC.PRIMARY + killer.getName() + CC.SECONDARY + " has killed one of your dogs!");
            }
        }
    }

    @EventHandler
    public void onEntityTarget(EntityTargetEvent event) {
        if(event.getEntity() instanceof Wolf
                && event.getTarget() instanceof Player
                && event.getEntity().hasMetadata("owner")
                && UUID.fromString(event.getEntity().getMetadata("owner").get(0).asString()).equals(event.getTarget().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    private void removeDogs(Player player) {
        List<Wolf> wolfs = this.wolfs.remove(player.getUniqueId());

        if(wolfs != null) {
            wolfs.stream().filter(Wolf::isValid).forEach(Wolf::remove);
        }
    }

    @Override
    public ItemStack getItem() {
        return ItemBuilder.of(Material.MONSTER_EGG)
                .name(ChatColor.GOLD + "Attack Dogs" + ChatColor.GRAY + " (Right Click)")
                .data((short) 95)
                .build();
    }

    @Override
    public String getDisplayMessage() {
        return "Attack Dogs";
    }

    @Override
    public int getStreak() {
        return 20;
    }
}

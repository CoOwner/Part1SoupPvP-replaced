package rip.mine.brawl.killstreak.impl;

import com.google.common.collect.Lists;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.pivot.util.CC;
import rip.mine.pivot.util.Msg;
import rip.mine.spartan.util.ItemBuilder;

import java.util.List;
import java.util.UUID;

public class NukeKillStreak extends KillStreak implements Listener {

    private final List<UUID> users = Lists.newArrayList();

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        if(this.isSame(event.getItemDrop().getItemStack(), this.getItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            ItemStack item = player.getItemInHand();

            if(this.isSame(item, this.getItem()) && !this.users.contains(player.getUniqueId()) && !RegionUtil.inSpawn(player)) {
                event.setCancelled(true);

                item.setDurability((short) 10);

                player.updateInventory();

                this.users.add(player.getUniqueId());

                new BukkitRunnable() {

                    int time = 15;

                    @Override
                    public void run() {
                        if (this.time <= 0) {
                            int amount = 0;

                            for (Entity entity : player.getNearbyEntities(30, 30, 30)) {
                                if (entity instanceof Player) {
                                    Player nearby = (Player) entity;

                                    if (nearby.getGameMode() == GameMode.SURVIVAL && !RegionUtil.inSpawn(nearby)) {
                                        nearby.damage(100, player);
                                        amount++;
                                    }
                                }
                            }

                            if (amount >= 10) {
                                Msg.sendMessage("&c&lCHAOS! " + player.getName() + "'s M.O.A.B. killed " + amount + " players");
                            } else if (amount >= 1){
                                Msg.sendMessage("&a&lNuke attack hit! " + amount + (amount == 1 ? " target eliminated" : " targets eliminated") + "!");
                            } else {
                                Msg.sendMessage("&c&lMission Failed! &a&l0 targets were eliminated.");
                            }

                            player.getInventory().removeItem(item);
                            player.updateInventory();

                            users.remove(player.getUniqueId());

                            cancel();
                            return;
                        }

                        if (this.time >= 13) {
                            Msg.sendMessage(CC.BD_GREEN + player.getName() + "&2&l's M.O.A.B. dropping in " + this.time + ' ' + "seconds" + '!');
                        } else if (this.time >= 11) {
                            Msg.sendMessage(CC.B_GOLD + player.getName() + "&6&l's M.O.A.B. dropping in " + this.time + ' ' + "seconds" + '!');
                        } else if (this.time >= 8) {
                            Msg.sendMessage(CC.B_YELLOW + player.getName() + "&e&l's M.O.A.B. dropping in " + this.time + ' ' + "seconds" + '!');
                        } else if (this.time >= 6) {
                            Msg.sendMessage(CC.B_RED + player.getName() + "&c&l's M.O.A.B. dropping in " + this.time + ' ' + "seconds" + '!');
                        } else if (this.time >= 2) {
                            Msg.sendMessage(CC.BD_RED + player.getName() + "&4&l's M.O.A.B. dropping in " + this.time + ' ' + "seconds" + '!');
                        } else {
                            Msg.sendMessage(CC.BD_RED + player.getName() + "&4&l's M.O.A.B. dropping in " + this.time + ' ' + "second" + '!');
                    }

                        if (this.time == 1) {
                            Msg.sendMessage("&4&lNuke attack incoming!");
                        }

                        player.getWorld().spawnEntity(player.getLocation(), EntityType.FIREWORK);
//                        player.getWorld().playSound(player.getLocation(), Sound.ITEM_PICKUP, 20f, 20f);

                        this.time--;
                    }
                }.runTaskTimer(Brawl.getInstance(), 20L, 20L);
            }
        }
    }

    @Override
    public ItemStack getItem() {
        return ItemBuilder.of(Material.INK_SACK)
                .name(ChatColor.GOLD + "Nuke" + ChatColor.GRAY + " (Right Click)")
                .data((short) 8)
                .build();
    }

    @Override
    public String getDisplayMessage() {
        return "Nuke";
    }

    @Override
    public int getStreak() {
        return 100;
    }
}

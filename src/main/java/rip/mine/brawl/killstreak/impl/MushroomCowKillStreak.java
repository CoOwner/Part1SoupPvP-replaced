package rip.mine.brawl.killstreak.impl;

import com.google.common.collect.Maps;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.MushroomCow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Map;
import java.util.UUID;

public class MushroomCowKillStreak extends KillStreak implements Listener {

    private final Map<UUID, MushroomCow> cows = Maps.newHashMap();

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

                Entity entity = player.getWorld().spawnEntity(player.getLocation(), EntityType.MUSHROOM_COW);
                entity.setMetadata("owner", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId().toString()));
                entity.setCustomName(CC.BLUE + player.getName() + "'s Cow");

                MushroomCow cow = (MushroomCow) entity;

                cow.setTarget(player);
                cow.setMaxHealth(20 * 100);
                cow.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 2));

                this.cows.put(player.getUniqueId(), cow);
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof MushroomCow && event.getDamager() instanceof Player) {
            MushroomCow wolf = (MushroomCow) event.getEntity();
            Player player = (Player) event.getDamager();

            if(wolf.hasMetadata("owner") && UUID.fromString(wolf.getMetadata("owner").get(0).asString()).equals(player.getUniqueId())) {
                event.setCancelled(true);
                player.sendMessage(ChatColor.RED + "You cannot damage your own cow.");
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

        if(event.getEntity() instanceof MushroomCow && event.getEntity().hasMetadata("owner")) {
            Player player = Bukkit.getPlayer(UUID.fromString(event.getEntity().getMetadata("owner").get(0).asString()));
            Player killer = ((MushroomCow) entity).getKiller();

            if(player != null && killer != null) {
                player.sendMessage(CC.PRIMARY + killer.getName() + CC.SECONDARY + " has killed your mushroom cow!");
            }
        }
    }

    private void removeDogs(Player player) {
        MushroomCow cow = this.cows.remove(player.getUniqueId());

        if(cow != null && cow.isValid()) {
            cow.remove();
        }
    }

    @Override
    public ItemStack getItem() {
        return ItemBuilder.of(Material.MONSTER_EGG)
                .name(ChatColor.GOLD + "Mushroom Cow" + ChatColor.GRAY + " (Right Click)")
                .data((short) 96)
                .build();
    }

    @Override
    public String getDisplayMessage() {
        return "Mushroom Cow";
    }

    @Override
    public int getStreak() {
        return 30;
    }
}

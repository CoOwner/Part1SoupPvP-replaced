package rip.mine.brawl.killstreak.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PotionEffectAddEvent;
import org.bukkit.event.entity.PotionEffectExpireEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.pivot.util.ItemBuilder;
import rip.mine.pivot.util.Tasks;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Speed3KillStreak extends KillStreak implements Listener {

    private final List<UUID> updateEffects = Lists.newArrayList();

    @EventHandler
    public void onPotionEffectExpire(PotionEffectExpireEvent event) {
        LivingEntity entity = event.getEntity();

        if(entity instanceof Player && this.updateEffects.contains(entity.getUniqueId())) {
            Kit kit = KitPvPProfile.getByUuid(entity.getUniqueId()).getCurrentKit();

            if(kit != null) {
                Tasks.run(() -> {
                    for(PotionEffect potionEffect : kit.getPotionEffects()) {
                        entity.addPotionEffect(potionEffect, true);
                    }
                });
            }
        }
    }

    @EventHandler
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();

        if(this.isSame(item, this.getItem())) {
            Player player = event.getPlayer();
            this.updateEffects.add(player.getUniqueId());
            player.removePotionEffect(PotionEffectType.SPEED);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.removeEffect(event.getPlayer());
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        this.removeEffect(event.getEntity());
    }

    private void removeEffect(Player player) {
        this.updateEffects.remove(player.getUniqueId());
    }

    @Override
    public ItemStack getItem() {
        ItemStack potItem = new ItemBuilder(Material.POTION)
                .setName(ChatColor.GOLD + "Speed 3" + ChatColor.GRAY + " (Drink)")
                .get();

        PotionMeta potionMeta = (PotionMeta) potItem.getItemMeta();
        potionMeta.setMainEffect(PotionEffectType.SPEED);
        potionMeta.addCustomEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 60 * 5, 2), true);
        potItem.setItemMeta(potionMeta);

        return potItem;
    }

    @Override
    public String getDisplayMessage() {
        return "Speed 3";
    }

    @Override
    public int getStreak() {
        return 40;
    }
}

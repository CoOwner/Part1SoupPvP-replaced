package rip.mine.brawl.killstreak.impl;

import com.google.common.collect.Maps;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PotionEffectExpireEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.pivot.util.CC;
import rip.mine.pivot.util.Tasks;

import java.util.Map;
import java.util.UUID;

public class Speed3KillStreak extends KillStreak implements Listener {

    private static final PotionEffect POTION_EFFECT = new PotionEffect(PotionEffectType.SPEED, 20 * 60 * 5, 3);

    private final Map<UUID, PotionEffect> oldPotionEffect = Maps.newHashMap();

    @EventHandler
    public void onPotionEffectExpire(PotionEffectExpireEvent event) {
        LivingEntity entity = event.getEntity();

        if(entity instanceof Player) {
            PotionEffect effect = this.oldPotionEffect.get(entity.getUniqueId());

            if(effect != null && event.getEffect().getType().getName().equals(effect.getType().getName())) {
                Tasks.run(() -> entity.addPotionEffect(effect));
            }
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
        this.oldPotionEffect.remove(player.getUniqueId());
    }

    @Override
    public void onActivate(Player player) {
        player.getActivePotionEffects().stream()
                .filter(effect -> effect.getType() == PotionEffectType.SPEED)
                .findFirst()
                .ifPresent(effect -> this.oldPotionEffect.put(player.getUniqueId(), effect));

        player.addPotionEffect(POTION_EFFECT);
        player.sendMessage(CC.SECONDARY + "You've received Regeneration V for 30 seconds.");
    }

    @Override
    public ItemStack getItem() {
        return null;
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

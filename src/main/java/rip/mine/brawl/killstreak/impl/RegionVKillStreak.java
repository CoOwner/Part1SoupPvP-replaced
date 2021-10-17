package rip.mine.brawl.killstreak.impl;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.pivot.util.CC;

public class RegionVKillStreak extends KillStreak {

    private static final PotionEffect POTION_EFFECT = new PotionEffect(PotionEffectType.REGENERATION, 20 * 30, 5);

    @Override
    public void onActivate(Player player) {
        player.addPotionEffect(POTION_EFFECT);
        player.sendMessage(CC.SECONDARY + "You've received Regeneration V for 30 seconds.");
    }

    @Override
    public ItemStack getItem() {
        return null;
    }

    @Override
    public String getDisplayMessage() {
        return "Regen 5";
    }

    @Override
    public int getStreak() {
        return 10;
    }
}

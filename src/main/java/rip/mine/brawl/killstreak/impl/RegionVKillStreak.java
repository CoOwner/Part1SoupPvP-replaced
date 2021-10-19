package rip.mine.brawl.killstreak.impl;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.pivot.util.ItemBuilder;

public class RegionVKillStreak extends KillStreak {

    @Override
    public ItemStack getItem() {
        ItemStack potItem = new ItemBuilder(Material.POTION)
                .setName(ChatColor.GOLD + "Regen 5" + ChatColor.GRAY + " (Drink)")
                .get();

        PotionMeta potionMeta = (PotionMeta) potItem.getItemMeta();
        potionMeta.setMainEffect(PotionEffectType.REGENERATION);
        potionMeta.addCustomEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 30, 4), true);
        potItem.setItemMeta(potionMeta);

        return potItem;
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

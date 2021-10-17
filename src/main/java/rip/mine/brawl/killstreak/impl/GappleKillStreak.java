package rip.mine.brawl.killstreak.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.pivot.util.CC;

public class GappleKillStreak extends KillStreak {

    private static final ItemStack GOLDEN_APPLE = new ItemStack(Material.GOLDEN_APPLE, 15);

    @Override
    public void onActivate(Player player) {
        player.getInventory().addItem(GOLDEN_APPLE);
        player.updateInventory();

        player.sendMessage(CC.SECONDARY + "You've received 15 golden apples.");
    }

    @Override
    public ItemStack getItem() {
        return null;
    }

    @Override
    public String getDisplayMessage() {
        return "15 Gapples";
    }

    @Override
    public int getStreak() {
        return 15;
    }
}

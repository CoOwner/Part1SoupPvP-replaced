package rip.mine.brawl.killstreak.impl;

import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.spartan.util.ItemBuilder;

public class WitherBowKillStreak extends KillStreak implements Listener {

    @Override
    public void onActivate(Player player) {
        super.onActivate(player);

        int freeSlot = player.getInventory().firstEmpty();

        if(freeSlot == -1) {
            ItemStack[] content = player.getInventory().getContents();

            for(int i = 0; i < content.length; i++) {
                ItemStack stack = content[i];

                if(stack != null && stack.getType().getId() == 282) {
                    freeSlot = i;
                    break;
                }
            }
        }

        player.getInventory().setItem(freeSlot, new ItemStack(Material.ARROW));
        player.updateInventory();
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof Player && event.getDamager() instanceof Arrow) {
            Arrow arrow = (Arrow) event.getDamager();

            if(arrow.getShooter() instanceof Player) {
                Player shooter = (Player) arrow.getShooter();

                if(this.isSame(shooter.getItemInHand(), this.getItem())) {
                    Player player = (Player) event.getEntity();

                    player.getWorld().playSound(player.getLocation(), Sound.EXPLODE, 1, 1);
                    player.getWorld().playEffect(player.getLocation(), Effect.EXPLOSION_HUGE, 2);

                    Vector velocity = player.getLocation().toVector()
                            .subtract(shooter.getLocation().toVector())
                            .setY(1.9);

                    player.setVelocity(velocity);
                }
            }
        }
    }

    @Override
    public ItemStack getItem() {
        return ItemBuilder.of(Material.BOW)
                .name(ChatColor.GOLD + "Wither Bow")
                .enchant(Enchantment.ARROW_INFINITE, 1)
                .build();
    }

    @Override
    public String getDisplayMessage() {
        return "Wither Bow";
    }

    @Override
    public int getStreak() {
        return 70;
    }
}

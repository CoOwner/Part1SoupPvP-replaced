package rip.mine.brawl.killstreak.impl;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.spartan.util.ItemBuilder;

public class FullRepair2KillStreak extends KillStreak implements Listener {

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

                for(ItemStack content : player.getInventory().getContents()) {
                    if(content != null && content.getType().getMaxDurability() > 0) {
                        content.setDurability((short) 0);
                    }
                }

                for(ItemStack content : player.getInventory().getArmorContents()) {
                    if(content != null && content.getType().getMaxDurability() > 0) {
                        content.setDurability((short) 0);
                    }
                }

                player.sendMessage(ChatColor.YELLOW + "You have repaired all items in your inventory.");
                player.updateInventory();
            }
        }
    }

    @Override
    public ItemStack getItem() {
        return ItemBuilder.of(Material.IRON_INGOT)
                .name(ChatColor.GOLD + "Full Repair" + ChatColor.GRAY + " (Right Click)")
                .build();
    }

    @Override
    public String getDisplayMessage() {
        return "Full Repair II";
    }

    @Override
    public int getStreak() {
        return 25;
    }
}

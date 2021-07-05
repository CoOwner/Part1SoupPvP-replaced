package rip.mine.brawl.listener;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.DurationFormatter;

//still testing
public class RepairListener implements Listener {

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item2 = event.getItem();

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (item2 != null
                    && item2.getType() == Material.IRON_INGOT
                    && item2.hasItemMeta()
                    && item2.getItemMeta().hasDisplayName()
                    && item2.getItemMeta().getDisplayName().contains(ChatColor.GRAY + "Full Repair")) {

                for (ItemStack item : player.getInventory().getArmorContents()) {
                    if (item != null) {
                        item.setDurability((short) (Math.min(item.getType().getMaxDurability(), item.getDurability() - 500)));
                    }
                }
            }
        }
        player.getInventory().remove(item2);
        player.getWorld().dropItem(player.getEyeLocation(), new ItemStack(Material.IRON_INGOT));
        player.getWorld().dropItemNaturally(player.getLocation(), item2).setPickupDelay(40);
    }
}

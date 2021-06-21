package rip.mine.brawl.listener;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Sign;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/20/2020.
 */
public class RefillSignListener implements Listener {

    @EventHandler
    public void onSign(SignChangeEvent event) {
        if (event.getLine(0).equalsIgnoreCase("[Soup]") && event.getPlayer().isOp()) {
            event.setLine(0, ChatColor.GOLD + "[Soup]");
            event.setLine(1, "Click here");
            event.setLine(2, "to refill");
            event.setLine(3, "your soups.");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {

            if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                if (event.getClickedBlock().getState() instanceof Sign) {
                    Sign sign = (Sign) event.getClickedBlock().getState();
                    if (sign.getLine(0).equalsIgnoreCase(ChatColor.GOLD + "[Soup]")) {
                        Inventory inventory = Bukkit.createInventory(null, 27, "Refill Station");
                        for (int i = 0; i < inventory.getSize(); i++) {
                            inventory.setItem(i, new ItemStack(Material.MUSHROOM_SOUP));
                        }
                        event.getPlayer().openInventory(inventory);
                    }
                }
            }
        }
    }
}
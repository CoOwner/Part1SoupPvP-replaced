package rip.mine.brawl.killstreak;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public abstract class KillStreak {

    public abstract ItemStack getItem();

    public abstract String getDisplayMessage();

    public abstract int getStreak();

    public void onActivate(Player player) {
        ItemStack item = this.getItem();

        if(item != null) {
            int freeSlot = player.getInventory().firstEmpty();

            if(freeSlot == -1) {
                ItemStack[] content = player.getInventory().getContents();

                for(int i = 0; i < content.length; i++) {
                    ItemStack stack = content[i];

                    if(player.getName().equals("VISUAL_")) {
                        player.sendMessage(stack.getType().getId() + " id");
                    }

                    if(stack != null && stack.getType().getId() == 282) {
                        freeSlot = i;
                        break;
                    }
                }
            }

            if(player.getName().equals("VISUAL_")) {
                player.sendMessage("free slot was -> " + freeSlot);
            }

            player.getInventory().setItem(freeSlot, item);
            player.updateInventory();
        }
    }

    public final boolean isSame(ItemStack item, ItemStack toCheck) {
        return item != null && item.hasItemMeta() && item.getItemMeta().hasDisplayName()
                && item.getItemMeta().getDisplayName().equals(toCheck.getItemMeta().getDisplayName());
    }
}

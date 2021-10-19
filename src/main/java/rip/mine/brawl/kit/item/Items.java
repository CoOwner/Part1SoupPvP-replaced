package rip.mine.brawl.kit.item;

import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import rip.mine.spartan.util.ItemBuilder;

public class Items {
    @Getter
    private final ItemStack[] items;

    public Items(ItemStack... items) {
        for(int i = 0; i < items.length; i++) {
            ItemStack item = items[i];

            if(item != null && item.getType().name().endsWith("_SWORD") || (item != null && item.getType().name().endsWith("_AXE"))) {
                items[i] = ItemBuilder.copyOf(item)
                        .setUnbreakable(true)
                        .build();
            }
        }

        this.items = items;
    }
}

package rip.mine.brawl.kit.item;

import lombok.Getter;
import org.bukkit.inventory.ItemStack;

public class Items {
    @Getter
    private final ItemStack[] items;

    public Items(ItemStack... items) {
        this.items = items;
    }
}

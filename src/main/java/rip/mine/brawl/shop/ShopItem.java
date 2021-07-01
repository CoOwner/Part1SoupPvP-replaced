package rip.mine.brawl.shop;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Created by ScoreBoardAPI devscoreboardapi@gmail.com on 11/1/2020.
 */
@Getter
@AllArgsConstructor
public enum ShopItem {
    //place holder for now till i finish the way i want to do it
    GOLDEN_APPLE(50, Material.GOLDEN_APPLE, Categorys.MISCELLANEOUS, new ItemStack(Material.GOLDEN_APPLE), null);

    private final int coins;
    private final Material displayItem;
    private final Categorys category;
    @Nullable
    private final ItemStack item;
    @Nullable
    private final String command;
}

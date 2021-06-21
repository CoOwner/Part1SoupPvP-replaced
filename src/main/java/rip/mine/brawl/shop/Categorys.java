package rip.mine.brawl.shop;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.util.Collections;
import java.util.List;

/**
 * Created by ScoreBoardAPI devscoreboardapi@gmail.com on 11/1/2020.
 */
@Getter
@AllArgsConstructor
public enum Categorys {

    KIT(1, ChatColor.RED + "Kit", Collections.singletonList(""), Material.DIAMOND_SWORD),
    COSMETICS(4, ChatColor.RED + "Cosmetics", Collections.singletonList(""), Material.IRON_CHESTPLATE),
    PERKS(7, ChatColor.RED + "Perks", Collections.singletonList(""), Material.FEATHER),
    UPGRADES(11, ChatColor.RED + "Upgrades", Collections.singletonList(""), Material.DIAMOND),
    MISCELLANEOUS(15, ChatColor.RED + "Miscellaneous", Collections.singletonList(""), Material.GOLDEN_APPLE);

    private final int buttonSlot;
    private final String displayName;
    private final List<String> description;
    private final Material displayItem;
}

package rip.mine.brawl.kit;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;

@AllArgsConstructor
public enum Rank {
    PRO(Color.ORANGE, "PRO", ChatColor.GOLD, Material.GOLD_INGOT),
    MVP(Color.BLUE, "MVP", ChatColor.BLUE, Material.DIAMOND),
    VIP(Color.GREEN, "VIP", ChatColor.GREEN, Material.EMERALD);

    @Getter
    private final Color color;
    @Getter private final String name;
    @Getter private final ChatColor chatColor;
    @Getter private final Material material;

}


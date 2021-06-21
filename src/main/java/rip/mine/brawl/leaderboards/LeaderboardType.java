package rip.mine.brawl.leaderboards;

import rip.mine.spartan.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;

/**
 * Created by Chris
 * Date: 17/04/2020
 * Time: 23:33
 */
public enum LeaderboardType {

    KILLS("kills", "kills", "kills-leaderboard", 2, 13, ItemBuilder.of(Material.DIAMOND_SWORD).name("&e&lMost Kills").addToLore(" ", "&7Click to view").build()),
    DEATHS("deaths", "deaths", "deaths-leaderboard", 0, 2, ItemBuilder.of(Material.SKULL_ITEM).name("&c&lMost Deaths").addToLore(" ", "&7Click to view").build()),
    ELO("elo", "elo", "elo-leaderboard", 1, 10, ItemBuilder.of(Material.BLAZE_POWDER).name("&a&lHighest Elo").addToLore(" ", "&7Click to view").build()),
    KILLSTREAK("killstreak", "killstreak", "elo-leaderboard", 1, 5, ItemBuilder.of(Material.FEATHER).name("&d&lHighest KillStreak &7(Current)").addToLore(" ", "&7Click to view").build()),
//    KILLSTREAK("killStreak", 5, ItemBuilder.of(Material.FEATHER).name("&d&lHighest KillStreak &7(Current)").lore(" ", "&7Click to view").build()),
    HIGHEST_KILLSTREAK("highestKillStreak", "streak", "killstreak-leaderboard", 0, 16, ItemBuilder.of(Material.EXP_BOTTLE).name("&a&lHighest Streak").addToLore(" ", "&7Click to view").build());

    public static LeaderboardType[] LEADERBOARD_TYPES = LeaderboardType.values();

    private final String objectName;
    private final String niceName;
    private final String holoName;
    private final int npcID;
    private final int slot;
    private final ItemStack item;

    LeaderboardType(String objectName, String niceName, String holoName, int npcID, int slot, ItemStack item) {
        this.objectName = objectName;
        this.niceName = niceName;
        this.holoName = holoName;
        this.npcID = npcID;
        this.item = item;
        this.slot = slot;
    }

    public static LeaderboardType getByName(String name) {
        return Arrays.stream(LeaderboardType.LEADERBOARD_TYPES)
                .filter(type -> type.getObjectName().equalsIgnoreCase(name) || type.name().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public String getHoloName() {
        return this.holoName;
    }

    public int getNpcID() {
        return this.npcID;
    }

    public String getNiceName() {
        return this.niceName;
    }

    public ItemStack getItem() {
        return this.item;
    }

    public int getSlot() {
        return this.slot;
    }

    public String getObjectName() {
        return this.objectName;
    }
}

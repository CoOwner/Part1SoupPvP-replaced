package rip.mine.brawl.util;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.spartan.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Created by Chris
 * Date: 22/03/2020
 * Time: 13:59
 */
public class Items {

    public static ItemStack getKitSelector() {
        return ItemBuilder.of(Material.ENCHANTED_BOOK).name(CC_SOUP.translate("&eKit Selector")).build();
    }

    public static ItemStack getPreviousKit(Player player) {
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());
        return ItemBuilder.of(Material.WATCH).name(CC_SOUP.translate("&ePrevious Kit &7(" + (kitPvPProfile.getPreviousKit() == null ? "None" : kitPvPProfile.getPreviousKit().getName()) + ")")).build();
    }

    public static ItemStack getShop() {
        return ItemBuilder.of(Material.FIREWORK_CHARGE).name("&eCoin Shop").build();
    }

    public static ItemStack getPrivateVault() {
        return ItemBuilder.of(Material.ENDER_CHEST).name(CC_SOUP.translate("&dPrivate Vault")).build();
    }

    public static ItemStack getEventHost() {
        return ItemBuilder.of(Material.NETHER_STAR).name(CC_SOUP.translate("&bEvent Manager &7(Right Click)")).build();
    }

    public static ItemStack getLeaderboards() {
        return ItemBuilder.of(Material.NAME_TAG).name(CC_SOUP.translate("&3" +
                "Leaderboards")).build();
    }

    public static ItemStack getStats(Player player) {
        return ItemBuilder.of(Material.SKULL_ITEM).data((short) 3).name(CC_SOUP.translate("&bStatistics")).build();
    }

    public static ItemStack getEventLeave(Player player) {
        return ItemBuilder.of(Material.INK_SACK).data((short) 14).name(CC_SOUP.translate("&cClick to leave")).build();
    }

    public static ItemStack getMap(Player player) {
        return ItemBuilder.of(Material.PAPER).name(CC_SOUP.translate("&9Map Viewer")).build();
    }
}

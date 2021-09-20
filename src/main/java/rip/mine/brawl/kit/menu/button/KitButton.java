package rip.mine.brawl.kit.menu.button;

import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.KitStats;
import rip.mine.brawl.util.CC;
import lombok.AllArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
//import rip.mine.falcon.Falcon;
//import rip.mine.falcon.profile.Profile;
import rip.mine.spartan.menu.Button;
import rip.mine.bridge.bukkit.BukkitAPI;
import rip.mine.bridge.shared.profile.Profile;
import rip.mine.bridge.shared.ranks.Rank;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class KitButton extends Button {

    private final Kit kit;
    private final String ownKitMsg;
    private final boolean executeClick;

    public KitButton(Kit kit) {
        this(kit, null, true);
    }

    public KitButton(Kit kit, String ownKitMsg, boolean executeClick) {
        this.kit = kit;
        this.ownKitMsg = ownKitMsg;
        this.executeClick = executeClick;
    }

    @Override
    public String getName(Player player) {
        return (player.hasPermission("kit." + kit.getName()) ? ChatColor.GREEN : ChatColor.RED) + kit.getName();
    }

    @Override
    public List<String> getDescription(Player player) {
        List<String> lore = new ArrayList<>();
        lore.add(CC.translate(CC.getSB_BARLONG()));

        /*
        if (!player.hasPermission("kit." + kit.getName())) {
            lore.add(ChatColor.RED + "Cost: " + ChatColor.WHITE + kit.getCost());
            lore.add(CC.getMENU_BAR());

        }*/

        for (String descriptionLine : kit.getDescription()) {
            lore.add(ChatColor.GRAY + descriptionLine);
        }

        /*
        lore.add(CC.getMENU_BAR());
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());
        if (player.hasPermission("kit." + kit.getName())) {
            lore.add(ChatColor.GREEN + ChatColor.BOLD.toString() + ChatColor.UNDERLINE + ChatColor.ITALIC + "Click to select");
        } else {
            if (kitPvPProfile.getCoins() < kit.getCost()) {
                lore.add(ChatColor.RED + "ERROR: " + ChatColor.YELLOW + "Insufficient coins!");
            } else {
                lore.add(ChatColor.RED + ChatColor.BOLD.toString() + ChatColor.UNDERLINE + ChatColor.ITALIC + "Click to purchase");
            }
        }*/

        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());

        lore.add("");
        lore.add(ChatColor.GRAY + " » " + "Kills: " + ChatColor.RESET + kitPvPProfile.getStats(KitStats::getKills, kit));
        lore.add(ChatColor.GRAY + " » " + "Deaths: " + ChatColor.RESET + kitPvPProfile.getStats(KitStats::getDeaths, kit));
        lore.add(ChatColor.GRAY + " » " + "Uses: " + ChatColor.RESET + kitPvPProfile.getStats(KitStats::getUses, kit));


        if (kit.isDisabled()) {
            lore.add("");
            lore.add(ChatColor.DARK_RED + ChatColor.BOLD.toString() + "NOTE:");
            lore.add(ChatColor.YELLOW + "This kit is disabled, but since you have");
            lore.add(ChatColor.YELLOW + "permission to bypass it will still appear");
            lore.add(ChatColor.YELLOW + "for debug purposes.");
        }

        lore.add("");
        lore.add(ChatColor.GRAY + "» " + (player.hasPermission("kit." + kit.getName()) ? ChatColor.GREEN + (this.ownKitMsg != null ? this.ownKitMsg : "Click to select this kit") : ChatColor.RED + "You do not own this kit!") + ChatColor.GRAY + " «");
        lore.add(CC.translate(CC.getSB_BARLONG()));
        return lore;
    }

    @Override
    public Material getMaterial(Player player) {
        return kit.getIcon();
    }

    @Override
    public byte getDamageValue(Player player) {
        return kit.getIconData();
    }

    @Override
    public void clicked(Player player, int i, ClickType clickType) {
        if(!this.executeClick) {
            return;
        }

        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());

        Profile profile = BukkitAPI.getProfile(player.getPlayer());
        Rank r = BukkitAPI.getPlayerRank(player.getPlayer());

        if (player.hasPermission("kit." + kit.getName())) {
            kit.applyKit(player);
            player.closeInventory();
        } else if (!player.hasPermission("kit." + kit.getName())) {
            if (kit.isFree()) {
                player.sendMessage(ChatColor.RED + "Kit is 'free', please contact an admin for this issue. (Line 75 KitButton.java)");
                return;
            }

            if (kitPvPProfile.getCoins() < kit.getCost()) {
                player.sendMessage(ChatColor.RED + "You don't have enough coins for this.");
                return;
            }

            if (kitPvPProfile.getCoins() >= kit.getCost()) {
                if (profile != null) {
                    profile.getPermissions().put("kit." + kit.getName(), String.valueOf(true));

                    player.sendMessage(ChatColor.GOLD + kit.getName() + ChatColor.YELLOW + " has successfully been purchased!");
                    kitPvPProfile.setCoins(kitPvPProfile.getCoins() - kit.getCost());
                }
            }
        }
    }
}
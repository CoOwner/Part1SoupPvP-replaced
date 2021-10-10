package rip.mine.brawl.commands;

import rip.mine.brawl.bounties.menu.BountiesMenu;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.util.CC_SOUP;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.spartan.util.UUIDUtils;

import java.util.UUID;

/**
 * Created by Chris
 * Date: 26/04/2020
 * Time: 02:56
 */
public class BountyCommand {

    @Command(names = {"bountyhunter", "bh", "bounty"}, permission = "")
    public static void bounty(Player sender) {
        new BountiesMenu().openMenu(sender.getPlayer());
        sender.sendMessage(ChatColor.GOLD + "If you wish setting a bounty onto a player, use");
        sender.sendMessage(ChatColor.GRAY + "'/bounty set (player) (amount)'");
    }

    @Command(names = {"bounty help", "bh help" ,"bountyhunter help"}, permission = "")
    public static void bountyHelp(Player sender) {
        sender.sendMessage(" ");
        sender.sendMessage(CC_SOUP.translate("&6&lBounty &7- &fHelp & Info"));
        sender.sendMessage(" ");
        sender.sendMessage(CC_SOUP.translate("&e/bounty &7- &fOpens the active bounties menu"));
        sender.sendMessage(CC_SOUP.translate("&e/bounty help &7- &fShows this help menu"));
        sender.sendMessage(CC_SOUP.translate("&e/bounty check <player> &7- &fCheck a player's bounty"));
        sender.sendMessage(CC_SOUP.translate("&e/bounty set <player> <amount> &7- &fUpdates player's bounty"));
        sender.sendMessage(" ");
    }

    @Command(names = {"bountyhunter set", "bh set", "bounty set"}, permission = "")
    public static void bountySet(Player sender, @Param(name = "target") String name, @Param(name = "amount") int amount) {
        UUID targetUUID = UUIDUtils.uuid(name);
//        Profile targetStarkProfile = Falcon.getInstance().getProfileHandler().getProfile(targetUUID).orElse(null);

        KitPvPProfile targetProfile = KitPvPProfile.getByUuid(targetUUID);

        if (targetProfile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        KitPvPProfile profile = KitPvPProfile.getByUuid(sender.getUniqueId());

        if (amount > profile.getCoins()) {
            sender.sendMessage(ChatColor.RED + "You don't have enough coins to do this!");
            return;
        }

        targetProfile.setBounty(targetProfile.getBounty() + amount);
        targetProfile.save();
//        sender.sendMessage(CC.translate("&eYou have set a bounty of &6" + amount + " &ecoins on " + profile.getBestDisplayRank().getGameColor() + UUIDUtils.name(targetUUID) + "&e."));
    }

    @Command(names = {"bounty check", "bounty info"}, permission = "")
    public static void bountyCheck(Player sender, @Param(name = "target") String name) {
        UUID targetUUID = UUIDUtils.uuid(name);
        KitPvPProfile targetProfile = KitPvPProfile.getByUuid(Bukkit.getOfflinePlayer(name).getUniqueId());

        if (targetProfile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        if (targetProfile.getBounty() < 1) {
            sender.sendMessage(ChatColor.RED + "That player does not have a bounty!");
        }

//        Profile targetStarkProfile = Bridge.getInstance().getProfileHandler().getProfile(targetUUID).orElse(null);
//        sender.sendMessage(CC.translate((targetStarkProfile != null ? targetStarkProfile.getBestDisplayRank().getGameColor() : "") + UUIDUtils.name(targetUUID) + " &ehas a bounty of &d" + targetProfile.getBounty() + "&e."));
    }
}

package rip.mine.brawl.commands;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

/**
 * Created by Chris
 * Date: 18/05/2020
 * Time: 19:29
 */

//Disabled until clans is added back.
public class FocusCommand {

//    @Command(names = {"focus", "target"}, permission = "")
//    public static void focus(Player player, @Param(name = "target") Player target) {
//
//        if (target == player) {
//            player.sendMessage(ChatColor.RED + "You are not able to focus yourself!");
//            return;
//        }
//
//        KitPvPProfile kitPvPProfile = KitPvPProfile.getByPlayer(player);
//        kitPvPProfile.setFocusedUUID(target.getUniqueId());
//        player.sendMessage(ChatColor.DARK_RED.toString() + ChatColor.BOLD + "TARGET LOCKED! " + ChatColor.GRAY + "You have now focused " + target.getDisplayName() + ChatColor.GRAY + ".");
//    }
//
//    @Command(names = {"unfocus"}, permission = "")
//    public static void unfocus(Player player) {
//        KitPvPProfile kitPvPProfile = KitPvPProfile.getByPlayer(player);
//        kitPvPProfile.setFocusedUUID(null);
//        player.sendMessage(ChatColor.GRAY + "You have cleared your focused player.");
//    }
}

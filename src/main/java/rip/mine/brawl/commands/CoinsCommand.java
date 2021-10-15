package rip.mine.brawl.commands;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.NumberUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

/**
 * Created by Chris
 * Date: 26/09/2020
 * Time: 23:29
 */
public class CoinsCommand {

    @Command(names = {"coins", "Balance", "Econ", "Bal", "$", "gold"}, permission = "")
    public static void coinsCommand(Player sender) {
        KitPvPProfile profile = KitPvPProfile.getByUuid(sender.getUniqueId());

        sender.sendMessage(CC_SOUP.translate("&eYou have &d" + NumberUtil.decimalFormat.format(profile.getCoins()) + " &ecoins."));
    }

    @Command(names = {"coins set"}, permission = "op")
    public static void coinsSetCommand(Player sender, @Param(name = "target") String target, @Param(name = "amount") int amount) {
        KitPvPProfile targetProfile = KitPvPProfile.getByUuid(Bukkit.getOfflinePlayer(target).getUniqueId());

        if (targetProfile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        targetProfile.setCoins(amount);

        sender.sendMessage(CC_SOUP.translate("&eYou have set &b" + targetProfile.getName() + "'s &ecoins to &d" + amount));
    }

    @Command(names = {"coins add"}, permission = "op")
    public static void coinsAddCommand(Player sender, @Param(name = "target") String target, @Param(name = "amount") int amount) {
        KitPvPProfile targetProfile = KitPvPProfile.getByUuid(Bukkit.getOfflinePlayer(target).getUniqueId());

        if (targetProfile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        targetProfile.setCoins(targetProfile.getCoins() + amount);

        sender.sendMessage(CC_SOUP.translate("&eYou have added &b" + amount + "'s &ecoins to &d" + targetProfile.getName()));
    }
}

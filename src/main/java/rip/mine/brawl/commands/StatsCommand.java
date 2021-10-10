package rip.mine.brawl.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.stats.StatsMenu;
import rip.mine.brawl.util.NumbersFormat;
import rip.mine.pivot.PivotConstants;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Flag;
import rip.mine.spartan.command.Param;

import java.util.UUID;

/**
 * Created by Chris
 * Date: 31/03/2020
 * Time: 01:21
 */
public class StatsCommand {

    @Command(names = {"stats", "statistics"}, permission = "")
    public static void stats(Player sender, @Param(name = "target", defaultValue = "self") UUID target, @Flag(value = "g") boolean GUI) {
        sender.sendMessage("your uuid is same like the uuid -> " + (target.equals(sender.getUniqueId()) + " uuid -> "));
        sender.sendMessage("your uuid -> " + sender.getUniqueId().toString());
        sender.sendMessage("target uuid -> " + target.toString());

        KitPvPProfile targetProfile = KitPvPProfile.getByUuid(target);

        if (targetProfile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        if (GUI) {
            new StatsMenu(targetProfile).openMenu(sender);
            sender.sendMessage(ChatColor.YELLOW + "Opening Stats Display...");
        }

        sender.sendMessage(ChatColor.GOLD + PivotConstants.CHAT_BAR);
        sender.sendMessage("");
        sender.sendMessage(targetProfile.getName());
        sender.sendMessage("");
        sender.sendMessage(ChatColor.BLUE + PivotConstants.CHAT_BAR);
        sender.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "Remember: " + ChatColor.YELLOW + "You can use our leaderboard GUI!");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.YELLOW + "Kills: " + ChatColor.WHITE + targetProfile.getKills());
        sender.sendMessage(ChatColor.YELLOW + "Deaths: "  + ChatColor.WHITE + targetProfile.getDeaths());
        sender.sendMessage(ChatColor.YELLOW + "K/D Ratio: "  + ChatColor.WHITE + (targetProfile.getDeaths() == 0 ? "NaN" : NumbersFormat.KDR_FORMAT.format((double) targetProfile.getKills() / (double) targetProfile.getDeaths())));
        sender.sendMessage(ChatColor.YELLOW + "Killstreak: "  + ChatColor.WHITE + targetProfile.getKillStreak());
        sender.sendMessage(ChatColor.YELLOW + "Highest Killstreak: "  + ChatColor.WHITE + targetProfile.getHighestKillStreak());
        sender.sendMessage(ChatColor.YELLOW + "Events Won: "  + ChatColor.WHITE + targetProfile.getEventWins());
        sender.sendMessage(ChatColor.YELLOW + "Coins: "  + ChatColor.WHITE + targetProfile.getCoins());
        sender.sendMessage(ChatColor.YELLOW + "Bounty: "  + ChatColor.WHITE + targetProfile.getBounty());
        sender.sendMessage(ChatColor.YELLOW + "Reputation: "  + ChatColor.WHITE + targetProfile.getElo()); // get the division maybe?
        sender.sendMessage("");
        sender.sendMessage(ChatColor.GOLD + PivotConstants.CHAT_BAR);
    }

    @Command(names = "stats reset", permission = "kitpvp.stats.reset")
    public static void statsReset(Player sender, @Param(name = "target") String target) {
        KitPvPProfile profile = KitPvPProfile.getByUuid(Bukkit.getOfflinePlayer(target).getUniqueId());

        if (profile.getName() == null) {
            sender.sendMessage(ChatColor.RED + "That player does not exist!");
            return;
        }

        profile.setKills(0);
        profile.setDeaths(0);
        profile.setKillStreak(0);
        profile.setHighestKillStreak(0);
        profile.setCoins(0);
        profile.setBounty(0);
        profile.setElo(1000);

        sender.sendMessage(ChatColor.YELLOW + "You have reset " + ChatColor.AQUA + profile.getName() + "'s " + ChatColor.YELLOW + " stats.");
    }
}

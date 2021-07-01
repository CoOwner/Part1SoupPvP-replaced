package rip.mine.brawl.commands;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.brawl.leaderboards.menu.LeaderboardCategories;
import rip.mine.spartan.command.Command;

public class KillstreakCommand {

    @Command(names = {"killstreak", "ks"}, permission = "lol-need-to-finish")
    public static void lb(Player player) {
        player.sendMessage(ChatColor.RED + "Couldn't load that");
    }
}

package rip.mine.brawl.commands;

import rip.mine.brawl.leaderboards.menu.LeaderboardCategories;
import rip.mine.spartan.command.Command;
import org.bukkit.entity.Player;

public class LeaderboardsCommand {

    @Command(names = {"leaderboard", "leaderboards", "lb",  "lbs", "statstop", "top10"}, permission = "")
    public static void lb(Player player) {
        new LeaderboardCategories().openMenu(player);
    }

}

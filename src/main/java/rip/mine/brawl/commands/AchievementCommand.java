package rip.mine.brawl.commands;

import rip.mine.brawl.profile.achievement.menu.AchievementMenu;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;

public class AchievementCommand {

    @Command(
            names = { "achievement", "a" },
            permission = ""
    )
    public static void achievements(Player sender) {

        new AchievementMenu().openMenu(sender);
    }
}

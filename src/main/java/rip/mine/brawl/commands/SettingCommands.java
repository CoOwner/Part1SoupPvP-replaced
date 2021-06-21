package rip.mine.brawl.commands;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.settings.menu.SettingsMenu;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;

public class SettingCommands {

    @Command(names = {"settings", "setting", "options", "option"}, permission = "")
    public static void settings(Player sender) {
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(sender.getUniqueId());
        new SettingsMenu(kitPvPProfile).openMenu(sender);
    }

//    @Command(names = {"scoreboard", "togglescoreboard", "togglesidebar", "sidebar"}, permission = "")
//    public static void sidebar(Player player) {
//        if(Timer.has(player, "scoreboard")) return;
//        Timer.addTimer(player, "scoreboard", TimeUnit.SECONDS.toMillis(2L));
//        PlayerBoard playerBoard = KitPvP.getInstance().getScoreboardHandler().getPlayerBoard(player.getUniqueId());
//        boolean newVisibile = !playerBoard.isSidebarVisible();
//        playerBoard.setSidebarVisible(newVisibile);
//        player.sendMessage(ChatColor.YELLOW + "Your scoreboard has been " + (newVisibile ? ChatColor.GREEN + "shown" : ChatColor.RED + "hidden") + ChatColor.YELLOW + ".");
//    }
}

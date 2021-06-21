package rip.mine.brawl.commands;


import rip.mine.brawl.profile.KitPvPProfile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;

public class StatModifyCommands {

    @Command(names = "sm setkills", permission = "op")
    public static void setKills(Player sender, @Param(name = "kills") int kills) {
        KitPvPProfile profile = KitPvPProfile.getByUuid(sender.getUniqueId());

        profile.setKills(kills);

        sender.sendMessage(ChatColor.GREEN + "You've set your own kills to: " + kills);
        sender.sendMessage(ChatColor.RED + ChatColor.BOLD.toString() + "NOTE: " + ChatColor.YELLOW + "Your killstreak does not update.");
    }

    @Command(names = "sm setdeaths", permission = "op")
    public static void setDeaths(Player sender, @Param(name = "deaths") int deaths) {
        KitPvPProfile profile = KitPvPProfile.getByUuid(sender.getUniqueId());

        profile.setDeaths(deaths);

        sender.sendMessage(ChatColor.GREEN + "You've set your own deaths to: " + deaths);
    }

    @Command(names = "sm setbounty", permission = "op")
    public static void setBounty(Player sender, @Param(name = "bounty") int setbounty) {
        KitPvPProfile profile = KitPvPProfile.getByUuid(sender.getUniqueId());

        profile.setBounty(setbounty);

        sender.sendMessage(ChatColor.GREEN + "You've set your own bounty to: " + setbounty);
        sender.sendMessage(ChatColor.RED + ChatColor.BOLD.toString() + "NOTE: " + ChatColor.YELLOW + "It has overridden your past placed bounty.");
    }
}


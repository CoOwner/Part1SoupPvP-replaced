package rip.mine.brawl.koth.command;

import rip.mine.spartan.command.Command;
import com.google.common.base.Strings;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class KothHelpCommand {
    @Command(names = {"koth help", "koth"}, permission = "op")
    public static void help(final Player sender) {
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
        sender.sendMessage(String.valueOf(ChatColor.GOLD.toString()) + ChatColor.BOLD + "Koth Information" + ChatColor.GRAY + " \u2758 " + ChatColor.WHITE + "Commands");
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
        sender.sendMessage(ChatColor.GOLD.toString() + "Koth Commands:");
        sender.sendMessage(ChatColor.WHITE + " /koth help" + ChatColor.GRAY + " (Koth help)");
        sender.sendMessage(ChatColor.WHITE + " /koth create" + ChatColor.GRAY + " (Creates a koth)");
        sender.sendMessage(ChatColor.WHITE + " /koth remove" + ChatColor.GRAY + " (Deletes a koth)");
        sender.sendMessage(ChatColor.WHITE + " /koth status" + ChatColor.GRAY + " (Koth's status)");
        sender.sendMessage(ChatColor.WHITE + " /koth list" + ChatColor.GRAY + " (List all koths)");
        sender.sendMessage(ChatColor.WHITE + " /koth setarea" + ChatColor.GRAY + " (Sets Koth's region)");
        sender.sendMessage(ChatColor.WHITE + " /koth setcapzone" + ChatColor.GRAY + " (Apply's region for capzone)");
        sender.sendMessage(ChatColor.WHITE + " /koth setreward" + ChatColor.GRAY + " (Sets reward amount for a koth)");
        sender.sendMessage(ChatColor.WHITE + " /koth stop" + ChatColor.GRAY + " (Stop a koth)");
        sender.sendMessage(ChatColor.WHITE + " /koth start " + ChatColor.GRAY + " (Force start a koth)");
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
    }
}

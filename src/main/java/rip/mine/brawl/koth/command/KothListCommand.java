package rip.mine.brawl.koth.command;

import rip.mine.brawl.Brawl;
import rip.mine.spartan.command.Command;
import com.google.common.base.Strings;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class KothListCommand {
    @Command(names = {"koth list"}, permission = "op")
    public static void listkoths(final Player sender) {
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
        sender.sendMessage(String.valueOf(ChatColor.GREEN.toString()) + ChatColor.BOLD + "List of Koths" + ChatColor.GRAY + " \u2758 " + ChatColor.WHITE + Brawl.getInstance().getKothManager().getKoths().size());
        sender.sendMessage("");
        final List<String> koths = new ArrayList<>();
        Brawl.getInstance().getKothManager().getKoths().forEach(koth -> koths.add(koth.getName()));
        sender.sendMessage(ChatColor.YELLOW + "Koths: " + ChatColor.WHITE + koths.toString());
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
    }
}

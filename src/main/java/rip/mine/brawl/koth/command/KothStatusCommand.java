package rip.mine.brawl.koth.command;

import rip.mine.brawl.Brawl;
import rip.mine.spartan.command.Command;
import com.google.common.base.Strings;
import rip.mine.brawl.koth.Koth;
import rip.mine.brawl.koth.KothManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class KothStatusCommand {
    @Command(names = {"koth status"}, permission = "op")
    public static void teamStatus(final Player sender) {
        final KothManager kothManager = Brawl.getInstance().getKothManager();
        if (kothManager.getRunningKoths() != null && kothManager.getRunningKoths().size() < 1) {
            sender.sendMessage(ChatColor.RED + "There are no viewable koths!");
            return;
        }
        for (final Koth koth : kothManager.getRunningKoths()) {
            sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 53));
            sender.sendMessage(String.valueOf(ChatColor.GREEN.toString()) + ChatColor.BOLD + "Active Koth: " + ChatColor.GRAY + " \u2758 " + ChatColor.WHITE + koth.getName());
            sender.sendMessage(new StringBuilder().append(ChatColor.GRAY).toString());
            sender.sendMessage(ChatColor.YELLOW + "Controlling: " + ((koth.getController() != null) ? koth.getController().getName() : "Nobody"));
            sender.sendMessage(ChatColor.YELLOW + "Time Remaining: " + (koth.getCapTime() - (System.currentTimeMillis() - koth.getStartTime())) / 1000L + "s");
            sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 53));
        }
    }
}

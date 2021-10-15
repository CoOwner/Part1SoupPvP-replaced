package rip.mine.brawl.koth.command;

import rip.mine.brawl.Brawl;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.brawl.koth.Koth;
import rip.mine.brawl.koth.KothManager;
import mkremins.fanciful.FancyMessage;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class KothStartCommand {
    @Command(names = {"koth start"}, permission = "op")
    public static void start(final Player sender, @Param(name = "kothName") final String kothName) {
        Koth koth = Brawl.getInstance().getKothManager().getKoth(kothName);
        if (Brawl.getInstance().getKothManager().getRunningKoths().contains(koth)) {
            new FancyMessage(ChatColor.RED + "The koth, " + koth.getName() + ", is already live! To stop it, use /koth stop").tooltip(ChatColor.GRAY + "Time: " + (koth.getCapTime() - (System.currentTimeMillis() - koth.getStartTime())) / 1000L).send(sender);
            return;
        }
        Brawl.getInstance().getKothManager().getRunningKoths().add(koth);
        final FancyMessage fancyMessage = null;
        Bukkit.getOnlinePlayers().forEach(online -> {
            new FancyMessage(KothManager.prefix + ChatColor.YELLOW + ChatColor.BOLD.toString() + koth.getName().toUpperCase() + ChatColor.WHITE + " is now active!");
            fancyMessage.tooltip(ChatColor.YELLOW + "Time: " + ChatColor.GRAY +
                    (koth.getCapTime() - (System.currentTimeMillis() - koth.getStartTime())) / 1000L, ChatColor.YELLOW + "Location: "
                    + ChatColor.GRAY + "(" + koth.getCapRegion().getUpperCorner().getX() + ", " + koth.getCapRegion().getUpperCorner().getZ() + ")").send(online);
        });
    }
}

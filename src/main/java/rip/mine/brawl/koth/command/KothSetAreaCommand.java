package rip.mine.brawl.koth.command;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.region.Region;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.brawl.koth.Koth;
import mkremins.fanciful.FancyMessage;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class KothSetAreaCommand {
    @Command(names = {"koth setarea"}, permission = "op")
    public static void area(Player sender, @Param(name = "kothName") String kothName, @Param(name = "regionName") String regionName) {
        Koth koth = Brawl.getInstance().getKothManager().getKoth(kothName);
        Region region = Brawl.getInstance().getRegionHandler().getRegion(regionName);

        if (koth == null) {
            sender.sendMessage(ChatColor.RED + "That koth does not exist!");
            return;
        }

        if (region == null) {
            sender.sendMessage(ChatColor.RED + "That region does not exist!");
            return;
        }

        koth.setRegion(region);
        new FancyMessage(ChatColor.GREEN + "Koth Region Set!").tooltip(ChatColor.GRAY + "(" + ChatColor.YELLOW + region.getLowerCorner().getX() + ", " + region.getLowerCorner().getZ() + ChatColor.GRAY + ") (" + ChatColor.YELLOW + region.getUpperCorner().getX() + ", " + region.getUpperCorner().getZ() + ChatColor.YELLOW + ")").send(sender);
    }
}

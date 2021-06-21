package rip.mine.brawl.koth.command;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.region.Region;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.brawl.koth.Koth;
import mkremins.fanciful.FancyMessage;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class KothSetCapzoneCommand {
    @Command(names = {"koth setcapzone"}, permission = "op")
    public static void area(Player sender, @Param(name = "kothName") String kothName, @Param(name = "regionName") String regionName) {
        Region region = Brawl.getInstance().getRegionHandler().getRegion(regionName);
        Koth koth = Brawl.getInstance().getKothManager().getKoth(kothName);

        koth.setCapRegion(region);
        new FancyMessage(ChatColor.GREEN + "Koth Capzone Region Set!").tooltip(ChatColor.GRAY + "(" + ChatColor.YELLOW + region.getLowerCorner().getX() + ", " + region.getLowerCorner().getZ() + ChatColor.GRAY + ") (" + ChatColor.YELLOW + region.getUpperCorner().getX() + ", " + region.getUpperCorner().getZ() + ChatColor.YELLOW + ")").send(sender);
    }
}

package rip.mine.brawl.koth.command;

import rip.mine.brawl.Brawl;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.brawl.koth.Koth;
import net.minecraft.util.com.google.common.primitives.Longs;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class KothCreateCommand {
    @Command(names = {"koth create"}, permission = "op")
    public static void create(final Player sender, @Param(name = "name") String name, @Param(name = "capTime") final String captimeValue) {
        if (Brawl.getInstance().getKothManager().getKoth(name) != null) {
            sender.sendMessage(ChatColor.RED + "A koth with that name already exists!");
            return;
        }
        final long captime = Longs.tryParse(captimeValue);
        final Koth koth = new Koth(name);
        koth.setCapTime(captime * 1000L);
        sender.sendMessage(ChatColor.GREEN + "Koth created: " + koth.getName() + ". Please complete the koth setup by filling in the following categories:");
        sender.sendMessage(ChatColor.GRAY + " - Region");
        sender.sendMessage(ChatColor.GRAY + " - Capzone Region");
        sender.sendMessage(ChatColor.GRAY + " - Reward");
        Brawl.getInstance().getKothManager().getKoths().add(koth);
    }
}

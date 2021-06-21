package rip.mine.brawl.koth.command;

import rip.mine.brawl.Brawl;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.brawl.koth.Koth;
import net.minecraft.util.com.google.common.primitives.Ints;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class KothSetTimeCommand {
    @Command(names = {"koth settime", "koth setcaptime"}, permission = "op")
    public static void reward(final Player sender, @Param(name = "koth") final String kothName, @Param(name = "amount") final String amountValue) {
        Koth koth = Brawl.getInstance().getKothManager().getKoth(kothName);
        final int amount = Ints.tryParse(amountValue);
        koth.setCapTime(amount * 1000);
        sender.sendMessage(ChatColor.GREEN + "Time set to " + amount + " for " + koth.getName());
    }
}

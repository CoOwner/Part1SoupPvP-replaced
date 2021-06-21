package rip.mine.brawl.koth.command;

import rip.mine.brawl.Brawl;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.brawl.koth.Koth;
import mkremins.fanciful.FancyMessage;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class KothRemoveCommand {
    private static HashMap<Player, Koth> kothCache;

    @Command(names = {"koth remove", "koth delete"}, permission = "op")
    public static void delete(final Player sender, @Param(name = "koth") final String kothName) {
        Koth koth = Brawl.getInstance().getKothManager().getKoth(kothName);
        if (Brawl.getInstance().getKothManager().getRunningKoths().contains(koth)) {
            sender.sendMessage(ChatColor.RED + "Please stop the koth before deleting it!");
            return;
        }
        KothRemoveCommand.kothCache.put(sender, koth);
        Brawl.getInstance().getKothManager().getKoths().remove(koth);
        new FancyMessage(ChatColor.GREEN + "Koth " + ChatColor.BOLD + koth.getName() + ChatColor.GREEN + " removed! ").then(ChatColor.GRAY + "(Undo)").command("/koth undo").send(sender);
    }

    @Command(names = {"koth undo"}, permission = "op")
    public void undo(final Player sender) {
        if (KothRemoveCommand.kothCache.containsKey(sender)) {
            Brawl.getInstance().getKothManager().getKoths().add(KothRemoveCommand.kothCache.get(sender));
            sender.sendMessage(ChatColor.GREEN + "You have restored " + KothRemoveCommand.kothCache.get(sender).getName());
            KothRemoveCommand.kothCache.remove(sender);
        }
    }

    static {
        KothRemoveCommand.kothCache = new HashMap<>();
    }
}

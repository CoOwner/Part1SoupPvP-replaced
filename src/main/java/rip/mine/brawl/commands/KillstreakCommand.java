package rip.mine.brawl.commands;

import com.google.common.base.Joiner;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;

public class KillstreakCommand {

    @Command(names = {"killstreak"}, permission = "")
    public static void lb(Player player) {
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());

        player.sendMessage(ChatColor.GRAY + PivotConstants.CHAT_BAR);
        player.sendMessage(ChatColor.YELLOW + "Showing all complete-able kill streaks for SoupPvP"); //replaced "for" from "of"
        player.sendMessage("");
        player.sendMessage(ChatColor.GREEN + "✔️" + ' ' + ChatColor.GRAY + "-" + ' ' + ChatColor.RESET + "You completed it.");
        player.sendMessage(ChatColor.RED + "✘" + ' ' + ChatColor.GRAY + "-" + ' ' + ChatColor.RESET + "You haven't completed it " + ChatColor.UNDERLINE + "yet" + ChatColor.RESET + '.');
        player.sendMessage("");
        player.sendMessage(CC.GRAY + "1. " + CC.RESET + '5' + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.RED + "Armor Repair" + CC.GRAY + " (clickable) " + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 5 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "2. " + CC.RESET + "10" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.L_PURPLE + "Regen V" + CC.GRAY + " (30s) " + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 10 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "3. " + CC.RESET + "15" + CC.YELLOW + " kills " + CC.GRAY + " - x15 " + CC.AQUA + "Golden Apples" + CC.GRAY + " (normal) " + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 15 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "4. " + CC.RESET + "20" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.L_PURPLE + "Attack Dogs" + CC.GRAY + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 20 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "5. " + CC.RESET + "25" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.RED + "Armor Repair" + CC.GRAY + " (clickable) " + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 25 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "6. " + CC.RESET + "30" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.L_PURPLE + "Mooshroom Cow Egg" + CC.GRAY + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 30 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "7. " + CC.RESET + "35" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.GREEN + "Slime Ball" + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 35 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "8. " + CC.RESET + "40" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.AQUA + "Speed III|IV" + CC.GRAY + " (5m) " + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 40 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "9. " + CC.RESET + "50" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.GOLD + "Grandma's Stew" + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 50 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "10. " + CC.RESET + "60" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.WHITE + "Snow Bombs" + CC.GRAY + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 60 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "11. " + CC.RESET + "70" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.GRAY + "Wither Bow" + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 70 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(CC.GRAY + "12. " + CC.RESET + "100" + CC.YELLOW + " kills " + CC.GRAY + " - " + CC.DARK_RED + "Nuke" + CC.GRAY + " (clickable) " + CC.GRAY + "[" + (kitPvPProfile.getKillStreak() >= 100 ? CC.GREEN + "✔️" : CC.RED + "✘") + CC.GRAY + "]");
        player.sendMessage(ChatColor.GRAY + PivotConstants.CHAT_BAR);
    }

    @Command(names = {"ks give"}, permission = "ks.give")
    public static void ksGive(Player player, @Param(name = "amount") int amount) {
        KillStreak killStreak = Brawl.getInstance().getKillStreakManager().getKillStreak(amount);

        if(killStreak == null) {
            player.sendMessage(CC.RED + "Kill streak " + amount + " doesn't exist! Valid streaks are: " + Joiner.on(", ").join(Brawl.getInstance().getKillStreakManager().getKillStreaks().keySet()) + ".");
            return;
        }

        killStreak.onActivate(player);
        player.sendMessage(CC_SOUP.translate("&eYou have received &7" + killStreak.getDisplayMessage() + " &efor a streak of " + killStreak.getStreak() + "!"));
    }
}

package rip.mine.brawl.clans.command;

/*
import cc.fyre.clans.Clan;
import cc.fyre.clans.Clans;
import rip.mine.spartan.core.StarkCore;
import rip.mine.spartan.command.Command;
import com.google.common.base.Strings;
import rip.mine.brawl.KitPvP;
import mkremins.fanciful.FancyMessage;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.spartan.util.UUIDUtils;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
 */

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/22/2020.
 */
public class ClanTopCommand {

    /*
    //oof credit hcteams
    @Command(names = {"clan top", "cl top"}, permission = "")
    public static void clanTop(Player sender) {
        new BukkitRunnable() {

            public void run() {
                LinkedHashMap<Clan, Integer> sortedTeamPlayerCount = getSortedTeams();

                int index = 0;

                sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));

                for (Map.Entry<Clan, Integer> teamEntry : sortedTeamPlayerCount.entrySet()) {

                    teamEntry.getKey().getOwner();

                    index++;

                    if (10 <= index) {
                        break;
                    }

                    FancyMessage teamMessage = new FancyMessage();

                    Clan team = teamEntry.getKey();

                    teamMessage.text(index + ". ").color(ChatColor.GRAY).then();
                    teamMessage.text(teamEntry.getKey().getName()).color(teamEntry.getKey().getMembers().containsKey(sender.getUniqueId()) ? ChatColor.GREEN : ChatColor.RED)
                            .tooltip((teamEntry.getKey().getMembers().containsKey(sender.getUniqueId()) ? ChatColor.GREEN : ChatColor.RED).toString() +
                                    teamEntry.getKey().getName() +
                                    "\n" + ChatColor.RED + "Leader: " + ChatColor.WHITE + UUIDUtils.name(teamEntry.getKey().getOwner()) +
                                    "\n\n" + ChatColor.RED + "Description: " + ChatColor.WHITE + team.getDescription() +
                                    "\n" + ChatColor.RED + "Elo: " + ChatColor.WHITE.toString() + team.getCachedElo() +
                                    "\n\n" + ChatColor.DARK_RED + "Click to view team info").command("/clan who " + teamEntry.getKey().getName()).then();
                    teamMessage.text(" - ").color(ChatColor.RED).then();
                    teamMessage.text(teamEntry.getValue().toString()).color(ChatColor.GRAY);

                    teamMessage.send(sender);
                }

                sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
            }

        }.runTaskAsynchronously(KitPvP.getInstance());
    }


    private static LinkedHashMap<Clan, Integer> getSortedTeams() {
        Map<Clan, Integer> teamPointsCount = new HashMap<>();

        // Sort of weird way of getting player counts, but it does it in the least iterations (1), which is what matters!
        for (Clan team : Clans.instance.getClanHandler().getClans()) {
            teamPointsCount.put(team, team.getCachedElo());
        }

        return sortByValues(teamPointsCount);
    }

    private static LinkedHashMap<Clan, Integer> sortByValues(Map<Clan, Integer> map) {
        LinkedList<Map.Entry<Clan, Integer>> list = new LinkedList<>(map.entrySet());

        list.sort((o1, o2) -> (o2.getValue().compareTo(o1.getValue())));

        LinkedHashMap<Clan, Integer> sortedHashMap = new LinkedHashMap<>();

        for (Map.Entry<Clan, Integer> entry : list) {
            sortedHashMap.put(entry.getKey(), entry.getValue());
        }

        return (sortedHashMap);
    }*/
}

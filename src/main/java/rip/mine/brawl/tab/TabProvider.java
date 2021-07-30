package rip.mine.brawl.tab;

import com.google.common.collect.Lists;
import org.bukkit.ChatColor;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.util.NumberUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import rip.mine.spartan.tab.LayoutProvider;
import rip.mine.spartan.tab.TabLayout;

import java.text.DecimalFormat;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/22/2020.
 */
public class TabProvider implements LayoutProvider {

    @NotNull
    @Override
    public TabLayout provide(@NotNull Player player) {
        TabLayout layout = TabLayout.create(player);
        KitPvPProfile profile = KitPvPProfile.getByUuid(player.getUniqueId());
        DecimalFormat dc = NumberUtil.decimalFormat;
        /* Sorted Players (Based on Rank Display Order) */
        List<Player> sortedPlayers = Bukkit.getOnlinePlayers().stream()
                .filter(p -> !p.hasMetadata("invisible"))
                .collect(Collectors.toList());

//        sortedPlayers.sort(playerComparator);

        if (profile.isCustomTab()) {
            /* Tab Entries */

            /* Header Line */
            layout.set(0, 0, ChatColor.GOLD.toString() + ChatColor.BOLD + "MINERIP");
            layout.set(1, 0, ChatColor.GOLD.toString() + ChatColor.BOLD + "SEASON ONE");
            layout.set(2, 0, ChatColor.GOLD.toString() + ChatColor.BOLD + "BRAWL");
            layout.set(3, 0, ChatColor.GOLD.toString() + ChatColor.BOLD + "MINERIP"); //THIS MAYBE WILL CAUSE ISSUE


            /* Left Column */
            layout.set(0, 4, "&6&lYour Stats");
            layout.set(0, 5, "&bKills: &f" + dc.format(profile.getKills()));
            layout.set(0, 6, "&cDeaths: &f" + dc.format(profile.getDeaths()));
            layout.set(0, 7, "&eCoins: &f" + dc.format(profile.getCoins()));
            layout.set(0, 8, "&2Reputation: &f" + dc.format(profile.getElo()));

            /* Middle Column */
            /*
            layout.set(1, 4, "&6&lClan Info");
            Clan team = Clans.instance.getClanHandler().getByPlayer(player.getUniqueId());
            if (team == null) {
                layout.set(1, 5, "&7No Team");
            } else {
                layout.set(1, 5, "&cName: &f" + team.getName());
                layout.set(1, 6, "&cElo: &f" + dc.format(team.getCachedElo()));

                layout.set(2, 4, "&6&lMembers &f(" + team.getOnlinePlayers().size() + ")");
                int i = 5;
                for (ClanMember member : team.getMembers().values()) {
                    layout.set(2, i, UUIDUtils.name(member.getPlayer()));
                    i++;
                }
            }*/


            int x = 0;
            int y = 10;

            for (Player players : sortedPlayers) {
                if (x == 3) {
                    x = 0;
                    y = y + 1;
                }

                if (y == 17) {
                    break;
                }

                KitPvPProfile kitPvPProfile = KitPvPProfile.getByPlayer(players);

                layout.set(x, y, players.getDisplayName() + kitPvPProfile.getLeaderboardPrefix(" ", ""));
                x++;
            }

            /* Footer Row */
            layout.set(0, 19, "&7ts.mine.rip");
            layout.set(1, 19, "&7www.mine.rip");
            layout.set(2, 19, "&7buy.mine.rip");
        } else {
            // none custom
            int x = 0;
            int y = 0;

            for (Player players : sortedPlayers) {
                if (x == 3) {
                    x = 0;
                    y = y + 1;
                }

                KitPvPProfile kitPvPProfile = KitPvPProfile.getByPlayer(players);

                layout.set(x, y, players.getDisplayName() + kitPvPProfile.getLeaderboardPrefix(" ", ""));
                x++;
            }
        }
        if(layout.is18()) {
            layout.set(3, 7, ChatColor.DARK_RED.toString() + ChatColor.BOLD + "Warning!");
            layout.set(3, 8, ChatColor.WHITE + "Connect with");
            layout.set(3, 9, ChatColor.WHITE + "1.7 for the");
            layout.set(3, 10, ChatColor.WHITE + "optimal playing");
            layout.set(3, 11, ChatColor.WHITE + "performance.");
        }
        return layout;
    }

//    private final Comparator<? super Player> playerComparator = Comparator.comparingInt(o -> Falcon.getInstance().getProfileHandler().getProfile(o.getUniqueId()).get().getBestDisplayRank().getDisplayWeight());
}

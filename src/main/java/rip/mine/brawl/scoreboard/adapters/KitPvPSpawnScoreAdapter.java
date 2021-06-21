package rip.mine.brawl.scoreboard.adapters;

import rip.mine.brawl.commands.CustomTimerCreateCommand;
import rip.mine.brawl.database.MongoUtils;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.util.NumberUtil;
import rip.mine.brawl.util.NumbersFormat;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.brawl.util.CC;
import rip.mine.spartan.scoreboard.ScoreFunction;
import rip.mine.spartan.util.LinkedList;

import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/18/2020.
 */
public class KitPvPSpawnScoreAdapter implements BiConsumer<Player, LinkedList<String>> {
    @Override
    public void accept(Player player, LinkedList<String> scores) {
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());
        DecimalFormat dc = NumberUtil.decimalFormat;

//        if (player.hasMetadata("frozen")) {
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//        }

        Iterator<Map.Entry<String, Long>> iterator = CustomTimerCreateCommand.getCustomTimers().entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Long> timer = iterator.next();
            if (timer.getValue() < System.currentTimeMillis()) {
                iterator.remove();
                continue;
            }

            scores.add(ChatColor.translateAlternateColorCodes('&', timer.getKey()) + "&7: &c" + getTimerScore(timer));

        }


        //scores.add(" " + CC.getUNICODE_ARROW_RIGHT() + " &cRank: &e" + kitPvPProfile.getGlobalRanking().displayerName);
        scores.add("&2Reputation: &e" + dc.format(kitPvPProfile.getElo()));
        scores.add("&6Coins: &e" + dc.format(kitPvPProfile.getCoins()));
        scores.add("");
        scores.add("&dKills: &e" + dc.format(kitPvPProfile.getKills()) + " " + MongoUtils.getTop3(player.getUniqueId().toString(), "kills"));
        scores.add("&dDeaths: &e" + dc.format(kitPvPProfile.getDeaths()));
        scores.add("&dK/D: &e" + (kitPvPProfile.getDeaths() == 0 ? "NaN" : NumbersFormat.KDR_FORMAT.format((double) kitPvPProfile.getKills() / (double) kitPvPProfile.getDeaths())));

        if (kitPvPProfile.getKillStreak() >= 3) {
            scores.add("&dKill Streak: &e" + kitPvPProfile.getKillStreak() + ChatColor.GRAY + " (" + kitPvPProfile.getHighestKillStreak() + ")");
        }

        if (kitPvPProfile.getBounty() >= 50) {
            scores.add("&aBounty: &e" + dc.format(kitPvPProfile.getBounty()));
        }


        scores.add("&3Events Won: &e" + kitPvPProfile.getEventWins());
        /*
        Clan clan = Clans.instance.getClanHandler().getByPlayer(player.getUniqueId());
        if (clan != null) {
            scores.add("");
            scores.add(" " + CC.getUNICODE_ARROW_RIGHT() + " &cClan: &f" + clan.getName());
            scores.add(" " + CC.getUNICODE_ARROW_RIGHT() + " &cClan ELO: &f" + (clan.getCachedElo() == null ? "Loading..." : clan.getCachedElo()));
        }*/
    }

    public String getTimerScore(Map.Entry<String, Long> timer) {
        long diff = timer.getValue() - System.currentTimeMillis();

        if (diff > 0) {
            return (ScoreFunction.TIME_FANCY.apply(diff / 1000F));
        } else {
            return (null);
        }
    }
}
package rip.mine.brawl.scoreboard.adapters;

import rip.mine.brawl.database.MongoUtils;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.timer.utils.PlayerTimer;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.NumberUtil;
import rip.mine.brawl.util.NumbersFormat;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.pivot.util.TimeUtil;
import rip.mine.spartan.util.LinkedList;

import java.text.DecimalFormat;
import java.util.function.BiConsumer;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 10/6/2020.
 */
public class KitPvPFightingAdapter implements BiConsumer<Player, LinkedList<String>> {

    @Override
    public void accept(Player player, LinkedList<String> scores) {
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());
        DecimalFormat dc = NumberUtil.decimalFormat;

        scores.add(ChatColor.GREEN + ChatColor.BOLD.toString() + "Player Stats");
        scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&bKills&7: &f" + dc.format(kitPvPProfile.getKills()) + " " + MongoUtils.getTop3(player.getUniqueId().toString(), "kills"));
        scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&cDeaths&7: &f" + dc.format(kitPvPProfile.getDeaths()));
        scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&6K/D&7: &f" + (kitPvPProfile.getDeaths() == 0 ? "NaN" : NumbersFormat.KDR_FORMAT.format((double) kitPvPProfile.getKills() / (double) kitPvPProfile.getDeaths())));

//        if (player.hasMetadata("frozen")) {
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//            scores.add("LOL1");
//        }

        if (kitPvPProfile.getKillStreak() >= 3) {
            scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&eKill Streak&7: &f" + kitPvPProfile.getKillStreak() + ChatColor.GRAY + " (" + kitPvPProfile.getHighestKillStreak() + ")");
        }

        if (kitPvPProfile.getBounty() >= 50) {
            scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&aBounty&7: &f" + dc.format(kitPvPProfile.getBounty()));

        }
        if (kitPvPProfile.isTimerOnScoreboard()) {
            Timer.getActiveTimers(player.getUniqueId()).forEach((ability, timerType) -> {
                scores.add("&6" + ability + ": &f" + TimeUtil.niceTime(timerType.getTime() - System.currentTimeMillis(), true, false));
            });
            if (PlayerTimer.isOnCooldown("pvpTag", player) || PlayerTimer.isOnCooldown("enderpearl", player) || PlayerTimer.isOnCooldown("spawn", player)) {
                scores.add("&3&7&m" + CC_SOUP.getSB_BAR());
                if (PlayerTimer.isOnCooldown("pvpTag", player)) {
                    scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + CC_SOUP.translate("&c&lCombat: &f" + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerLong("pvpTag", player), true, false)));
                }
                if (PlayerTimer.isOnCooldown("enderpearl", player)) {
                    scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + CC_SOUP.translate("&dEnderpearl: &f" + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerLong("enderpearl", player), true, false)));
                }
                if (PlayerTimer.isOnCooldown("spawn", player)) {
                    scores.add(ChatColor.GRAY + CC_SOUP.getUNICODE_ARROW_RIGHT() + "&aSpawn: &f" + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerLong("spawn", player), true, false));
                }
            }
        }
    }
}
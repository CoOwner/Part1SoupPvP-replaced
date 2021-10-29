package rip.mine.brawl.scoreboard;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.spartan.scoreboard.ScoreGetter;
import rip.mine.spartan.util.LinkedList;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.BiConsumer;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 10/6/2020.
 */
public class KitPvPMultiPlexingScoreGetter implements ScoreGetter {

    private final BiConsumer<Player, LinkedList<String>> lobbyScoreGetter;
    private final BiConsumer<Player, LinkedList<String>> fightingScoreGetter;
    private final BiConsumer<Player, LinkedList<String>> eventScoreGetter;
    //private final BiConsumer<Player, LinkedList<String>> ModModeScoreGetter;


    KitPvPMultiPlexingScoreGetter(
            BiConsumer<Player, LinkedList<String>> lobbyScoreGetter,
            BiConsumer<Player, LinkedList<String>> fightingScoreGetter,
            BiConsumer<Player, LinkedList<String>> eventScoreGetter//,
            //BiConsumer<Player, LinkedList<String>> ModModeScoreGetter
    ) {
        this.lobbyScoreGetter = lobbyScoreGetter;
        this.fightingScoreGetter = fightingScoreGetter;
        this.eventScoreGetter = eventScoreGetter;
        //this.ModModeScoreGetter = ModModeScoreGetter;
    }

    @Override
    public void getScores(LinkedList<String> scores, Player player) {
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());

        SimpleDateFormat formatter = new SimpleDateFormat("&8MM/dd/yyyy &7HH:mm:ss");
        Date date = new Date();

        if (kitPvPProfile.isScoreboardVisible()) {
            if (kitPvPProfile.getPlayerState() == PlayerState.FIGHTING) {
                fightingScoreGetter.accept(player, scores);
            } else if (kitPvPProfile.getPlayerState() == PlayerState.EVENT) {
                eventScoreGetter.accept(player, scores);
//            } else if (player.hasMetadata("modmode")) {
//                ModModeScoreGetter.accept(player, scores);
            } else {
                lobbyScoreGetter.accept(player, scores);
            }


            if (!scores.isEmpty()) {
//                scores.addFirst("");
//                scores.addFirst(formatter.format(date));
                scores.addFirst(ChatColor.RED + CC_SOUP.getSB_BAR());
                scores.add("");
                scores.add("&7&o" + Brawl.getInstance().getScoreboardAnimation().getMediaShow());
                scores.add(ChatColor.LIGHT_PURPLE + CC_SOUP.getSB_BAR());
            }
        }
    }

}
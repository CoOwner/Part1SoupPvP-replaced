package rip.mine.brawl.scoreboard.adapters;

import rip.mine.brawl.Brawl;
import org.bukkit.entity.Player;
import rip.mine.spartan.util.LinkedList;

import java.util.function.BiConsumer;

/**
 * Created by ScoreBoardAPI devscoreboardapi@gmail.com on 10/16/2020.
 */
public class
KitPvPEventAdapter implements BiConsumer<Player, LinkedList<String>> {

    @Override
    public void accept(Player player, LinkedList<String> scores) {
        scores.addAll(Brawl.getInstance().getGameHandler().getRunningGame().getScoreboardEntries(player));
    }
}
package rip.mine.brawl.scoreboard;

import org.bukkit.entity.Player;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.scoreboard.adapters.KitPvPEventAdapter;
import rip.mine.brawl.scoreboard.adapters.KitPvPFightingAdapter;
import rip.mine.brawl.scoreboard.adapters.KitPvPSpawnScoreAdapter;
import rip.mine.spartan.scoreboard.ScoreboardConfiguration;
import rip.mine.spartan.scoreboard.TitleGetter;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/18/2020.
 */
public final class KitPvPScoreboardConfiguration {
    public static ScoreboardConfiguration create() {
        ScoreboardConfiguration configuration = new ScoreboardConfiguration();
        configuration.setTitleGetter(new TitleGetter() {

            @Override
            public String getTitle(Player player) {
                return Brawl.getInstance().getScoreboardAnimation().getDisplayTitle();
            }
        });

        configuration.setScoreGetter(new KitPvPMultiPlexingScoreGetter(new KitPvPSpawnScoreAdapter(), new KitPvPFightingAdapter(), new KitPvPEventAdapter()));
        return configuration;
    }
}

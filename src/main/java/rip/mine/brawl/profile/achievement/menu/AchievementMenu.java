package rip.mine.brawl.profile.achievement.menu;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;
import com.google.common.collect.Maps;
import rip.mine.brawl.profile.achievement.Achievement;
import rip.mine.brawl.profile.achievement.AchievementType;
import org.bukkit.entity.Player;

import java.util.Map;

/**
 * Created by Chris
 * Date: 29/04/2020
 * Time: 00:02
 */
public class AchievementMenu extends Menu {

    @Override
    public String getTitle(Player player) {
        return "Achievements";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = Maps.newHashMap();

        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());

        for (AchievementType type : AchievementType.values()) {
            Achievement achievement = kitPvPProfile.getAchievementByType(type);
        }
        return buttons;
    }
}

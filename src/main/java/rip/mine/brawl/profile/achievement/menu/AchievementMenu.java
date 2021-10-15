package rip.mine.brawl.profile.achievement.menu;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.achievement.menu.buttons.AchievementButton;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;
import com.google.common.collect.Maps;
import rip.mine.brawl.profile.achievement.Achievement;
import rip.mine.brawl.profile.achievement.AchievementType;
import org.bukkit.entity.Player;

import java.util.HashMap;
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
        Map<Integer, Button> buttons = new HashMap<>();

        int i = 0;
        KitPvPProfile profile = KitPvPProfile.getByUuid(player.getUniqueId());
        for(Achievement achievement : profile.getAchievements()) {
            buttons.put(i++, new AchievementButton(achievement.getType()));
        }
        for(AchievementType achievement: AchievementType.values()) {
            if(profile.getAchievementByType(achievement) == null) {
                buttons.put(i++, new AchievementButton(achievement));
            }
        }

        return buttons;
    }
}

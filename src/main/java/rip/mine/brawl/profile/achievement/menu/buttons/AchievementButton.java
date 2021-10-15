package rip.mine.brawl.profile.achievement.menu.buttons;

import com.google.common.base.Strings;
import lombok.AllArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.achievement.AchievementType;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.util.TimeUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@AllArgsConstructor
public class AchievementButton extends Button {

    private AchievementType achievement;

    @Override
    public String getName(Player player) {
    	KitPvPProfile profile = KitPvPProfile.getByUuid(player.getUniqueId());
    	return (profile.getAchievementByType(achievement) != null ? ChatColor.GREEN : ChatColor.RED) + achievement.getName();
    }

    @Override
    public List<String> getDescription(Player player) {
        KitPvPProfile profile = KitPvPProfile.getByUuid(player.getUniqueId());
        List<String> data = AchievementButton.wrap(achievement.getDescription(), ChatColor.GRAY.toString());
        data.add(0, ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        data.add("");
        if(profile.getAchievementByType(achievement) != null) {
        	Date date = new Date(profile.getAchievementByType(achievement).getCreatedAt());
        	data.add(ChatColor.GREEN + "Unlocked on " + ChatColor.BOLD + TimeUtils.formatIntoCalendarString(date));
        } else {
        	data.add(ChatColor.RED + "You have not unlocked this achievement.");
        }
        data.add(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));

        return data;
    }
    

    @Override
    public Material getMaterial(Player player) {
        KitPvPProfile profile = KitPvPProfile.getByUuid(player.getUniqueId());
    	return (profile.getAchievementByType(achievement) != null ? Material.DIAMOND : Material.COAL);
    }

    @Override
    public byte getDamageValue(Player player) {
        return 0;
    }

    public static List<String> wrap(String string, String color, int length) {
        String[] split = string.split(" ");
        string = "";
        ArrayList<String> newString = new ArrayList();

        for(int i = 0; i < split.length; ++i) {
            if (string.length() > length || string.endsWith(".") || string.endsWith("!")) {
                newString.add(color + string);
                if (string.endsWith(".") || string.endsWith("!")) {
                    newString.add("");
                }

                string = "";
            }

            string = string + (string.length() == 0 ? "" : " ") + split[i];
        }

        newString.add(color + string);
        return newString;
    }

    public static List<String> wrap(String string, String color) {
        return wrap(string, color, 20);
    }
}

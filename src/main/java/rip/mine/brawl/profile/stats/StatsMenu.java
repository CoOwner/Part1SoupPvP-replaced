package rip.mine.brawl.profile.stats;

import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.pivot.player.PlayerData;
import rip.mine.pivot.rank.Rank;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.spartan.util.UUIDUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Chris
 * Date: 29/03/2020
 * Time: 23:33
 */
@AllArgsConstructor
public class StatsMenu extends Menu {

    private final KitPvPProfile profileStats;

    @Override
    public String getTitle(Player player) {
        return profileStats.getName() + "'s Stats";
    }

    @Override
    public int size(Map<Integer, Button> buttons) {
        return 9;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        Rank r = PlayerData.getByUuid(player.getUniqueId()).getDisplayRank();

        buttons.put(4, Button.fromItem(ItemBuilder.of(Material.SKULL_ITEM).data((short) 3).name(CC_SOUP.translate(r.getColor() + UUIDUtils.name(profileStats.getUuid()) + "'s &7Stats")).addToLore(
                " &7" + CC_SOUP.getUNICODE_ARROW_RIGHT() + " &6Rank: &f" + r.getColor() + r.getName(),
                "",
                " &7" + CC_SOUP.getUNICODE_ARROW_RIGHT() + " &aKills: &f" + profileStats.getKills(),
                " &7" + CC_SOUP.getUNICODE_ARROW_RIGHT() + " &cDeaths: &f" + profileStats.getDeaths(),
                " &7" + CC_SOUP.getUNICODE_ARROW_RIGHT() + " &6Kill Streak: &f" + profileStats.getKillStreak(),
                " &7" + CC_SOUP.getUNICODE_ARROW_RIGHT() + "  &6&lTop Killstreak: &f" + profileStats.getHighestKillStreak()).build()));

        return buttons;
    }
}

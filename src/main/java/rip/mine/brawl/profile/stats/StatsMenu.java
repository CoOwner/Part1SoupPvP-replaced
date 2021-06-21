package rip.mine.brawl.profile.stats;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.util.CC;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
//import rip.mine.falcon.Falcon;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.spartan.util.UUIDUtils;
import rip.mine.bridge.bukkit.BukkitAPI;
import rip.mine.bridge.shared.profile.Profile;
import rip.mine.bridge.shared.ranks.Rank;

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
        Profile profile = BukkitAPI.getProfile(player.getPlayer());
        Rank r = BukkitAPI.getPlayerRank(player.getPlayer());

        buttons.put(4, Button.fromItem(ItemBuilder.of(Material.SKULL_ITEM).data((short) 3).name(CC.translate(r.getColor() + UUIDUtils.name(profileStats.getUuid()) + "'s &7Stats")).addToLore(
                " &7" + CC.getUNICODE_ARROW_RIGHT() + " &6Rank: &f" + r.getDisplayName(),
                "",
                " &7" + CC.getUNICODE_ARROW_RIGHT() + " &aKills: &f" + profileStats.getKills(),
                " &7" + CC.getUNICODE_ARROW_RIGHT() + " &cDeaths: &f" + profileStats.getDeaths(),
                " &7" + CC.getUNICODE_ARROW_RIGHT() + " &6Kill Streak: &f" + profileStats.getKillStreak(),
                " &7" + CC.getUNICODE_ARROW_RIGHT() + "  &6&lTop Killstreak: &f" + profileStats.getHighestKillStreak()).build()));

        return buttons;
    }
}

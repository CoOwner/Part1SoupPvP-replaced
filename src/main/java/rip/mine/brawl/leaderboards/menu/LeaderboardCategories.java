package rip.mine.brawl.leaderboards.menu;

import rip.mine.brawl.leaderboards.LeaderboardType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by Chris
 * Date: 17/04/2020
 * Time: 23:39
 */
public class LeaderboardCategories extends Menu {

    @Override
    public String getTitle(Player player) {
        return ChatColor.GOLD + "Leaderboard - Categories";
    }

    {
        setPlaceholder(true);
    }

    @Override
    public int size(Map<Integer, Button> buttons) {
        return 27;
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (LeaderboardType type : LeaderboardType.LEADERBOARD_TYPES) {
            buttons.put(type.getSlot(), new Button() {
                @Nullable
                @Override
                public String getName(@NotNull Player player) {
                    return null;
                }

                @Nullable
                @Override
                public Material getMaterial(@NotNull Player player) {
                    return null;
                }

                @Nullable
                @Override
                public List<String> getDescription(@NotNull Player player) {
                    return null;
                }

                @Override
                public ItemStack getButtonItem(Player player) {
                    return type.getItem();
                }

                @Override
                public void clicked(@NotNull Player player, int slot, @NotNull ClickType clickType) {
                    new LeaderboardMenu(type.getObjectName()).openMenu(player);
                }
            });
        }

        return buttons;
    }
}

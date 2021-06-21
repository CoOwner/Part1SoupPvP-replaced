package rip.mine.brawl.shop.menu;

import rip.mine.brawl.shop.Categorys;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.pagination.PaginatedMenu;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by ScoreBoardAPI devscoreboardapi@gmail.com on 11/1/2020.
 */
public class InitialShopMenu extends PaginatedMenu {

    {
        setPlaceholder(true);
    }

    @NotNull
    @Override
    public String getPrePaginatedTitle(@NotNull Player player) {
        return ChatColor.RED + "Select a Category";
    }

    @NotNull
    @Override
    public Map<Integer, Button> getAllPagesButtons(@NotNull Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        for (Categorys categorys : Categorys.values()) {
            buttons.put(categorys.getButtonSlot(), new Button() {
                @Nullable
                @Override
                public String getName(@NotNull Player player) {
                    return categorys.getDisplayName();
                }

                @Nullable
                @Override
                public List<String> getDescription(@NotNull Player player) {
                    return categorys.getDescription();
                }

                @Nullable
                @Override
                public Material getMaterial(@NotNull Player player) {
                    return categorys.getDisplayItem();
                }

                @Override
                public void clicked(@NotNull Player player, int slot, @NotNull ClickType clickType) {
                    new TransactionMenu(categorys).openMenu(player);
                }
            });
        }
        return buttons;
    }
}
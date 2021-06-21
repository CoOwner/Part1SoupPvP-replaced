package rip.mine.brawl.shop.menu;

import rip.mine.brawl.shop.Categorys;
import rip.mine.brawl.shop.ShopItem;
import rip.mine.brawl.shop.menu.button.TransactionButton;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.buttons.BackButton;
import rip.mine.spartan.menu.pagination.PaginatedMenu;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by ScoreBoardAPI devscoreboardapi@gmail.com on 11/1/2020.
 */
public class TransactionMenu extends PaginatedMenu {

    private final Categorys categorys;

    public TransactionMenu(Categorys categorys) {
        this.categorys = categorys;
    }

    @Nullable
    @Override
    public Map<Integer, Button> getGlobalButtons(@NotNull Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        buttons.put(4, new BackButton(new InitialShopMenu()));

        return buttons;
    }

    @NotNull
    @Override
    public Map<Integer, Button> getAllPagesButtons(@NotNull Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        for (ShopItem shopItem : ShopItem.values()) {
            if (shopItem.getCategory() == categorys) {
                buttons.put(buttons.size(), new TransactionButton(shopItem));
            }
        }
        return buttons;
    }

    @NotNull
    @Override
    public String getPrePaginatedTitle(@NotNull Player player) {
        return ChatColor.YELLOW + categorys.getDisplayName();
    }

}

package rip.mine.brawl.refill;

import rip.mine.brawl.refill.button.TakeItemButton;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/20/2020.
 */
public final class RefillMenu extends Menu {

    {
        setPlaceholder(false);
        setAutoUpdate(false);
        setUpdateAfterClick(false);
        setNoncancellingInventory(false);
    }


    @Override
    public String getTitle(Player player) {
        return "Refill Station";
    }


    @Override
    public int size(Map<Integer, Button> buttons) {
        return 27;
    }


    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        ItemStack soup = new ItemStack(Material.MUSHROOM_SOUP);
        for (int i = 0; i <= 26; i++) {
            buttons.put(i, new TakeItemButton(soup));
        }

        return buttons;
    }
}
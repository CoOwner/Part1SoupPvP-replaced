package rip.mine.brawl.kit.randomizer;

import com.google.common.collect.Maps;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import rip.mine.brawl.kit.Kit;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class KitRandomizerMenu extends Menu {

    private static final List<Integer> SKIPPED_SLOTS = Arrays.asList(16, 25, 34, 43, 52);

    private final List<Kit> kits;
    private final int size;
    private int kitIndex = 0;

    public KitRandomizerMenu(List<Kit> kits, Player player) {
        this.kits = kits;
        this.size = this.size(this.getButtons(player)) + 9;
    }

    @Override
    public String getTitle(Player player) {
        return "Kit Selector";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = Maps.newHashMap();

        int slot = 10;

        for(Kit kit : this.kits) {
            if(kit.isDisabled() && !player.hasPermission("kit.*")) {
                continue;
            }

            buttons.put(slot, new Button() {
                @Override
                public String getName(Player player) {
                    return ChatColor.GOLD + kit.getName();
                }

                @Override
                public List<String> getDescription(Player player) {
                    return null;
                }

                @Override
                public Material getMaterial(Player player) {
                    return kit.getIcon();
                }

                @Override
                public byte getDamageValue(Player player) {
                    return kit.getIconData();
                }

                @Override
                public ItemStack getButtonItem(Player player) {
                    return super.getButtonItem(player);
                }
            });

            slot += SKIPPED_SLOTS.contains(slot) ? 3 : 1;
        }

        return buttons;
    }

    @Override
    public int size(Map<Integer, Button> buttons) {
        return this.size;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public boolean isUpdateAfterClick() {
        return true;
    }

    @Override
    public boolean isPlaceholder() {
        return true;
    }
}

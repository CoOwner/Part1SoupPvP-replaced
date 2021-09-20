package rip.mine.brawl.kit.randomizer;

import com.google.common.collect.Maps;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.menu.button.KitButton;
import rip.mine.brawl.util.CC;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class KitRandomizerMenu extends Menu {

    private static final List<Integer> SKIPPED_SLOTS = Arrays.asList(7, 16, 25, 34, 43, 52);

    private final List<Kit> kits;

    public KitRandomizerMenu(Player player) {
        this.kits = Brawl.getInstance().getKitHandler().getKits().stream()
                .filter(kit -> player.hasPermission("kit.*"))
                .collect(Collectors.toList());
    }

    @Override
    public String getTitle(Player player) {
        return "Kit Selector";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = Maps.newHashMap();

        int slot = 1;

        for(Kit kit : Brawl.getInstance().getKitHandler().getKits()) {
            if(kit.isDisabled() && !player.hasPermission("kit.*")) {
                continue;
            }

            buttons.put(slot, new KitButton(kit));

            slot += SKIPPED_SLOTS.contains(slot) ? 3 : 1;
        }

        Kit kit = this.kits.isEmpty() ? Brawl.getInstance().getKitHandler().getDefault() : this.kits.get(ThreadLocalRandom.current().nextInt(this.kits.size() - 1));

        buttons.put(this.size(buttons) + 4, new Button() {

            @Override
            public String getName(Player player) {
                return ChatColor.GOLD + "Select a random kit";
            }

            @Override
            public List<String> getDescription(Player player) {
                return Arrays.asList(
                        CC.translate(CC.getSB_BAR()),
                        ChatColor.GRAY + "Not sure what to pick? Click to",
                        ChatColor.GRAY + "choose a random kit that you have",
                        ChatColor.GRAY + "access to.",
                        "",
                        ChatColor.GRAY + "» " + ChatColor.YELLOW + "Click to use a random kit" + ChatColor.GRAY + " «",
                        CC.translate(CC.getSB_BAR())
                );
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
            public void clicked(Player player, int slot, ClickType clickType) {
                kit.applyKit(player);
                player.closeInventory();
            }
        });

        //buttons.put(this.size - 5, new KitButton(this.kits.get(ThreadLocalRandom.current().nextInt(this.kits.size() - 1))));

        return buttons;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    @Override
    public boolean isPlaceholder() {
        return true;
    }
}
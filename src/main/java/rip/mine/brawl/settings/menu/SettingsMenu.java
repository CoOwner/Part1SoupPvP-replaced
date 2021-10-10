package rip.mine.brawl.settings.menu;

import com.google.common.collect.Lists;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.util.CC_SOUP;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.jetbrains.annotations.NotNull;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by Chris
 * Date: 27/09/2020
 * Time: 20:41
 */
@AllArgsConstructor
public class SettingsMenu extends Menu {

    private final KitPvPProfile profile;

    {
        setUpdateAfterClick(true);
        setPlaceholder(true);
    }

    @Override
    public String getTitle(Player player) {
        return "Preferences";
    }

    @Override
    public Map<Integer, Button> getButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());


        buttons.put(0, new Button() {
            @Override
            public String getName(Player player) {
                return CC_SOUP.translate("&6&lNametags");
            }

            @Override
            public List<String> getDescription(Player player) {
                List<String> lore = Lists.newArrayList();
                lore.add(CC_SOUP.translate("&7Click to change your nametag preference."));
                lore.add("");
                lore.add(CC_SOUP.translate("&7 " + (kitPvPProfile.isClanNameTags() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Show Clan Relation"));
                lore.add(CC_SOUP.translate("&7 " + (!kitPvPProfile.isClanNameTags() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Show Rank Color"));
                return lore;
            }

            @Override
            public void clicked(@NotNull Player player, int slot, @NotNull ClickType clickType) {
                kitPvPProfile.setClanNameTags(!kitPvPProfile.isClanNameTags());
                kitPvPProfile.save();
            }

            @Override
            public Material getMaterial(Player player) {
                return Material.NAME_TAG;
            }
        });

        buttons.put(2, new Button() {
            @Override
            public String getName(Player player) {
                return CC_SOUP.translate("&6&lTablist");
            }

            @Override
            public List<String> getDescription(Player player) {
                List<String> lore = Lists.newArrayList();
                lore.add(CC_SOUP.translate("&7Click to change your tab preference."));
                lore.add("");
                lore.add(CC_SOUP.translate("&7 " + (kitPvPProfile.isCustomTab() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Custom (Detailed)"));
                lore.add(CC_SOUP.translate("&7 " + (!kitPvPProfile.isCustomTab() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Default (Player Names)"));
                return lore;
            }

            @Override
            public Material getMaterial(Player player) {
                return Material.EMPTY_MAP;
            }

            @Override
            public void clicked(@NotNull Player player, int slot, @NotNull ClickType clickType) {
                kitPvPProfile.setCustomTab(!kitPvPProfile.isCustomTab());
                kitPvPProfile.save();
            }
        });

        buttons.put(4, new Button() {
            @Override
            public String getName(Player player) {
                return CC_SOUP.translate("&6&lScoreboard Visibility");
            }

            @Override
            public List<String> getDescription(Player player) {
                List<String> lore = Lists.newArrayList();
                lore.add(CC_SOUP.translate("&7Click to toggle your scoreboard visibility."));
                lore.add("");
                lore.add(CC_SOUP.translate("&7 " + (kitPvPProfile.isScoreboardVisible() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Visible"));
                lore.add(CC_SOUP.translate("&7 " + (!kitPvPProfile.isScoreboardVisible() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&c " : "") + "Not Visible"));
                return lore;
            }

            @Override
            public void clicked(@NotNull Player player, int slot, @NotNull ClickType clickType) {
                kitPvPProfile.setScoreboardVisible(!kitPvPProfile.isScoreboardVisible());
                kitPvPProfile.save();
            }

            @Override
            public Material getMaterial(Player player) {
                return Material.EYE_OF_ENDER;
            }
        });

        buttons.put(6, new Button() {
            @Override
            public String getName(Player player) {
                return CC_SOUP.translate("&6&lDeath Messages");
            }

            @Override
            public List<String> getDescription(Player player) {
                List<String> lore = Lists.newArrayList();
                lore.add(CC_SOUP.translate("&7Click to toggle death messages."));
                lore.add("");
                lore.add(CC_SOUP.translate("&7 " + (kitPvPProfile.isDeathMessages() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Visible"));
                lore.add(CC_SOUP.translate("&7 " + (!kitPvPProfile.isDeathMessages() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&c " : "") + "Not Visible"));
                lore.add("");
                lore.add(CC_SOUP.translate("&c&lNOTE: &eThis setting includes the &lreputation &edeath messages."));
                return lore;
            }

            @Override
            public void clicked(@NotNull Player player, int slot, @NotNull ClickType clickType) {
                kitPvPProfile.setDeathMessages(!kitPvPProfile.isDeathMessages());
                kitPvPProfile.save();
            }

            @Override
            public Material getMaterial(Player player) {
                return Material.SKULL_ITEM;
            }

            @Override
            public byte getDamageValue(@NotNull Player player) {
                return 1;
            }
        });

        buttons.put(8, new Button() {
            @Override
            public String getName(Player player) {
                return CC_SOUP.translate("&6&lTimer on Scoreboard");
            }

            @Override
            public List<String> getDescription(Player player) {
                List<String> lore = Lists.newArrayList();
                lore.add(CC_SOUP.translate("&7Click to toggle timers on the scoreboard."));
                lore.add("");
                lore.add(CC_SOUP.translate("&7 " + (kitPvPProfile.isTimerOnScoreboard() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&a " : "") + "Visible"));
                lore.add(CC_SOUP.translate("&7 " + (!kitPvPProfile.isTimerOnScoreboard() ? CC_SOUP.getUNICODE_ARROW_RIGHT() + "&c " : "") + "Not Visible"));
                lore.add("");
                lore.add(CC_SOUP.translate("&c&lNOTE: &eThis setting excludes the LunarClient \"Cooldowns\" mod."));
                lore.add(CC_SOUP.translate("&7It will still appear."));
                return lore;
            }

            @Override
            public void clicked(@NotNull Player player, int slot, @NotNull ClickType clickType) {
                kitPvPProfile.setTimerOnScoreboard(!kitPvPProfile.isTimerOnScoreboard());
                kitPvPProfile.save();
            }

            @Override
            public Material getMaterial(Player player) {
                return Material.WATCH;
            }

            @Override
            public byte getDamageValue(@NotNull Player player) {
                return 1;
            }
        });

        return buttons;
    }

    @Override
    public int size(Map<Integer, Button> buttons) {
        return 9;
    }
}

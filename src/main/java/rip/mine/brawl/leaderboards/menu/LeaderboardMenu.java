package rip.mine.brawl.leaderboards.menu;

import com.mongodb.BasicDBObject;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.WordUtils;
import org.bson.Document;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.leaderboards.LeaderboardType;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.stats.StatsMenu;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.pivot.player.PlayerData;
import rip.mine.pivot.rank.Rank;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.pagination.PaginatedMenu;
import rip.mine.spartan.util.UUIDUtils;

import java.util.*;

/**
 * Created by Chris
 * Date: 17/04/2020
 * Time: 23:06
 */
@AllArgsConstructor
public class LeaderboardMenu extends PaginatedMenu {

    private final String objectName;

    @Override
    public String getPrePaginatedTitle(Player player) {
        switch (objectName) {
            case "kills":
                return "Most Kills";
            case "deaths":
                return "Most Deaths";
            case "highestKillStreak":
                return "Highest KillStreak";
            default:
                return "Top " + objectName + "'s";
        }
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        List<Document> documents = (List<Document>) Brawl.getInstance().getMongoDatabase().getCollection("profiles").find().limit(buttons.size()).sort(new BasicDBObject(objectName, -1)).into(new ArrayList());
        int i = 0;
        for (Document document : documents) {
            i++;
            UUID uuid = UUID.fromString(document.getString("uuid"));
            int objectNumber = document.getInteger(objectName);
            int finalI = i;
            String niceName = LeaderboardType.getByName(objectName).getNiceName();

            if (finalI >= 10) {
                break;
            }

            buttons.put(buttons.size(), new Button() {
                @Nullable
                @Override
                public String getName(@NotNull Player player) {
                    Rank r = PlayerData.getByUuid(player.getUniqueId()).getDisplayRank();

                    if (r == null) {
                        return ChatColor.GRAY + UUIDUtils.name(uuid);
                    }

                    return r.getColor() + UUIDUtils.name(uuid); // untested
                }

                @Nullable
                @Override
                public Material getMaterial(@NotNull Player player) {
                    return Material.SKULL_ITEM;
                }

                @Nullable
                @Override
                public List<String> getDescription(@NotNull Player player) {
                    return Arrays.asList(
                            " ",
                            CC_SOUP.translate(" &6» &7" + WordUtils.capitalize(niceName) + ": &6" + objectNumber),
                            CC_SOUP.translate(" &6» &7Position: &6#" + finalI),
                            " ",
                            CC_SOUP.translate("&7&oClick to view stats")
                    );
                }

                @Override
                public void clicked(Player player, int slot, ClickType clickType) {
                    KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(uuid);
                    new StatsMenu(kitPvPProfile).openMenu(player);
                }
            });
        }

        return buttons;
    }
}

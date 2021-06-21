package rip.mine.brawl.bounties.menu;

import com.mongodb.BasicDBObject;
import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.database.MongoUtils;
import rip.mine.brawl.util.CC;
import rip.mine.brawl.util.NumberUtil;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.pagination.PaginatedMenu;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.spartan.util.UUIDUtils;

import java.util.*;

/**
 * Created by Chris
 * Date: 17/04/2020
 * Time: 23:06
 */
public class BountiesMenu extends PaginatedMenu {

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Bounties";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        List<Document> documents = (List<Document>) Brawl.getInstance().getMongoDatabase().getCollection("profiles").find().limit(buttons.size()).sort(new BasicDBObject("bounty", -1)).into(new ArrayList());
        int i = 0;
        for (Document document : documents) {
            i++;
            UUID uuid = UUID.fromString(document.getString("uuid"));
            int amount = document.getInteger("bounty");
            int finalI = i;
            if (amount > 1) {
                buttons.put(buttons.size(), new Button() {

                    @Override
                    public String getName(@NotNull Player player) {
                        return null;
                    }

                    @Override
                    public Material getMaterial(@NotNull Player player) {
                        return null;
                    }

                    @Override
                    public List<String> getDescription(@NotNull Player player) {
                        return null;
                    }

                    @Override
                    public ItemStack getButtonItem(Player player) {
                        String name = UUIDUtils.name(uuid);

                        ItemStack item = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
                        SkullMeta meta = (SkullMeta) item.getItemMeta();
                        meta.setOwner(ChatColor.stripColor(name));
                        item.setItemMeta(meta);

                        return ItemBuilder.copyOf(item)
                                .name(name)
                                .data((short) 3)
                                .setLore(Arrays.asList(" ",
                                        " &6▪ &eWorth: &f" + NumberUtil.decimalFormat.format(amount) + " &6coins",
                                        " &6▪ &eBounty Rank: &b" + MongoUtils.getFormattedRanking(uuid.toString(), "bounty"),
                                        "",
                                        CC.translate("&eStatus: ") + CC.translate(Bukkit.getPlayer(uuid).isOnline() ? "&a&lONLINE" : "&c&lOFFLINE")
                                )).build();
                    }
                });
            }
        }

        return buttons;
    }
}

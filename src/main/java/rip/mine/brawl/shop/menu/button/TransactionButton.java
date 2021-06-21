package rip.mine.brawl.shop.menu.button;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.shop.ShopItem;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import rip.mine.spartan.menu.Button;

import java.text.NumberFormat;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Created by ScoreBoardAPI devscoreboardapi@gmail.com on 11/2/2020.
 */
public class TransactionButton extends Button {

    private final ShopItem item;

    public TransactionButton(ShopItem item) {
        this.item = item;
    }

    @Override
    public void clicked(@NotNull Player player, int slot, @NotNull ClickType clickType) {

        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());

        if (kitPvPProfile.getCoins() < item.getCoins()) {
            player.sendMessage(ChatColor.RED + "You don't have enough coins to purchase that item.");
            return;
        }

        kitPvPProfile.setCoins(kitPvPProfile.getCoins() - item.getCoins());
        if (item.getCommand() != null) {
            Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), String.format(item.getCommand(), player.getName(), 1));
        } else if (item.getItem() != null) {
            ItemStack itemStack = item.getItem();
            itemStack.setAmount(1);
            player.getInventory().addItem(itemStack);
        }

        player.sendMessage(ChatColor.YELLOW + "You have purchased " + WordUtils.capitalize(item.name().toLowerCase().replace("_", " ")) + " for " + NumberFormat.getCurrencyInstance(Locale.US).format(item.getCoins()));
    }

    @Nullable
    @Override
    public List<String> getDescription(@NotNull Player player) {
        return Collections.singletonList(
                ChatColor.YELLOW + "Click to purchase " + ChatColor.RED +
                        WordUtils.capitalize(item.name().toLowerCase().replace("_", " ") +
                                ChatColor.GRAY + " (" + ChatColor.GOLD + item.getCoins() + ChatColor.GRAY + ")"));
    }

    @Nullable
    @Override
    public Material getMaterial(@NotNull Player player) {
        return item.getDisplayItem();
    }

    @Nullable
    @Override
    public String getName(@NotNull Player player) {
        return ChatColor.DARK_RED + WordUtils.capitalize(item.name().toLowerCase().replace("_", " "));
    }
}
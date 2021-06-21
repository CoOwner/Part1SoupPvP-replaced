package rip.mine.brawl.commands;

import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.shop.menu.InitialShopMenu;
import rip.mine.spartan.command.Command;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

/**
 * Created by Chris
 * Date: 14/05/2020
 * Time: 23:25
 */
public class ShopCommand {

    @Command(names = "shop", permission = "")
    public static void shop(Player sender) {

        if (RegionUtil.inSpawn(sender)) {
            new InitialShopMenu().openMenu(sender.getPlayer());
            sender.sendMessage(ChatColor.YELLOW + "Opening shop...");
        } else {
            sender.sendMessage(ChatColor.YELLOW + "/shop is being worked for players that are outside of spawn.");
        }



    }
}

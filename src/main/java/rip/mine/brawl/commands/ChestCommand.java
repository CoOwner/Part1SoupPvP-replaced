package rip.mine.brawl.commands;

import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.spartan.command.Command;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/22/2020.
 */
public class ChestCommand {
    @Command(names = "chest", permission = "")
    public static void shop(Player sender) {

        if (!RegionUtil.inSpawn(sender.getLocation())) {
            sender.sendMessage(ChatColor.RED + "You can only do this at spawn.");
            return;
        }

        if (sender.hasMetadata("modmode")) {
            sender.sendMessage(ChatColor.RED + "You cannot open a chest while in mod mode.");
            return;
        }


        if (sender.hasPermission("kitpvp.enderchest")) {
            sender.openInventory(sender.getEnderChest());
            sender.sendMessage(ChatColor.YELLOW + "Opening EnderChest...");
        } else {
            sender.sendMessage(CC_SOUP.translate("&cIn order to get a private vault,"));
            sender.sendMessage(CC_SOUP.translate("&cyou need to have a donator rank."));//todo: change this
        }
    }
}

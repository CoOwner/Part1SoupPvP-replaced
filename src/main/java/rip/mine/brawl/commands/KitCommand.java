package rip.mine.brawl.commands;

import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Horse;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.brawl.kit.menu.KitSelectMenu;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.PlayerUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Created by Chris
 * Date: 29/03/2020
 * Time: 14:34
 */
public class KitCommand {

    public static double A = 0.5, B = 0.9;

    @Command(names = {"changea"}, permission = "op")
    public static void asd(Player sender, @Param(name = "sheesh", defaultValue = "GUI SHHHH") double num) {
        A = num;
        sender.sendMessage("set a");
    }

    @Command(names = {"changeb"}, permission = "op")
    public static void asda(Player sender, @Param(name = "sheesh", defaultValue = "GUI SHHHH") double num) {
        B = num;
        sender.sendMessage("set b");
    }

    @Command(names = {"kit", "kits"}, permission = "")
    public static void shop(Player sender, @Param(name = "kit", defaultValue = "GUI SHHHH") String kitName) { //todo: check message about
        // WARNING: PLAYERS CAN BYPASS KIT
        Kit kit = Brawl.getInstance().getKitHandler().getKitByName(kitName);
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(sender.getUniqueId());

        if (!sender.hasPermission("kit." + kit.getName())) {
            sender.sendMessage(ChatColor.RED + "You don't own this kit!");
            sender.sendMessage(ChatColor.GRAY + ChatColor.ITALIC.toString() + "You can purchase kits at our store");
            sender.sendMessage(ChatColor.GRAY + ChatColor.ITALIC.toString() + "Or rent it at the shop.");
            return;
        }
        
        if (!RegionUtil.inSpawn(sender)) {
            sender.sendMessage(ChatColor.RED + "You must have spawn protection to switch your kit.");
            return;
        }

        if (sender.hasMetadata("modmode")) {
            sender.sendMessage(ChatColor.RED + "You cannot apply a kit while in mod mode.");
            return;
        }

        if (kitName.equals("GUI SHHHH")) {
            new KitSelectMenu().openMenu(sender.getPlayer());
            sender.sendMessage(ChatColor.YELLOW + "Opening Kit Selection...");
            return;
        }

        if (kit == null) {
            sender.sendMessage(ChatColor.RED + "No kit by this name.");
            return;
        }

        if (!sender.hasPermission("op")) {
            if (kit.isDisabled()) {
                sender.sendMessage(ChatColor.RED + "This kit is disabled");
                sender.sendMessage(ChatColor.RED + "Reason: " + ChatColor.YELLOW + "unknown.");
                return;
            }
        }

        kit.applyKit(sender);


    }

    @Command(names = "kit toggle", permission = "op")
    public static void kitDisable(Player sender, @Param(name = "kit") String kitName) {
        Kit kit = Brawl.getInstance().getKitHandler().getKitByName(kitName);
        if (kit == null) {
            sender.sendMessage(ChatColor.RED + "No kit by this name.");
            return;
        }

        kit.setDisabled(!kit.isDisabled());
        sender.sendMessage(ChatColor.YELLOW + "The kit " + ChatColor.GOLD + kit.getName() + ChatColor.YELLOW + " toggled now equals " + ChatColor.GOLD + kit.isDisabled() + ChatColor.YELLOW + ".");
    }

    @Command(names = {"clearkit", "nokit", "removekit", "resetkit", "ck", "rk"}, permission = "")
    public static void clearkit(Player sender) {
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(sender.getUniqueId());
        UUID uuid = sender.getUniqueId();


        if (kitPvPProfile.getCurrentKit() == null) {
            sender.sendMessage(ChatColor.RED + "You do not have a kit equipped!");
            return;
        }

        if (!RegionUtil.inSpawn(sender.getLocation())) {
            sender.sendMessage(ChatColor.RED + "You must have spawn protection to clear your kit.");
            return;
        }



        PlayerUtil.reset(sender);
        sender.getActivePotionEffects().clear();
        kitPvPProfile.setPreviousKit(kitPvPProfile.getCurrentKit());
        sender.sendMessage(ChatColor.GREEN + "Your kit has been cleared.");
    }
}

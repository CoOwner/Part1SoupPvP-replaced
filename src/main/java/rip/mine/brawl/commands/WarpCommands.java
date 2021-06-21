package rip.mine.brawl.commands;

import com.google.common.base.Strings;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.warps.Warp;
import rip.mine.brawl.warps.WarpHandler;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;

public class WarpCommands {


    @Command(names = { "warps help", "warp help"}, permission = "soup.command.warp")
    public static void warpHelp(Player sender) {
        sender.sendMessage("");
        sender.sendMessage(ChatColor.GOLD + "Warp Commands");
        sender.sendMessage(ChatColor.YELLOW + "  /warp <warpName>" + ChatColor.GRAY + " (Teleport to a warp)");
        sender.sendMessage(ChatColor.YELLOW + "  /warp create <warpName>" + ChatColor.GRAY + " (Create a warp)");
        sender.sendMessage(ChatColor.YELLOW + "  /warp remove <warpName>" + ChatColor.GRAY + " (Remove a warp)");
        sender.sendMessage(ChatColor.YELLOW + "  /warp setlocation <warpName>" + ChatColor.GRAY + " (Update location of a warp)");
        sender.sendMessage(ChatColor.YELLOW + "  /warp kit [kit]" + ChatColor.GRAY + " (Restrict a warp to a kit)");
        sender.sendMessage(ChatColor.YELLOW + "  /warp save" + ChatColor.GRAY + " (Save warps)");
        sender.sendMessage(" ");
    }

    @Command(names = { "warps"}, permission = "op")
    public static void warp(Player sender) {
        WarpHandler warpHandler = Brawl.getInstance().getWarpHandler();
        sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 51));
        sender.sendMessage(ChatColor.GOLD + "Warps");
        for(Warp warp : warpHandler.getWarps().values()) {
            sender.sendMessage(ChatColor.YELLOW + "  - " + warp.getName());
        }
        sender.sendMessage(ChatColor.GRAY.toString() + ChatColor.STRIKETHROUGH + Strings.repeat("-", 51));
    }

    @Command(names = {"warp", "warpto"}, permission = "")
    public static void warp(Player sender, @Param(name = "warpName") Warp warp) {
        if(!sender.hasPermission("kitpvp.warp." + warp.getName())) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to teleport to this warp.");
            return;
        }

        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(sender.getUniqueId());
        if(!(kitPvPProfile.getPlayerState() == PlayerState.SPAWN)) {
            sender.sendMessage(ChatColor.RED + "You must have spawn protection to teleport to warps.");
            return;
        }

        if(warp.getKit() != null) {
            warp.getKit().applyKit(sender);
        }
        sender.sendMessage(ChatColor.YELLOW + "Warped to " + ChatColor.GOLD + warp.getName() + ChatColor.YELLOW + ".");
        sender.teleport(warp.getLocation());
    }

    @Command(names = {"warp create", "warps create"}, permission = "op")
    public static void create(Player sender, @Param(name = "warpName") String name) {

        WarpHandler warpHandler = Brawl.getInstance().getWarpHandler();
        if(warpHandler.getWarp(name) != null) {
            sender.sendMessage(ChatColor.RED + "Warp '" + name + "' is already created!");
            return;
        }

        warpHandler.createWarp(name, sender.getLocation());
        sender.sendMessage(ChatColor.YELLOW + "You have created the warp " + ChatColor.GOLD + name + ChatColor.YELLOW + ".");
        sender.sendMessage(ChatColor.RED + ChatColor.BOLD.toString() + "NOTE: " + ChatColor.YELLOW + "Remember to save warps using" + ChatColor.RED + "\"/warp save\"" + ChatColor.RED + ".");
    }

    @Command(names = {"warp remove", "warps remove"}, permission = "op")
    public static void remove(Player sender, @Param(name = "warpName") Warp warp) {

        sender.sendMessage(ChatColor.YELLOW + "You have removed the warp " + ChatColor.GOLD + warp.getName() + ChatColor.YELLOW + ".");
        Brawl.getInstance().getWarpHandler().removeWarp(warp.getName());
        sender.sendMessage(ChatColor.RED + ChatColor.BOLD.toString() + "NOTE: " + ChatColor.YELLOW + "Remember to save warps using" + ChatColor.RED + "\"/warp save\"" + ChatColor.RED + ".");
    }

    @Command(names = {"warp setlocation", "warps setlocation"}, permission = "op")
    public static void setLocation(Player sender, @Param(name = "warpName") Warp warp) {
        warp.setLocation(sender.getLocation());
        sender.sendMessage(ChatColor.YELLOW + "You have updated the location for the warp " + ChatColor.GOLD + warp.getName() + ChatColor.YELLOW + ".");
        sender.sendMessage(ChatColor.RED + ChatColor.BOLD.toString() + "NOTE: " + ChatColor.YELLOW + "Remember to save warps using" + ChatColor.RED + "\"/warp save\"" + ChatColor.RED + ".");
    }


    @Command(names = {"warp kit", "warps kit"}, permission = "op")
    public static void setKit(Player sender, @Param(name = "warpName") Warp warp, @Param(name = "kitName", defaultValue = "none") String kitName) {
        Kit kit = Brawl.getInstance().getKitHandler().getKitByName(kitName);

        warp.setKit(kit);

        sender.sendMessage(ChatColor.YELLOW + "You have set the warp kit restriction to " + ChatColor.GOLD + (kit == null ? "None" : kit.getName()) + ChatColor.YELLOW + ".");
        sender.sendMessage(ChatColor.RED + ChatColor.BOLD.toString() + "NOTE: " + ChatColor.YELLOW + "Remember to save warps using" + ChatColor.RED + "\"/warp save\"" + ChatColor.RED + ".");
    }


    @Command(names = {"warp save", "warps save"}, permission = "op")
    public static void save(Player sender) {

        Brawl.getInstance().getWarpHandler().save();
        sender.sendMessage(ChatColor.YELLOW + "Saved warp(s).");
    }
}


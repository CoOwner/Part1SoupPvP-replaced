package rip.mine.brawl.region.command;

import rip.mine.brawl.Brawl;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import com.google.common.base.Strings;
import rip.mine.brawl.region.Region;
import rip.mine.brawl.region.Tag;
import rip.mine.brawl.region.select.Selection;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public class RegioningCommands {
    @Command(names = {"rg", "region", "rg help", "region help", "rg ?", "region ?"}, permission = "kitpvp.region.admin")
    public static void regionHelp(final Player sender) {
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
        sender.sendMessage(ChatColor.GOLD + "Region Commands");
        sender.sendMessage(ChatColor.WHITE + "  /region create <regionName> <regionType>" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Create a region.");
        sender.sendMessage(ChatColor.WHITE + "  /region remove <regionName>" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Remove a region.");
        sender.sendMessage(ChatColor.WHITE + "  /region list" + ChatColor.GRAY + " - " + ChatColor.WHITE + "List all region and region types.");
        sender.sendMessage(ChatColor.WHITE + "  /region wand" + ChatColor.GRAY + " - " + ChatColor.WHITE + "Grants region wand.");
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
    }

    @Command(names = {"rg remove", "region remove"}, permission = "kitpvp.region.admin")
    public static void del(final Player sender, @Param(name = "regionName") String name) {
        if (Brawl.getInstance().getRegionHandler().getRegion(name) == null) {
            sender.sendMessage(ChatColor.RED + "The region '" + name + "' does not exist!");
            return;
        }
        Brawl.getInstance().getRegionHandler().deleteRegion(name);
        sender.sendMessage(ChatColor.YELLOW + "You have removed region " + ChatColor.GREEN + name + ChatColor.YELLOW + ".");
        Brawl.getFlatFileJsonDataHandler().saveRegions();
    }

    @Command(names = {"rg wand", "region wand"}, permission = "kitpvp.region.admin")
    public static void regionWand(final Player sender) {
        if (sender.getInventory().contains(Selection.SELECTION_WAND)) {
            sender.sendMessage(ChatColor.RED + "You already have a " + ChatColor.BOLD + "Region Wand" + ChatColor.RED + " in your inventory");
            return;
        }
        sender.getInventory().addItem(Selection.SELECTION_WAND);
        sender.sendMessage(ChatColor.YELLOW + "You have been given the " + ChatColor.GREEN + "Region Wand" + ChatColor.YELLOW + ".");
        sender.sendMessage(ChatColor.WHITE + "  Left Click" + ChatColor.GREEN + " Selects location 1");
        sender.sendMessage(ChatColor.WHITE + "  Right Click" + ChatColor.GREEN + " Selects locaiton 2");
    }

    @Command(names = {"rg create", "region create"}, permission = "kitpvp.region.admin")
    public static void create(final Player sender, @Param(name = "name") String name, @Param(name = "type") final String type) {
        final Selection sel = Selection.createOrGetSelection(sender);
        final Tag tag = Tag.valueOf(type);
        if (tag == null) {
            sender.sendMessage(ChatColor.RED + "Type invalid");
            return;
        }
        Bukkit.broadcastMessage(sel.toString());
        if (sel != null) {
            if (!sel.isFullObject()) {
                sender.sendMessage(ChatColor.RED + "Please select a region.");
                return;
            }
            final Region region = sel.getCuboid();
            region.setName(name);
            region.setType(tag);
            if (Brawl.getInstance().getRegionHandler().getRegion(name) != null) {
                sender.sendMessage(ChatColor.RED + "The region '" + name + "' already exists!");
                return;
            }
            Bukkit.broadcastMessage(region.toString());
            Brawl.getInstance().getRegionHandler().addRegion(region);
            sender.sendMessage(ChatColor.YELLOW + "Region " + ChatColor.GREEN + region + ChatColor.YELLOW + " created.");
            Brawl.getFlatFileJsonDataHandler().saveRegions();
        } else {
            sender.sendMessage(ChatColor.RED + "Your selection is null");
        }
    }

    @Command(names = {"rg setfirstlocation", "region setfirstlocation"}, permission = "kitpvp.region.admin")
    public static void setFirstLocation(final Player sender) {
        final Selection selection = Selection.createOrGetSelection(sender);
        selection.setPoint1(sender.getLocation());
        final Block clicked = sender.getLocation().getBlock();
        String message = ChatColor.YELLOW + "Set first position set to " + ChatColor.GREEN + "(" + clicked.getX() + ", " + clicked.getY() + ", " + clicked.getZ() + ")" + ChatColor.YELLOW + ".";
        if (selection.isFullObject()) {
            message = message + ChatColor.GRAY + " (" + selection.getCuboid().volume() + " blocks)";
        }
        sender.sendMessage(message);
    }

    @Command(names = {"rg setsecondlocation", "region setsecondlocation"}, permission = "kitpvp.region.admin")
    public static void setSecondLocation(final Player sender) {
        final Selection selection = Selection.createOrGetSelection(sender);
        selection.setPoint2(sender.getLocation());
        final Block clicked = sender.getLocation().getBlock();
        String message = ChatColor.YELLOW + "Set second position set to " + ChatColor.GREEN + "(" + clicked.getX() + ", " + clicked.getY() + ", " + clicked.getZ() + ")" + ChatColor.YELLOW + ".";
        if (selection.isFullObject()) {
            message = message + ChatColor.GRAY + " (" + selection.getCuboid().volume() + " blocks)";
        }
        sender.sendMessage(message);
    }

    @Command(names = {"rg list", "region list"}, permission = "kitpvp.region.admin")
    public static void list(final Player sender) {
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
        sender.sendMessage(ChatColor.GREEN + "Region List");
        for (final Region reg : Brawl.getInstance().getRegionHandler().getRegions()) {
            final String msg = String.format("  §d%s§7(%s) §7- (§f%s, %s, %s§7)§d, §7(§f%s, %s, %s§7)", reg.getName(), reg.getType(), reg.getLowerCorner().getBlockX(), reg.getLowerCorner().getBlockY(), reg.getLowerCorner().getBlockZ(), reg.getUpperCorner().getBlockX(), reg.getUpperCorner().getBlockY(), reg.getUpperCorner().getBlockZ());
            sender.sendMessage(msg);
        }
        sender.sendMessage("");
        sender.sendMessage(ChatColor.GREEN + "Region Types");
        Tag[] values;
        for (int length = (values = Tag.values()).length, i = 0; i < length; ++i) {
            final Tag tag = values[i];
            sender.sendMessage(ChatColor.WHITE + "  " + tag.toString());
        }
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 50));
    }
}

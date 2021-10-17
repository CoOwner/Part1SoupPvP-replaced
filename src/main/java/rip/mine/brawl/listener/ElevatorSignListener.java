package rip.mine.brawl.listener;

import rip.mine.brawl.util.CC_SOUP;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;

/**
 * Created by Wifa
 * On 12/10/2019 at 22:16
 */
public class ElevatorSignListener implements Listener {

    @EventHandler
    public void onSignElevator(PlayerInteractEvent e) {
        if (e.getClickedBlock() == null) {
            return;
        }
        Block block = e.getClickedBlock();
        BlockState state = block.getState();
        if (state instanceof Sign) {
            if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
                Sign sign = (Sign) state;
                double zdif = Math.abs(e.getPlayer().getLocation().getZ() - block.getLocation().getZ());
                double xdif = Math.abs(e.getPlayer().getLocation().getX() - block.getLocation().getX());
                String lineOne = sign.getLine(1);
                String lineTwo = sign.getLine(2);
                if (ChatColor.stripColor(lineOne).equalsIgnoreCase("[Elevator]")) {
                    if (zdif < 3.0D && xdif < 3.0D) {
                        if (ChatColor.stripColor(lineTwo).equalsIgnoreCase("Up")) {
                            e.getPlayer().teleport(this.teleportSpotUp(block.getLocation(), block.getLocation().getBlockY(), 254));
                            System.out.println("================================================================");
                            System.out.println("Bitch (UP) movement");
                            System.out.println("================================================================");
                        }
                        if (ChatColor.stripColor(lineTwo).equalsIgnoreCase("Down")) {
                            e.getPlayer().teleport(this.teleportSpotDown(block.getLocation(), block.getLocation().getBlockY(), 1));
                            System.out.println("================================================================");
                            System.out.println("Bitch (DOWN) movement");
                            System.out.println("================================================================");
                        }
                    } else {
                        e.getPlayer().sendMessage(ChatColor.RED + "You must be standing next to the sign!");
                    }
                }
                e.setCancelled(true);
            }
        }
    }

    public Location teleportSpotUp(Location loc, int min, int max) {
        int k = min;
        while (k < max) {
            Material m = new Location(loc.getWorld(), loc.getBlockX(), k - 1, loc.getBlockZ()).getBlock().getType();
            Material m1 = new Location(loc.getWorld(), loc.getBlockX(), k, loc.getBlockZ()).getBlock().getType();
            Material m2 = new Location(loc.getWorld(), loc.getBlockX(), (k + 1), loc.getBlockZ()).getBlock().getType();
            if (m1.equals(Material.AIR) && m2.equals(Material.AIR) && m.isSolid() && !m.equals(Material.SIGN_POST) && !m.equals(Material.WALL_SIGN)) {
                return new Location(loc.getWorld(), loc.getBlockX(), k, loc.getBlockZ()).add(0.5, 0, 0.5);
            }
            ++k;
        }
        return new Location(loc.getWorld(), loc.getBlockX(), loc.getWorld().getHighestBlockYAt(loc.getBlockX(), loc.getBlockZ()), loc.getBlockZ()).add(0.5, 0, 0.5);
    }


    public Location teleportSpotDown(Location loc, int min, int max) {
        int k = min;
        while (k > max) {
            Material m = new Location(loc.getWorld(), loc.getBlockX(), k - 1, loc.getBlockZ()).getBlock().getType();
            Material m1 = new Location(loc.getWorld(), loc.getBlockX(), k, loc.getBlockZ()).getBlock().getType();
            Material m2 = new Location(loc.getWorld(), loc.getBlockX(), (k + 1), loc.getBlockZ()).getBlock().getType();
            if (m1.equals(Material.AIR) && m2.equals(Material.AIR) && m.isSolid() && !m.equals(Material.SIGN_POST) && !m.equals(Material.WALL_SIGN)) {
                return new Location(loc.getWorld(), loc.getBlockX(), k, loc.getBlockZ()).add(0.5, 0, 0.5);
            }
            --k;
        }
        return new Location(loc.getWorld(), loc.getBlockX(), loc.getWorld().getHighestBlockYAt(loc.getBlockX(), loc.getBlockZ()), loc.getBlockZ()).add(0.5, 0, 0.5);
    }

    @EventHandler
    public void onSignChange(SignChangeEvent e) {
        Player player = e.getPlayer();
        if (e.getLine(1).equalsIgnoreCase("Elevator")) {
            if (e.getLine(2).equalsIgnoreCase("Up")) {
                e.setLine(1, CC_SOUP.translate("&6[Elevator]"));
                e.setLine(2, CC_SOUP.translate("&0Up"));

                player.sendMessage(ChatColor.GREEN + "New Elevator: " + ChatColor.WHITE + "Up");
                return;
            }
            if (e.getLine(2).equalsIgnoreCase("Down")) {
                e.setLine(1, CC_SOUP.translate("&6[Elevator]"));
                e.setLine(2, CC_SOUP.translate("&0Down"));

                player.sendMessage(ChatColor.GREEN + "New Elevator: " + ChatColor.WHITE + "Down");
            }
        }
    }
}

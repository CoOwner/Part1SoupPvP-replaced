package rip.mine.brawl.listener;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.util.CC_SOUP;
import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import rip.mine.pivot.commands.impl.staff.inventory.RepairCommand;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/23/2020.
 */
public class RepairSignListener implements Listener {

    @EventHandler
    public void onSignRefill(PlayerInteractEvent e) {
        if (e.getClickedBlock() == null) {
            return;
        }
        Block block = e.getClickedBlock();
        BlockState state = block.getState();
        if (state instanceof Sign) {
            if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
                Sign sign = (Sign) state;
                String lineOne = sign.getLine(0);
                String lineTwo = sign.getLine(1);
                String lineThree = sign.getLine(2);
                int cost = 500;
                if (ChatColor.stripColor(lineOne).equalsIgnoreCase("Repair Armour")) {
                    if (ChatColor.stripColor(lineTwo).equalsIgnoreCase("Click to repair")) {
                        if (ChatColor.stripColor(lineThree).equalsIgnoreCase("Coins: " + cost)) {
                            KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(e.getPlayer().getUniqueId());

                            if (kitPvPProfile.getCoins() < cost) {
                                e.getPlayer().sendMessage(ChatColor.RED + "You don't have enough coins for this!");
                                return;
                            }

                            kitPvPProfile.setCoins(kitPvPProfile.getCoins() - cost);

                            ItemStack helmet = e.getPlayer().getInventory().getHelmet();
                            ItemStack chest = e.getPlayer().getInventory().getChestplate();
                            ItemStack legs = e.getPlayer().getInventory().getLeggings();
                            ItemStack boots = e.getPlayer().getInventory().getBoots();

                            if (helmet == null && chest == null && legs == null && boots == null) {
                                e.getPlayer().sendMessage(ChatColor.RED + "You aren't wearing any armour.");
                                return;
                            }

                            if (helmet != null) {
                                helmet.setDurability((short) 0);
                            }

                            if (chest != null) {
                                chest.setDurability((short) 0);
                            }

                            if (legs != null) {
                                legs.setDurability((short) 0);
                            }

                            if (boots != null) {
                                boots.setDurability((short) 0);
                            }

                            e.getPlayer().updateInventory();
                            e.getPlayer().sendMessage(ChatColor.GREEN + "All equipped amour has been repaired.");

                        }
                    }
                }
                e.setCancelled(true);
            }
        }
    }



    @EventHandler
    public void onSignChange(SignChangeEvent e) {
        if (e.getLine(0).equalsIgnoreCase("[Repair]")) {
            e.setLine(0, CC_SOUP.translate("&6Repair Armour"));
            e.setLine(1, CC_SOUP.translate("Click to repair"));
            e.setLine(2, CC_SOUP.translate("Coins: 500"));
        }
    }
}
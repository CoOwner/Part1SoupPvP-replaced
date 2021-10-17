package rip.mine.brawl.listener;

import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.PlayerUtil;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/22/2020.
 */
public class ResetInventoryListener implements Listener {

    @EventHandler
    public void onSignRefill(PlayerInteractEvent e) {

        Player player = e.getPlayer();

        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());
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
                if (ChatColor.stripColor(lineOne).equalsIgnoreCase("Reset Inv")) {
                    if (ChatColor.stripColor(lineTwo).equalsIgnoreCase("Click to reset")) {

                        PlayerUtil.reset(e.getPlayer());
                        e.getPlayer().getActivePotionEffects().clear();
                        kitPvPProfile.setPreviousKit(kitPvPProfile.getCurrentKit());
                    }
                }
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onSignChange(SignChangeEvent e) {
        if (e.getLine(1).equalsIgnoreCase("[Reset]")) {
            e.setLine(0, CC_SOUP.translate("&6Reset Inv"));
            e.setLine(1, CC_SOUP.translate("Click to reset"));
        }
    }
}
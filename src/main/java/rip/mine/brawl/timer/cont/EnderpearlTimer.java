package rip.mine.brawl.timer.cont;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.timer.utils.PlayerTimer;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 05/04/2020
 * Time: 23:39
 */
public class EnderpearlTimer implements Listener {

    @EventHandler
    public void onEnderpearl(PlayerInteractEvent e) {
        Player p = e.getPlayer();

        if (e.getItem() != null && e.getItem().getType() == Material.ENDER_PEARL) {
            if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
                e.setCancelled(true);
                return;
            }
            if (e.getAction() == Action.RIGHT_CLICK_AIR && p.getGameMode() != GameMode.CREATIVE) {
                if (PlayerTimer.isOnCooldown("enderpearl", p)) {
                    p.sendMessage(CC_SOUP.translate("&cYou can do this in another &l" + PlayerTimer.getCooldownForPlayerInt("enderpearl", p) + "s&c."));
                    e.setCancelled(true);
                    return;
                }
                PlayerTimer.addCooldown("enderpearl", p, 16);
                LunarClientAPI.getInstance().sendCooldown(p, new LCCooldown("enderpearl", 16L, TimeUnit.SECONDS, Material.ENDER_PEARL));
            }
        }
    }
}

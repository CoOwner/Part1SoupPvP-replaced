package rip.mine.brawl.listener;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCNotification;
import com.lunarclient.bukkitapi.object.LCWaypoint;
import com.lunarclient.bukkitapi.object.MinimapStatus;
import com.lunarclient.bukkitapi.object.TitleType;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.ProfileData;
import rip.mine.brawl.timer.utils.PlayerTimer;
import rip.mine.brawl.util.CC;
import rip.mine.brawl.util.PlayerUtil;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.piston.Piston;

import java.time.Duration;

/**
 * Created by Chris
 * Date: 22/03/2020
 * Time: 14:08
 */
public class ConnectListener implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        PlayerUtil.reset(p);

        KitPvPProfile kitPvPProfile = new KitPvPProfile(e.getPlayer().getUniqueId());
        e.setJoinMessage(null);

//        p.sendMessage(CC.translate("&7&o*This is a beta, report bugs*"));
        LunarClientAPI.getInstance().sendTitle(p, TitleType.TITLE,CC.translate("&6&lMine.RIP &e&lBrawl"), Duration.ofMillis(5000));
        LunarClientAPI.getInstance().sendTitle(p, TitleType.SUBTITLE,CC.translate("&7&oAlpha Season"), Duration.ofMillis(5700));
        LunarClientAPI.getInstance().setCompetitiveGame(p, true);
        LunarClientAPI.getInstance().setMinimapStatus(p, MinimapStatus.NEUTRAL);
        LunarClientAPI.getInstance().sendNotification(p, new LCNotification("Welcome to MineRIP", Duration.ofSeconds(3L)));
            LunarClientAPI.getInstance().sendWaypoint(p, new LCWaypoint("Spawn", Bukkit.getWorld("world").getSpawnLocation(), 22000, true));
        if (kitPvPProfile.getBounty() >= 50) {
            p.sendMessage(CC.translate("&c&lCAUTION: &eYou have a bounty of " + kitPvPProfile.getBounty()));
        }

    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e) {
        e.setQuitMessage(null);
        Player p = e.getPlayer();
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(p.getUniqueId());

        XPBarTimer.remove(p);
        boolean kill = false;

        if (kill) {
            p.setHealth(0);
        }

        PlayerUtil.reset(p);
        if (PlayerTimer.isOnCooldown("pvpTag", p)) {
            kill = true;
            ProfileData.addDeaths(p, 1);
            System.out.println(p.getName() + " has combat logged and killed.");
        } else if (PlayerTimer.isOnCooldown("pvpTag", p) && e.getPlayer().hasMetadata("frozen") || Piston.getInstance().getServerManager().isFrozen()) { // If they're frozen or the server is
            System.out.println(p.getName() + " has combat logged but the server is frozen so player is still alive.");
        }
    }
}

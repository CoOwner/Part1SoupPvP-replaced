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
import rip.mine.brawl.BrawlConstants;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.timer.utils.PlayerTimer;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.PlayerUtil;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.util.CC;
import rip.mine.pivot.util.StringUtil;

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
        e.setJoinMessage(null);

//        p.sendMessage(CC.GRAY + PivotConstants.CHAT_BAR);
//        p.sendMessage("");
        p.sendMessage(CC.YELLOW + "Welcome to" + CC.B_GOLD + " Mine RIP " + CC.YELLOW + "Brawl // SoupPvP");
        p.sendMessage("");
        p.sendMessage(CC.YELLOW + "Current Season: " + BrawlConstants.SOUP_SEASON + CC.GRAY + " (Started October 10th)");
        p.sendMessage(CC.B_RED + "Remember! " + CC.GRAY + "If you find any issues, report it to a staff member.");
//        p.sendMessage("");
//        p.sendMessage(CC.B_AQUA + "NEW" + CC.YELLOW + " Features:");
//        p.sendMessage(CC.YELLOW + "• " + CC.AQUA + "1v1 Warps " + CC.GRAY + "(/warps)");
//        p.sendMessage(CC.YELLOW + "• " + CC.AQUA + "Chests " + CC.GRAY + "(/chest)");
//        p.sendMessage(CC.YELLOW + "• " + CC.AQUA + "New Killstreak items " + CC.D_AQUA + "(/killstreaks)");
        p.sendMessage("");
        p.sendMessage(CC.GRAY + "TIP: Like us on NameMC to receive a free death effect and receive a pretty prefix with aqua color! " + CC.AQUA + "https://namemc.com/server/mine.rip/");
        p.sendMessage("");
        //        p.sendMessage(CC.GRAY + PivotConstants.CHAT_BAR);
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(e.getPlayer().getUniqueId());

        p.getActivePotionEffects().clear();
        kitPvPProfile.setPreviousKit(kitPvPProfile.getCurrentKit());
        PlayerUtil.reset(p);
//        p.sendMessage(CC.translate("&7&o*This is a beta, report bugs*"));
        LunarClientAPI.getInstance().sendTitle(p, TitleType.TITLE, CC_SOUP.translate("&6&lMine.RIP &e&lSoupPvP"), Duration.ofMillis(5000));
        LunarClientAPI.getInstance().sendTitle(p, TitleType.SUBTITLE, CC_SOUP.translate("&7&oSeason 1"), Duration.ofMillis(5900));
        LunarClientAPI.getInstance().setCompetitiveGame(p, true);
        LunarClientAPI.getInstance().setMinimapStatus(p, MinimapStatus.NEUTRAL);
        LunarClientAPI.getInstance().sendNotification(p, new LCNotification("Welcome to MineRIP", Duration.ofSeconds(3L)));
        LunarClientAPI.getInstance().sendWaypoint(p, new LCWaypoint("Spawn", Bukkit.getWorld("world").getSpawnLocation(), 22000, true));

        if (kitPvPProfile.getBounty() >= 50) {
            p.sendMessage(CC_SOUP.translate("&c&lCAUTION! &eYou have a bounty of " + kitPvPProfile.getBounty()));
        }

            kitPvPProfile.setCombatLogger(false);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e) {
        e.setQuitMessage(null);
        Player p = e.getPlayer();
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(p.getUniqueId());

        PlayerUtil.reset(p);
        XPBarTimer.remove(p);


//        if (!RegionUtil.inSpawn(p) || PlayerTimer.isOnCooldown("pvpTag", p.getUniqueId())) {
//            p.damage(10000);
//            kitPvPProfile.setDeaths(kitPvPProfile.getDeaths() + 1);
//        }
        if (PlayerTimer.isOnCooldown("pvpTag", p.getUniqueId())) {
//            p.damage(10000); //THIS IS CAUSING THE SPOOFED PLAYER TO APPEAR, HOW TO FIX
            kitPvPProfile.setDeaths(kitPvPProfile.getDeaths() + 1);
            kitPvPProfile.setCombatLogger(true);

            System.out.println(p.getName() + " has combat logged and killed.");
        }
    }
}

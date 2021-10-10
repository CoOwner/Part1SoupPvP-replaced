package rip.mine.brawl.listener;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.util.CC_SOUP;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import rip.mine.spartan.util.UUIDUtils;

/**
 * Created by Chris
 * Date: 26/04/2020
 * Time: 02:39
 */
public class BountyListener implements Listener {

    @EventHandler
    public void onBountyClaim(PlayerDeathEvent e) {
        if (e.getEntity() != null && e.getEntity().getKiller() != null) {
            KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(e.getEntity().getUniqueId());
            Player ekiller = e.getEntity().getKiller();
            KitPvPProfile killer = KitPvPProfile.getByUuid(ekiller.getUniqueId());

            if (kitPvPProfile.getBounty() > 0) {
                ekiller.playSound(ekiller.getLocation(), Sound.ORB_PICKUP, 1.0f, 1.0f);
                Bukkit.broadcastMessage(CC_SOUP.translate("&6&l[BOUNTY] " + UUIDUtils.name(killer.getUuid()) + " &fhas claimed " + UUIDUtils.name(e.getEntity().getUniqueId()) + "'s &fbounty of &e" + kitPvPProfile.getBounty() + " coins&f."));
                killer.setCoins(killer.getCoins() + kitPvPProfile.getBounty());
                kitPvPProfile.setBounty(0);
                kitPvPProfile.save();
                killer.save();
            }
        }
    }
}

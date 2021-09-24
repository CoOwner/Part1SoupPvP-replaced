package rip.mine.brawl.nametags;

import org.bukkit.entity.Player;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.pivot.player.PlayerData;
import rip.mine.pivot.rank.Rank;
import rip.mine.spartan.nametag.NametagInfo;
import rip.mine.spartan.nametag.NametagProvider;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/20/2020.
 */
public class KitPvPNametagProvider extends NametagProvider {

    public KitPvPNametagProvider() {
        super("KitPvP Provider", 5);
    }

    @Override
    public NametagInfo fetchNametag(Player toRefresh, Player refreshFor) {
        Rank r = PlayerData.getByUuid(toRefresh.getUniqueId()).getDisplayRank();

        return createNametag(toRefresh, r.getColor(), "");

        //Clan viewerTeam = Clans.instance.getClanHandler().getByPlayer(refreshFor.getUniqueId());
        /*
        KitPvPProfile viewerProfile = KitPvPProfile.getByUuid(refreshFor.getUniqueId());
        Profile profile = BukkitAPI.getProfile(toRefresh.getPlayer());
        NametagInfo nametagInfo = null;

        if (viewerProfile.getFocusedUUID() != null && viewerProfile.getFocusedUUID().equals(toRefresh.getUniqueId())) {
            nametagInfo = createNametag(toRefresh, ChatColor.LIGHT_PURPLE.toString(), "");
        } /*else if (viewerProfile.isClanNameTags()) {
            if (viewerTeam != null) {
                if (viewerTeam.getMembers().containsKey(toRefresh.getUniqueId())) {
                    nametagInfo = createNametag(toRefresh, ChatColor.DARK_GREEN.toString(), "");
                }
            }

            // You always see yourself as green.*/
        /*if (refreshFor == toRefresh) {
            nametagInfo = createNametag(toRefresh, ChatColor.DARK_GREEN.toString(), "");
        }/*else {
            // rank color
            nametagInfo = createNametag(toRefresh, CC.translate(profile.getColor()), "");
        }*/

        // If nothing custom was set, fall back on yellow.
        //return (nametagInfo == null ? createNametag(toRefresh, ChatColor.RED.toString(), "") : nametagInfo);
    }

    private NametagInfo createNametag(Player toRefresh, String prefix, String suffix) {
        KitPvPProfile profile = KitPvPProfile.getByPlayer(toRefresh);

        return createNametag(profile.getLeaderboardPrefix("", " ") + prefix, suffix);
    }
}
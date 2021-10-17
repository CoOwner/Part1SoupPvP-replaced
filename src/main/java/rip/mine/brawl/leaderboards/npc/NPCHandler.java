package rip.mine.brawl.leaderboards.npc;

import com.mongodb.BasicDBObject;
import lombok.Getter;
import lombok.Setter;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.leaderboards.LeaderboardType;
import rip.mine.spartan.nametag.FrozenNametagHandler;
import rip.mine.spartan.util.UUIDUtils;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Created by Chris
 * Date: 20/09/2020
 * Time: 01:36
 */
@Getter
@Setter
public class NPCHandler {

    private UUID firstKills, secondKills, thirdKills;
    private UUID firstStreak;
    private UUID firstElo;

    public NPCHandler(Brawl plugin) {
        plugin.getServer().getPluginManager().registerEvents(new NPCListeners(plugin), plugin);
    }

    public void update() {
        for(LeaderboardType type : LeaderboardType.LEADERBOARD_TYPES) {
            Brawl.getInstance().getMongoDatabase().getCollection("profiles")
                    .find()
                    .limit(3)
                    .sort(new BasicDBObject(type.getObjectName(), -1))
                    .into(new ArrayList<>())
                    .forEach(document -> this.updateLeaderboards(type, UUID.fromString(document.getString("uuid"))));
        }
    }

    private void updateLeaderboards(LeaderboardType type, UUID uuid) {
        for(NPC npc : CitizensAPI.getNPCRegistry()) {
            if(npc.getName().toLowerCase().contains(type.getObjectName())) {
                npc.data().set(NPC.PLAYER_SKIN_UUID_METADATA, ChatColor.stripColor(UUIDUtils.name(uuid)));

                npc.despawn();
                npc.spawn(npc.getStoredLocation());
                break;
            }
        }

        switch (type) {
            case KILLS: {
                if(this.firstKills == null) {
                    this.firstKills = uuid;
                    return;
                }

                if(this.secondKills == null) {
                    this.secondKills = uuid;
                    return;
                }

                if(this.thirdKills == null) {
                    this.thirdKills = uuid;
                }
            }
            case HIGHEST_KILLSTREAK: this.firstStreak = uuid;
            case ELO: this.firstElo = uuid;
        }

        for(Player player : Bukkit.getOnlinePlayers()) {
            FrozenNametagHandler.reloadPlayer(player);
        }
    }
}

package rip.mine.brawl.leaderboards.npc;

import rip.mine.spartan.command.Command;
import rip.mine.brawl.Brawl;
import net.citizensnpcs.api.CitizensAPI;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Chris
 * Date: 20/09/2020
 * Time: 02:18
 */
public class NPCCommand {

    /*
    @Command(names = {"leaderboardnpcs despawn"}, permission = "op")
    public static void despawnNPC(Player player) {
        Brawl.getInstance().getNpcHandler().despawnLeaderboards();
        player.sendMessage(ChatColor.RED + "Leaderboard NPC's has been removed.");
    }*/

    @Command(names = {"leaderboardnpcs update"}, permission = "op")
    public static void update(Player player) {
        Brawl.getInstance().getNpcHandler().update();

        player.sendMessage(ChatColor.GREEN + "Updated npcs");
    }

    @Command(names = {"leaderboardnpcs despawnnear"}, permission = "op")
    public static void despawnNearNPCS(Player player) {

        for (Entity npc : getNearByEntities(player.getLocation(), 3)) {
            CitizensAPI.getNPCRegistry().getNPC(npc).destroy();
        }

        player.sendMessage(ChatColor.GREEN + "NPC's within a 3 block radius of your location have been despawned!");
    }

    public static List<Entity> getNearByEntities(Location loc, int radius) {
        List<Entity> entities = new ArrayList<>();

        for (Entity e : loc.getWorld().getEntities()) {
            if (loc.distance(e.getLocation()) <= radius) {
                entities.add(e);
            }
        }

        return entities;
    }
}

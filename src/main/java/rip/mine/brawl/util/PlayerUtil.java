package rip.mine.brawl.util;

import org.bukkit.craftbukkit.v1_7_R4.entity.CraftPlayer;
import org.bukkit.metadata.FixedMetadataValue;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.PlayerState;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Created by Chris
 * Date: 22/03/2020
 * Time: 13:56
 */
public class PlayerUtil {

    public static void reset(Player player) {
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());

        player.teleport(Bukkit.getWorld("world").getSpawnLocation());
        player.setHealth(20.0);
        player.setMaxHealth(20.0);
        player.setFoodLevel(20);
        player.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));

        kitPvPProfile.setCurrentKit(null);
        kitPvPProfile.setPlayerState(PlayerState.SPAWN);

        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }

        Timer.removeAllTimers(player.getUniqueId());
        resetItems(player);
    }

        public static Collection<Player> getOnlinePlayers() {
            return new ArrayList<>(Bukkit.getServer().getOnlinePlayers());
        }

        public static int getPing(Player player) {
            return ((CraftPlayer) player).getHandle().ping+1;
        }
    public static void resetItems(Player p) {
        PlayerInventory inv = p.getInventory();

        inv.clear();
        inv.setArmorContents(null);

        inv.setItem(0, Items.getKitSelector());

        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(p.getUniqueId());
        if (kitPvPProfile.getPreviousKit() != null) {
            inv.setItem(1, Items.getPreviousKit(p));
        }

        inv.setItem(3, Items.getEventHost());
        inv.setItem(4, Items.getMap(p));
        inv.setItem(5, Items.getShop());

        inv.setItem(7, Items.getLeaderboards());
        inv.setItem(8, Items.getStats(p));

        Bukkit.getScheduler().runTask(Brawl.getInstance(), p::updateInventory);
    }

    public static void giveEventItems(Player p) {
        PlayerInventory inv = p.getInventory();

        inv.clear();
        inv.setArmorContents(null);

        inv.setItem(8, Items.getEventLeave(p));
    }
}

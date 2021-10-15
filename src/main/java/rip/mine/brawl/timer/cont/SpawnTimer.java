package rip.mine.brawl.timer.cont;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.metadata.FixedMetadataValue;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.timer.utils.PlayerTimer;
import rip.mine.brawl.util.CC_SOUP;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 18/05/2020
 * Time: 19:18
 */
public class SpawnTimer implements Listener {

    private final Brawl plugin;

    public SpawnTimer(Brawl plugin) {
        this.plugin = plugin;

        plugin.getServer().getPluginManager().registerEvents(this, plugin);

        PlayerTimer.createCooldown("spawn");

        this.initRunnable();
    }

    public void initRunnable() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player online : Bukkit.getOnlinePlayers()) {
                    if (PlayerTimer.isOnCooldown("spawn", online) && PlayerTimer.getCooldownForPlayerInt("spawn", online) <= 0) {
//                        online.sendMessage(CC_SOUP.translate("&fEntering &aSpawn"));
                        online.sendMessage(CC_SOUP.translate("&eWarped to &dspawn&e."));
                        online.sendMessage(CC_SOUP.translate("&eClear your active kit by using &d/clearkit&e."));
                        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(online.getUniqueId());
                        kitPvPProfile.setPlayerState(PlayerState.SPAWN);
                        online.teleport(Bukkit.getWorld("world").getSpawnLocation());
                        online.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));
                    }
                }
            }
        }.runTaskTimer(Brawl.getInstance(), 20L, 20L);
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        if (PlayerTimer.isOnCooldown("spawn", e.getPlayer())) {
            PlayerTimer.removeCooldown("spawn", e.getPlayer());
            LunarClientAPI.getInstance().clearCooldown(e.getPlayer(), new LCCooldown("spawn", 0L, TimeUnit.MICROSECONDS, Material.WATER));
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        Location from = e.getFrom();
        Location to = e.getTo();
        if (PlayerTimer.isOnCooldown("spawn", p) && (from.getBlockX() != to.getBlockX() || from.getBlockZ() != to.getBlockZ())) {
            PlayerTimer.removeCooldown("spawn", p);
            p.sendMessage(CC_SOUP.translate("&cYour teleportation has been cancelled because you moved."));
            LunarClientAPI.getInstance().clearCooldown(p, new LCCooldown("pvpTag", 0L, TimeUnit.MICROSECONDS, Material.WATER));
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof Player && e.getDamager() instanceof Player) {
            Player d = this.getPlayer(e.getDamager());
            Player p = this.getPlayer(e.getEntity());
            if (PlayerTimer.isOnCooldown("spawn", p)) {
                PlayerTimer.removeCooldown("spawn", p);
                p.sendMessage(CC_SOUP.translate("&eYou took damage, therefore cancelling your teleport."));
                LunarClientAPI.getInstance().clearCooldown(d, new LCCooldown("spawn", 0L, TimeUnit.MICROSECONDS, Material.WATER));
            }
            if (PlayerTimer.isOnCooldown("spawn", d)) {
                PlayerTimer.removeCooldown("spawn", d);
                d.sendMessage(CC_SOUP.translate("&eYou took damage, therefore cancelling your teleport."));
                LunarClientAPI.getInstance().clearCooldown(d, new LCCooldown("spawn", 0L, TimeUnit.MICROSECONDS, Material.WATER));
            }
        }
    }

    public Player getPlayer(Entity e) {
        if (e instanceof Player) {
            return (Player) e;
        }
        if (e instanceof Projectile) {
            Projectile projectile = (Projectile) e;
            if (projectile.getShooter() != null && projectile.getShooter() instanceof Player) {
                return (Player) projectile.getShooter();
            }
        }
        return null;
    }
}

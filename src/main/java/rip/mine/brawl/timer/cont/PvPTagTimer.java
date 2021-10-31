package rip.mine.brawl.timer.cont;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.BrawlConstants;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.timer.utils.PlayerTimer;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.pivot.util.CC;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 05/04/2020
 * Time: 23:32
 */
public class PvPTagTimer implements Listener {

    private final List<String> disabledCommands;

    public PvPTagTimer() {
        this.disabledCommands = Brawl.getInstance().getConfig().getStringList("disabled-commands");
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof Player) {
            Player p = this.getPlayer(e.getEntity());
            Player d = this.getPlayer(e.getDamager());
            if (e.getEntity() instanceof Player && !(e.getDamager() instanceof EnderPearl) && !e.isCancelled()) {
                if (d == p) {
                    e.setCancelled(true);
                    return;
                }

                if (RegionUtil.inSpawn(p) && ((Player) e.getEntity()).getPlayer().getLocation().getBlockY() >= 23) {
                    d.sendMessage(ChatColor.WHITE + p.getDisplayName() + ChatColor.RED + " is inside of spawn!");
                    e.setCancelled(true);
                    return;
                }

                //Clan clan = Clans.instance.getClanHandler().getByPlayer(d.getUniqueId());
                if(d == null) {
                    return;
                }

                KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(d.getUniqueId());

                if (kitPvPProfile.getPlayerState() != PlayerState.EVENT) {
                    /*
                    if (clan != null && e.getCause() != EntityDamageEvent.DamageCause.FALL) {
                        if (clan.getMembers().containsKey(p.getUniqueId())) {
                            d.sendMessage(ChatColor.YELLOW + "Be careful, " + ChatColor.DARK_GREEN + p.getName() + ChatColor.YELLOW + " is a member of your clan!");
                        }
                    }*/


                    if (!PlayerTimer.isOnCooldown("pvpTag", p)) {
                        p.sendMessage(CC_SOUP.translate("&eYou have been engaged in &6Combat&e. &6You cannot combat-log or enter any safe-zones for &6&l" + BrawlConstants.SPAWN_TAG_TIMER + "s&e."));
                    }
                    if (!PlayerTimer.isOnCooldown("pvpTag", d)) {
                        d.sendMessage(CC_SOUP.translate("&eYou have been engaged in &6Combat&e. &6You cannot combat-log or enter any safe-zones for &6&l" + BrawlConstants.SPAWN_TAG_TIMER + "s&e."));
                    }

                    PlayerTimer.addCooldown("pvpTag", p, BrawlConstants.SPAWN_TAG_TIMER);
                    LunarClientAPI.getInstance().sendCooldown(p, new LCCooldown("pvpTag", 15L, TimeUnit.SECONDS, Material.DIAMOND_SWORD));
                    PlayerTimer.addCooldown("pvpTag", d, BrawlConstants.SPAWN_TAG_TIMER);
                    LunarClientAPI.getInstance().sendCooldown(d, new LCCooldown("pvpTag", 15L, TimeUnit.SECONDS, Material.DIAMOND_SWORD));
                }
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (e.getEntity() != null) {
            PlayerTimer.removeCooldown("pvpTag", e.getEntity());
            LunarClientAPI.getInstance().clearCooldown(e.getEntity(), new LCCooldown("pvpTag", 0L, TimeUnit.MICROSECONDS, Material.DIAMOND_SWORD));
            KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(e.getEntity().getUniqueId());
            kitPvPProfile.setKillStreak(0);
            //kitPvPProfile.setCurrentKit(null);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (e.getPlayer().isDead()) {
            PlayerTimer.removeCooldown("pvpTag", e.getPlayer());
            LunarClientAPI.getInstance().clearCooldown(e.getPlayer(), new LCCooldown("pvpTag", 0L, TimeUnit.MICROSECONDS, Material.DIAMOND_SWORD));
        }
    }

    @EventHandler
    public void onCommandPreProcess(final PlayerCommandPreprocessEvent event) {
        if (PlayerTimer.isOnCooldown("pvpTag", event.getPlayer())) {
            String command = event.getMessage();
            final String first = command.split(" ")[0];
            final int index = first.indexOf(":");
            if (index != -1) {
                command = "/" + command.substring(index + 1);
            }
            final Collection<String> restricted = this.disabledCommands;
            if (restricted != null) {
                for (final String string : restricted) {
                    if (command.startsWith(string)) {
                        event.getPlayer().sendMessage(CC_SOUP.translate("&cYou cannot do this command while PvP Tagged!"));
                        event.setCancelled(true);
                    }
                }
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

        if(e.hasMetadata("owner")) {
            return Bukkit.getPlayer(UUID.fromString(e.getMetadata("owner").get(0).asString()));
        }

        return null;
    }
}

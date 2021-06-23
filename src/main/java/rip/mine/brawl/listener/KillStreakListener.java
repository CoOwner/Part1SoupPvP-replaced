package rip.mine.brawl.listener;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.ChatColor;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.timer.utils.PlayerTimer;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.util.CC;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 16/05/2020
 * Time: 04:48
 */

//TODO: MOVED TO DEATHLISTENER (DID TODO SO IT HAS THE COLOR)

/*public class KillStreakListener implements Listener {

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (e.getEntity() != null && e.getEntity().getKiller() != null && e.getEntity().getKiller() != null) {
            Player player = e.getEntity();
            Player killer = e.getEntity().getKiller();

            KitPvPProfile playerKitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());
            KitPvPProfile killerKitPvPProfile = KitPvPProfile.getByUuid(killer.getUniqueId());


            if (playerKitPvPProfile.getKillStreak() >= 5)
                Bukkit.broadcastMessage(CC.translate(killer.getDisplayName() + " &ehas ended " + player.getDisplayName() + "&e's killstreak of &d" + killerKitPvPProfile.getKillStreak() + ChatColor.YELLOW + '!'));

            if (playerKitPvPProfile.getPlayerState() != PlayerState.EVENT && killerKitPvPProfile.getPlayerState() != PlayerState.EVENT) {
                if (playerKitPvPProfile.getKillStreak() > 3) {
                    player.sendMessage(CC.translate("&6&lSTREAK LOST! &7Amount: " + killerKitPvPProfile.getKillStreak()));
                    playerKitPvPProfile.setKillStreak(0);
                }

                String PREFIX = "&6&lSTREAK &7▏ &f" + killer.getDisplayName() + " &f";

                killerKitPvPProfile.setKillStreak(killerKitPvPProfile.getKillStreak() + 1);

                if (killerKitPvPProfile.getKillStreak() > killerKitPvPProfile.getHighestKillStreak()) {
                    killerKitPvPProfile.setHighestKillStreak(killerKitPvPProfile.getKillStreak());
                    killer.sendMessage(CC.translate("&a&lNew record! &eYou're on a killstreak of &d" + killerKitPvPProfile.getKillStreak() + "&e!"));
                }



                switch (killerKitPvPProfile.getKillStreak()) {
                    case 3:
                        killer.getInventory().setItem(8, ItemBuilder.of(Material.GOLDEN_APPLE).amount(3).build());
                        killer.sendMessage(CC.translate("&eYou have received &6Golden Apples &7(x3) &efor a streak of 3!"));
                        Bukkit.broadcastMessage(CC.translate(PREFIX + "&ehas gotten a killstreak of &d3 &eand received &d3 Golden Apples"));
                        break;
                    case 10:
                        killer.getInventory().setItem(8, ItemBuilder.of(Material.ENDER_PEARL).build());
                        killer.sendMessage(CC.translate("&eYou have received an &6Enderpearl &efor a streak of 10!"));
                        Bukkit.broadcastMessage(CC.translate(PREFIX + "has gotten a killstreak of &d10 &eand received &dan enderpearl"));
                        break;
                    case 15:
                        // TODO: Give the player the DIP Item ability
                        killer.sendMessage(CC.translate("&eYou have received the &6Dip Ability Item &efor a streak of 15!"));
                        Bukkit.broadcastMessage(CC.translate(PREFIX + "has gotten a killstreak of &d15 &eand received &dDip Ability Item"));
                        break;
                    case 20:
                        killer.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 3600, 0));
                        Bukkit.broadcastMessage(CC.translate(PREFIX + "&ehas gotten a killstreak of &d20 &eand received &dInvisibility"));
                        break;
                    case 30:
                        PlayerTimer.addCooldown("gapple", killer, 60);
                        LunarClientAPI.getInstance().sendCooldown(killer, new LCCooldown("gapple", 60L, TimeUnit.SECONDS, Material.GOLDEN_APPLE));
                        killer.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 2400, 0));
                        killer.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 600, 0));
                        killer.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 6000, 0));
                        killer.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 6000, 0));
                        killer.sendMessage(CC.translate("&eYou have received &6God Apple Effects &efor a streak of 30!"));
                        Bukkit.broadcastMessage(CC.translate(PREFIX + "&ehas gotten a killstreak of &d30 &eand received &dGod Apple"));
                        break;
                    case 40:
                        killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + 250);
                        killer.sendMessage(CC.translate("&eYou have received &6250 coins &efor a streak of 40!"));
                        Bukkit.broadcastMessage(CC.translate(PREFIX + "&ehas gotten a killstreak of &d40 &eand received &d250 coins"));
                        break;
                    case 50:
                        killer.getInventory().setItem(8, ItemBuilder.of(Material.TNT).name(CC.translate("&6&lNuke &7(Right click)")).build());
                        killer.sendMessage(CC.translate("&eYou have received &6&lNUKE &efor a streak of 50!"));
                        Bukkit.broadcastMessage(CC.translate(PREFIX + "has gotten a killstreak of &d50 &eand received &d"));
                        Bukkit.broadcastMessage(CC.translate(PREFIX + "&r: &c&oNow I am become Death, the stroyer of worlds."));
                        break;
                }
                playerKitPvPProfile.save();
                killerKitPvPProfile.save();
            }
        }
    }
}*/

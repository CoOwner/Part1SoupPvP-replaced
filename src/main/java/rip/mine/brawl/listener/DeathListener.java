package rip.mine.brawl.listener;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.KitStats;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.profile.ProfileData;
import rip.mine.brawl.timer.utils.PlayerTimer;
import rip.mine.brawl.util.AutoRespawn;
import rip.mine.brawl.util.CC;
import rip.mine.brawl.util.NumbersFormat;
import rip.mine.brawl.util.PlayerUtil;
import rip.mine.spartan.Spartan;
import rip.mine.spartan.util.ItemBuilder;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 10/04/2020
 * Time: 21:27
 */
public class DeathListener implements Listener {

    private final Map<UUID, List<DeathData>> killDatas = Maps.newHashMap();

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player player = e.getEntity();
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());
        //Clan clan = Clans.instance.getClanHandler().getByPlayer(player.getUniqueId());
        int i = 0;

        player.setExp(0.0F);
        player.setLevel(0);
        e.setDroppedExp(0);

        kitPvPProfile.changeKitStats(KitStats::addDeath);

        // Once death, you should have no kits & playerstate should be set to spawn.
        e.setDeathMessage(null);
        if (kitPvPProfile.getPlayerState() != PlayerState.EVENT) {
            kitPvPProfile.setPreviousKit(kitPvPProfile.getCurrentKit());
            kitPvPProfile.setPlayerState(PlayerState.SPAWN);
            AutoRespawn.autoRespawn(e); // No need since mSpigot got the "autorespawn" option.

            Bukkit.getScheduler().runTask(Brawl.getInstance(), () -> PlayerUtil.reset(player));
            kitPvPProfile.setCurrentKit(null);

            //Remove timers on player after death.
            if (PlayerTimer.isOnCooldown("pvpTag", player)) {
                PlayerTimer.removeCooldown("pvpTag", player);
                LunarClientAPI.getInstance().clearCooldown(e.getEntity(), new LCCooldown("pvpTag", 0L, TimeUnit.MICROSECONDS, Material.NAME_TAG));
            }

            if (PlayerTimer.isOnCooldown("enderpearl", player)) {
                PlayerTimer.removeCooldown("enderpearl", player);
                LunarClientAPI.getInstance().clearCooldown(player, new LCCooldown("enderpearl", 0L, TimeUnit.MICROSECONDS, Material.NAME_TAG));
            }

            //Timers ends

            // You shouldn't have a cooldown for any of your kits once you die. - C0an.
            Timer.timerPlayersMap.remove(player.getUniqueId());
//            LunarClientAPI.getInstance().clearCooldown(player, new LCCooldown("enderpearl", 0L, TimeUnit.MICROSECONDS, Material.WATER));


            for (ItemStack it : e.getDrops()) {
                Item item = player.getWorld().dropItem(player.getLocation().add(Spartan.RANDOM.nextInt(2) - 1, 0, Spartan.RANDOM.nextInt(2) - 1), it);
                i++;
                Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), item::remove, 5L + (4L * i));
            }

            e.getDrops().clear();

            if (player.getKiller() != null) {
                Player killer = player.getKiller();

                if(killer.getAddress().getAddress().getHostName().equals(player.getAddress().getAddress().getHostName())) {
                    killer.sendMessage(CC.translate("&c&lBoosting! &eYour statistics aren't being updated since you've killed a player on the same &6IP address as you&e."));

                    System.out.println("Skipped kill! player:" + player.getName()
                            + ", killer:" + killer.getName()
                            + ", same ip:" + player.getAddress().getAddress().getHostName());
                    return;
                }

                this.killDatas.putIfAbsent(killer.getUniqueId(), Lists.newArrayList());

                List<DeathData> deathDatas = this.killDatas.get(killer.getUniqueId());

                DeathData deathData = deathDatas.stream()
                        .filter(data -> data.uuid.equals(player.getUniqueId()))
                        .findFirst()
                        .orElse(null);

                if(deathData != null) {
                    if(++deathData.count >= 3) {
                        if(System.currentTimeMillis() < deathData.lastDeath) {
                            killer.sendMessage(CC.translate("&c&lWarning! &eYou have killed &4" + player.getName() + " &e" + deathData.count + " times in a row. No statistics were changed."));

                            System.out.println("Skipped kill! player:" + player.getName()
                                    + ", killer:" + killer.getName()
                                    + ", time:" + DurationFormatUtils.formatDurationWords(deathData.lastDeath - System.currentTimeMillis(), true, true));
                            return;
                        }

                        deathData.count = 1;
                        deathData.lastDeath = System.currentTimeMillis() + DeathData.TIME;
                    }
                } else {
                    deathDatas.add(new DeathData(player.getUniqueId()));
                }

                /*
                    This logic is used to prevent players in the same clan to boost their stats, since we allow friendly fire. - C0an.
                 */

                /*
                if(clan != null && clan.getMembers().containsKey(killer.getUniqueId())) {
                    killer.sendMessage(C.c("&cYou cannot gain stats from killing a person in your clan."));
                    ret
                }*/


                int coins = getRandom(5, 10);
                int pro_coins = getRandom(35, 50);

                KitPvPProfile killerKitPvPProfile = KitPvPProfile.getByUuid(killer.getUniqueId()); // moved here.


                if (killerKitPvPProfile.getCurrentKit().getName().equalsIgnoreCase("PRO") && killer.hasPermission("kitpvp.donator")) {
                    ProfileData.addCoins(killer, coins);
                    ProfileData.addCoins(killer, pro_coins);
                    killer.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "PRO SKILL! " + ChatColor.YELLOW + "You have received " + ChatColor.UNDERLINE + pro_coins + ChatColor.YELLOW + " extra coins for using the PRO kit.");
                } else if (killerKitPvPProfile.getCurrentKit().getName().equalsIgnoreCase("PRO")) {
                    ProfileData.addCoins(killer, coins);
                    ProfileData.addCoins(killer, 35); //cancer but aight
                    killer.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "PRO SKILL! " + ChatColor.YELLOW + "You have received " + ChatColor.UNDERLINE + "35" + ChatColor.YELLOW + " extra coins for using the PRO kit.");
                }

                if (player.hasPermission("kitpvp.worth")) {
                    killerKitPvPProfile.setCoins((int) (killerKitPvPProfile.getCoins() + getWorth(player)));
                }

                ProfileData.addCoins(killer, coins);
                ProfileData.addKills(killer, 1);
                ProfileData.addDeaths(player, 1);

                killer.sendMessage(CC.translate("&7You have received &a+" + coins + " &7coins from killing &6" + player.getDisplayName() + "&7."));


                /* Handle Elo */
//                KitPvPProfile killerKitPvPProfile = KitPvPProfile.getByUuid(killer.getUniqueId()); - moved up
                killerKitPvPProfile.changeKitStats(KitStats::addKill);

                if (kitPvPProfile.getKillStreak() >= 5)
                    Bukkit.broadcastMessage(CC.translate(killer.getDisplayName() + " &ehas ended " + player.getDisplayName() + "&e's killstreak of &d" + killerKitPvPProfile.getKillStreak() + ChatColor.YELLOW + '!'));

                if (kitPvPProfile.getPlayerState() != PlayerState.EVENT && killerKitPvPProfile.getPlayerState() != PlayerState.EVENT) {
                    if (killerKitPvPProfile.getKillStreak() > killerKitPvPProfile.getHighestKillStreak()) {
                        player.sendMessage(CC.translate("&a&lNew record! &eYou died with a killstreak of &d" + killerKitPvPProfile.getKillStreak() + "&e!"));
                        kitPvPProfile.setKillStreak(0);
                    }

                    String PREFIX = "&6&lSTREAK &7▏ &f" + killer.getDisplayName() + " &f";

                    killerKitPvPProfile.setKillStreak(killerKitPvPProfile.getKillStreak() + 1);

                    if (killerKitPvPProfile.getKillStreak() > killerKitPvPProfile.getHighestKillStreak()) {
                        killerKitPvPProfile.setHighestKillStreak(killerKitPvPProfile.getKillStreak());
                        killer.sendMessage(CC.translate("&a&lNew record! &eYou're on a killstreak of &d" + killerKitPvPProfile.getKillStreak() + "&e!"));
                    }
                    
                    switch (killerKitPvPProfile.getKillStreak()) { //redo soon
                        case 3:
                            killer.getInventory().setItem(8, ItemBuilder.of(Material.GOLDEN_APPLE).amount(3).build());
                            killer.sendMessage(CC.translate("&eYou have received &6Golden Apples &7(x3) &efor a streak of 3!"));
                            Bukkit.broadcastMessage(CC.translate(PREFIX + "&ehas gotten a killstreak of &d3 &eand received &63 Golden Apples"));
                            break;
                        case 10:
                            killer.getInventory().setItem(8, ItemBuilder.of(Material.ENDER_PEARL).build());
                            killer.sendMessage(CC.translate("&eYou have received an &6Enderpearl &efor a streak of 10!"));
                            Bukkit.broadcastMessage(CC.translate(PREFIX + "has gotten a killstreak of &d10 &eand received &dan enderpearl"));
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
                            Bukkit.broadcastMessage(CC.translate(PREFIX + "&r: &c&oNow I am become Death, the destroyer of worlds."));
                            break;
                    }
                }

                //todo: Have a conversation with a bunch of people about "PRO KIT" receiving double the elo (and maybe stealing double the elo from the dead player?)
                int winnerElo = killerKitPvPProfile.getElo();

                killerKitPvPProfile.setElo(Brawl.getInstance().getElo().getNewRating(killerKitPvPProfile.getElo(), kitPvPProfile.getElo(), 1.0));

                //KILLER MESSAGE
                killer.sendMessage(CC.translate("&a+&l" + (killerKitPvPProfile.getElo() - winnerElo) + " &arep " + "&7(Killed " + player.getDisplayName() + "&7)"));

                if (kitPvPProfile.isDeathMessages()) {
                    Bukkit.broadcastMessage(
                            ChatColor.GREEN + killer.getName() + ChatColor.BLUE + "(" + ChatColor.WHITE + (killerKitPvPProfile.getElo()) + ChatColor.BLUE + ") " + ChatColor.YELLOW + "gained " + ChatColor.WHITE + (killerKitPvPProfile.getElo() - winnerElo) + ChatColor.YELLOW + " reputation from killing " + ChatColor.RED + player.getName() + ChatColor.BLUE + "(" + ChatColor.WHITE + (kitPvPProfile.getElo()) + ChatColor.BLUE + ")");
                }

                //KILLED MESSAGE
                player.sendMessage(CC.translate("&cYou have been killed by " + killer.getDisplayName() + " &c[" + NumbersFormat.HEALTH_FORMAT.format((killer).getHealth()) + "&c❤] using &f" + killerKitPvPProfile.getCurrentKit().getName() + "&c kit."));
                kitPvPProfile.setElo(Brawl.getInstance().getElo().getNewRating(kitPvPProfile.getElo(), killerKitPvPProfile.getElo(), 0.0));
                player.sendMessage(CC.translate("&c-&l" + (killerKitPvPProfile.getElo() - winnerElo) + " &crep " + "&7(Died to " + killer.getDisplayName() + "&7)"));

                Bukkit.getScheduler().runTaskAsynchronously(Brawl.getInstance(), () -> {
                    killerKitPvPProfile.save();
                    kitPvPProfile.save();
                });
            }
        }
    }

    public double getWorth(Player player) {
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());
        double base = (Spartan.RANDOM.nextDouble() * 10D) + 30;

            base += kitPvPProfile.getCurrentKit() != null && !kitPvPProfile.getCurrentKit().isFree() ? 15 : 0;
            base += kitPvPProfile.getKillStreak();
            return base;
    }

    public static int getRandom(int lower, int upper) {
        return Brawl.getInstance().getRandom().nextInt(upper - lower + 1) + lower;
    }

    @RequiredArgsConstructor
    private static class DeathData {

        private static final long TIME = TimeUnit.MINUTES.toMillis(5L);

        private final UUID uuid;

        private int count = 1;
        private long lastDeath = System.currentTimeMillis() + TIME;
    }
}

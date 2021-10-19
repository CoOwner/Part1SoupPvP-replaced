package rip.mine.brawl.listener;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.KitStats;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.profile.ProfileData;
import rip.mine.brawl.timer.utils.PlayerTimer;
import rip.mine.brawl.util.AutoRespawn;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.NumbersFormat;
import rip.mine.brawl.util.PlayerUtil;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.player.PlayerData;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.Spartan;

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

            Kit current = kitPvPProfile.getCurrentKit();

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
            LunarClientAPI.getInstance().clearCooldown(player, new LCCooldown("enderpearl", 0L, TimeUnit.MICROSECONDS, Material.WATER));


            for (ItemStack it : e.getDrops()) {
                Item item = player.getWorld().dropItem(player.getLocation().add(Spartan.RANDOM.nextInt(2) - 1, 0, Spartan.RANDOM.nextInt(2) - 1), it);
                i++;
                Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), item::remove, 5L + (4L * i));
            }

            e.getDrops().clear();

            if (player.getKiller() != null) {
                Player killer = player.getKiller();

                if(killer.getPassenger() != null && killer.getPassenger().getUniqueId().equals(player.getUniqueId())) {
                    killer.setPassenger(null);
                    killer.eject();
                }

                PlayerData data_killer = PlayerData.getByUuidWithoutLoad((killer.getUniqueId()));

                if (killer.getAddress().getAddress().getHostAddress().equals(player.getAddress().getAddress().getHostAddress())) {
                    killer.sendMessage(CC_SOUP.translate("&c&lBoosting! &eYour statistics aren't being updated since you've killed a player on the same &6IP address as you&e."));

                    System.out.println("Skipped kill! player:" + player.getName()
                            + ", killer:" + killer.getName()
                            + ", same ip:" + player.getAddress().getAddress().getHostAddress());

                    for (Player player2 : Bukkit.getOnlinePlayers()) {
                        if (player2.hasPermission(PivotConstants.STAFF_PERMISSION)) {
                            player2.sendMessage(CC.B_RED + "Boosting! " + player.getDisplayName() + ' ' + CC.YELLOW + "is potentially boosting, the player has died to " + killer.getDisplayName() + " and they're on the same IP Address.");
                            player2.sendMessage(CC.I_GRAY + "Do not rely on these, still watch the players to get more context.");
                        }
                    }
                    return;
                }

                this.killDatas.putIfAbsent(killer.getUniqueId(), Lists.newArrayList());

                /*
                List<DeathData> deathDatas = this.killDatas.get(killer.getUniqueId());

                DeathData deathData = deathDatas.stream()
                        .filter(data -> data.uuid.equals(player.getUniqueId()))
                        .findFirst()
                        .orElse(null);

                //todo: Re-add this, removed so i can test the killing and lagging shit.
                if (deathData != null) {
                    if (++deathData.count >= 3) {
                        if (System.currentTimeMillis() < deathData.lastDeath) {
                            killer.sendMessage(CC_SOUP.translate("&c&lWarning! &eYou have killed &4" + player.getName() + " &e" + deathData.count + " times in a row. No statistics were changed."));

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
                 */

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


                if(current != null) {
                    if (current.getName().equalsIgnoreCase("PRO") && killer.hasPermission("kitpvp.donator")) {
                        killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + coins);
                        killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + pro_coins);

                    /*
                    ProfileData.addCoins(killer, coins);
                    ProfileData.addCoins(killer, pro_coins);
                     */

                        killer.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "PRO SKILL! " + ChatColor.YELLOW + "You have received " + ChatColor.UNDERLINE + pro_coins + ChatColor.YELLOW + " extra coins for using the PRO kit.");
                    } else if (current.getName().equalsIgnoreCase("PRO")) {
                        killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + coins);
                        killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + 35);
                        ProfileData.addCoins(killer, coins);
                        ProfileData.addCoins(killer, 35); //cancer but aight
                        killer.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "PRO SKILL! " + ChatColor.YELLOW + "You have received " + ChatColor.UNDERLINE + "35" + ChatColor.YELLOW + " extra coins for using the PRO kit.");
                    }
                }

                killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + coins);
                killerKitPvPProfile.setKills(killerKitPvPProfile.getKills() + 1);

                kitPvPProfile.setDeaths(kitPvPProfile.getDeaths() + 1);

                /*
                ProfileData.addCoins(killer, coins);
                ProfileData.addKills(killer, 1);
                ProfileData.addDeaths(player, 1);
                 */

                killer.sendMessage(CC_SOUP.translate("&7You have received &a+" + coins + " &7coins from killing &6" + player.getDisplayName() + "&7."));


                /* Handle Elo */
//                KitPvPProfile killerKitPvPProfile = KitPvPProfile.getByUuid(killer.getUniqueId()); - moved up
                killerKitPvPProfile.changeKitStats(KitStats::addKill);

                if (kitPvPProfile.getKillStreak() >= 5)
                    Bukkit.broadcastMessage(CC_SOUP.translate(killer.getDisplayName() + " &ehas ended " + player.getDisplayName() + "&e's killstreak of &d" + killerKitPvPProfile.getKillStreak() + ChatColor.YELLOW + '!'));

                if (kitPvPProfile.getPlayerState() != PlayerState.EVENT && killerKitPvPProfile.getPlayerState() != PlayerState.EVENT) {
                    if (killerKitPvPProfile.getKillStreak() > killerKitPvPProfile.getHighestKillStreak()) {
                        player.sendMessage(CC_SOUP.translate("&a&lNew record! &eYou died with a killstreak of &d" + killerKitPvPProfile.getKillStreak() + "&e!"));
                        kitPvPProfile.setKillStreak(0);
                    }

                    String PREFIX = "&6&lSTREAK &7▏ &f" + killer.getDisplayName() + " &f";

                    killerKitPvPProfile.setKillStreak(killerKitPvPProfile.getKillStreak() + 1);

                    if (killerKitPvPProfile.getKillStreak() > killerKitPvPProfile.getHighestKillStreak()) {
                        killerKitPvPProfile.setHighestKillStreak(killerKitPvPProfile.getKillStreak());
                        killer.sendMessage(CC_SOUP.translate("&a&lNew record! &eYou're on a killstreak of &d" + killerKitPvPProfile.getKillStreak() + "&e!"));
                    }

                    KillStreak killStreak = Brawl.getInstance().getKillStreakManager().getKillStreak(killerKitPvPProfile.getKillStreak());

                    if(killStreak != null) {
                        killStreak.onActivate(killer);

                        killer.sendMessage(CC_SOUP.translate("&eYou have received &7" + killStreak.getDisplayMessage() + " &efor a streak of " + killStreak.getStreak() + "!"));
                        Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "&ehas gotten a killstreak of &d" + killStreak.getStreak() + " &eand received &7" + killStreak.getDisplayMessage() + "&e."));
                    }

                    /*
                    switch (killerKitPvPProfile.getKillStreak()) { //redo soon
                        case 5:
                            killer.getInventory().setItem(8, ItemBuilder.of(Material.IRON_INGOT).name(ChatColor.GOLD + "Full Repair" + ChatColor.GRAY + " (Right Click)").build());
                            killer.sendMessage(CC_SOUP.translate("&eYou have received &7Full Repair &efor a streak of 5!"));
                            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "&ehas gotten a killstreak of &d3 &eand received &7Full Repair&e."));
                            break;
                        case 10:
                            killer.getInventory().setItem(8, ItemBuilder.of(Material.POTION).data((byte)8193).amount(1).build());
                            killer.sendMessage(CC_SOUP.translate("&eYou have received &dRegen V &efor a streak of 10!"));
                            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "has gotten a killstreak of &d10 &eand received &dRegen V&e."));
                            break;
                        case 15:
                            killer.getInventory().setItem(8, ItemBuilder.of(Material.GOLDEN_APPLE).amount(15).build());
                            killer.sendMessage(CC_SOUP.translate("&eYou have received &6Golden Apples &7(x15) &efor a streak of 15!"));
                            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "&ehas gotten a killstreak of &d15 &eand received &6Golden Apples"));

                            data_killer.giveCoins(15, true, "SOUP - GETTING A KILLSTREAK OF 15");
                            killer.sendMessage(ChatColor.YELLOW + "You have received" + ChatColor.RESET + " 15 " + ChatColor.GOLD + "coins for getting a killsteak of" + ChatColor.RESET + " 15 " + ChatColor.GOLD + '.');
                            break;
                        case 20:

                            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "&ehas gotten a killstreak of &d20 &eand received &7Attack Dogs&e."));
                            break;
                        case 25:
                            killer.getInventory().setItem(8, ItemBuilder.of(Material.IRON_INGOT).name(ChatColor.GRAY + "Full Repair").build());
                            killer.sendMessage(CC_SOUP.translate("&eYou have received &7Full Repair &efor a streak of 25!"));
                            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "&ehas gotten a killstreak of &d25 &eand received &7Full Repair&e."));
                            break;
                        case 30:

                            killer.sendMessage(CC_SOUP.translate("&eYou have received &dMooshroom Cow &efor a streak of 30!"));
                            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "&ehas gotten a killstreak of &d30 &eand received &dMooshroom Cow&e."));
                            break;
                        case 35:


                            killer.sendMessage(CC_SOUP.translate("&eYou have received &aSlime &efor a streak of 35!"));
                            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "&ehas gotten a killstreak of &d35 &eand received &aSlime&e."));
                            break;
                        case 40:
                            killerKitPvPProfile.setCoins(killerKitPvPProfile.getCoins() + 250);
                            killer.sendMessage(CC_SOUP.translate("&eYou have received &6250 coins &efor a streak of 40!"));
                            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "&ehas gotten a killstreak of &d40 &eand received &d250 coins&e."));
                            break;
                        case 50:
                            killer.getInventory().setItem(8, ItemBuilder.of(Material.INK_SACK).data((short) 8).name(CC_SOUP.translate("&4&lNuke &7(Right click)")).build());
                            killer.sendMessage(CC_SOUP.translate("&eYou have received &6&lNUKE &efor a streak of 50!"));
                            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "has gotten a killstreak of &d50 &eand received &4Nuke&e."));
//                            Bukkit.broadcastMessage(CC.translate(PREFIX + "&r: &c&oNow I am become Death, the destroyer of worlds."));
                            break;
                        case 60:
                            killer.getInventory().setItem(8, ItemBuilder.of(Material.BOW).name(CC_SOUP.translate("&7Wither Bow")).build());
                            killer.sendMessage(CC_SOUP.translate("&eYou have received &7Wither Bow &efor a streak of 60!"));
                            Bukkit.broadcastMessage(CC_SOUP.translate(PREFIX + "has gotten a killstreak of &d60 &eand received &0Wither Bow&e."));
                            break;
                        case 100:
//                            killer.getInventory().setItem(8, ItemBuilder.of(Material.EGG).name(CC.translate("&7Wither Bow")).build()); // spawn a horse?
//                            killer.sendMessage(CC.translate("&eYou have received &7Wither Bow &efor a streak of 60!"));
//                            Bukkit.broadcastMessage(CC.translate(PREFIX + "has gotten a killstreak of &d60 &eand received &0Wither Bow&e."));
                            break;
                    }*/
                }

                //todo: Have a conversation with a bunch of people about "PRO KIT" receiving double the elo (and maybe stealing double the elo from the dead player?)
                int winnerElo = killerKitPvPProfile.getElo();

                killerKitPvPProfile.setElo(Brawl.getInstance().getElo().getNewRating(killerKitPvPProfile.getElo(), kitPvPProfile.getElo(), 1.0));

                //KILLER MESSAGE
                killer.sendMessage(CC_SOUP.translate("&a+&l" + (killerKitPvPProfile.getElo() - winnerElo) + " &arating " + "&7(Killed " + player.getDisplayName() + "&7)"));

//                if (kitPvPProfile.isDeathMessages()) {
//                    Bukkit.broadcastMessage(
//                            ChatColor.GREEN + killer.getName() + ChatColor.BLUE + "(" + ChatColor.WHITE + (killerKitPvPProfile.getElo()) + ChatColor.BLUE + ") " + ChatColor.YELLOW + "gained " + ChatColor.WHITE + (killerKitPvPProfile.getElo() - winnerElo) + ChatColor.YELLOW + " reputation from killing " + ChatColor.RED + player.getName() + ChatColor.BLUE + "(" + ChatColor.WHITE + (kitPvPProfile.getElo()) + ChatColor.BLUE + ")");
//                }

                //KILLED MESSAGE
                if(current != null) {
                    player.sendMessage(CC_SOUP.translate("&cYou have been killed by " + killer.getDisplayName() + " &c[" + NumbersFormat.HEALTH_FORMAT.format((killer).getHealth()) + "&c❤] using &f" + current.getName() + "&c kit."));
                }

                kitPvPProfile.setElo(Brawl.getInstance().getElo().getNewRating(kitPvPProfile.getElo(), killerKitPvPProfile.getElo(), 0.0));
                player.sendMessage(CC_SOUP.translate("&c-&l" + (killerKitPvPProfile.getElo() - winnerElo) + " &crating " + "&7(Died to " + killer.getDisplayName() + "&7)"));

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

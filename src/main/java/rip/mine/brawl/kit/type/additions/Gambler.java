package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.brawl.util.trail.ParticleEffect;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class Gambler extends Kit {

    private final PotionEffectType[] badEffects = {
            PotionEffectType.SLOW, PotionEffectType.SLOW_DIGGING, PotionEffectType.HARM,
            PotionEffectType.CONFUSION, PotionEffectType.BLINDNESS, PotionEffectType.HUNGER,
            PotionEffectType.WEAKNESS, PotionEffectType.POISON, PotionEffectType.WITHER
    };

    @Override
    public Material getIcon() {
        return Material.GLASS_BOTTLE;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Item that gives you random effects",
                "that can help you positively or",
                "negatively");
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(
                Material.IRON_HELMET).build(),
                ItemBuilder.of(Material.CHAINMAIL_CHESTPLATE).build(),
                ItemBuilder.of(Material.DIAMOND_LEGGINGS).build(),
                ItemBuilder.of(Material.CHAINMAIL_BOOTS).build());
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)};
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.BLAZE_ROD).name(ChatColor.GOLD + "Gambler's Ability" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.YELLOW + "Take risky action in the hope of a desired result.").build()
        );
    }

    @Override
    public int getCost() {
        return 4500;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public int getId() {
        return 18;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        Player player = event.getPlayer();

        if((action.equals(Action.RIGHT_CLICK_AIR) || action.equals(Action.RIGHT_CLICK_BLOCK)) && this.hasEquipped(player)) {
            ItemStack item = event.getItem();

            if(item != null && item.getType() == Material.BLAZE_ROD) {
                event.setCancelled(true);
                boolean inSpawn = RegionUtil.inSpawn(player);
                if (inSpawn) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }
                if(Timer.hasTimer(player, "Gambler")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Gambler"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                PotionEffectType randomType = PotionEffectType.values()[ThreadLocalRandom.current().nextInt(PotionEffectType.values().length)];

                if(Arrays.stream(this.badEffects).anyMatch(type -> randomType.getName().equalsIgnoreCase(type.getName()))) {
                    new BukkitRunnable() {

                        int ticks = 0;
                        final long cancelTime = System.currentTimeMillis() + 5_000L;

                        @Override
                        public void run() {
                            if(System.currentTimeMillis() >= this.cancelTime) {
                                this.cancel();
                                return;
                            }

                            double angle = (double) ++this.ticks * 0.19634954084936207;
                            double cos = Math.cos(angle);
                            double sin = Math.sin(angle);

                            Location topRingLocation = player.getLocation()
                                    .clone()
                                    .add(0.1, 0, 0.1)
                                    .add(0.8 * cos, 1.4, 0.8 * sin);

                            for(int i = 0; i < 5; ++i) {
                                ParticleEffect.VILLAGER_HAPPY.display(0.0f, 0.0f, 0.0f, 1.0f, 5, topRingLocation, 50.0);
                            }
                        }
                    }.runTaskTimerAsynchronously(Brawl.getInstance(), 1L, 1L);

                    player.sendMessage(ChatColor.DARK_RED + ChatColor.BOLD.toString() + "Unlucky! " + ChatColor.RED + "You've received a bad potion effect!");
                    player.playSound(player.getLocation(), Sound.ANVIL_LAND, 1f, 1f);
                } else {
                    Firework firework = (Firework) player.getWorld().spawnEntity(player.getLocation(), EntityType.FIREWORK);
                    FireworkMeta meta = firework.getFireworkMeta();
                    meta.addEffect(FireworkEffect.builder().withColor(Color.BLUE).build());
                    meta.setPower(4);

                    player.sendMessage(ChatColor.DARK_GREEN + ChatColor.BOLD.toString() + "Lucky! " +ChatColor.GREEN + "You've received a nice potion effect!");
                    player.playSound(player.getLocation(), Sound.SUCCESSFUL_HIT, 1f, 1f);
                }

                player.addPotionEffect(new PotionEffect(randomType, 20 * ThreadLocalRandom.current().nextInt(5, 15), ThreadLocalRandom.current().nextInt(2)));

                Timer.addTimer(player.getUniqueId(), "Gambler", TimeUnit.SECONDS.toMillis(10), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Gambler", 10L, TimeUnit.SECONDS, Material.FIREWORK));
                XPBarTimer.runXpBar(player, 10);
            }
        }
    }
}


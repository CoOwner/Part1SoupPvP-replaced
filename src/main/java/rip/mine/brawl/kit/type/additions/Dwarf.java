package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.util.DurationFormatter;
import lombok.Getter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.util.Vector;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class Dwarf extends Kit {

    @Getter
    private final HashMap<UUID, Float> chargeup = new HashMap<>();

    @Override
    public Material getIcon() {
        return Material.GOLD_AXE;
    }

    @Override
    public int getCost() {
        return 700;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1)
        };
    }

    @Override
    public void setup() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for(Player player : Bukkit.getOnlinePlayers()) {

                    boolean inSpawn = RegionUtil.inSpawn(player);
                    if(hasEquipped(player) && !Timer.hasTimer(player, "Charge Up")) {
                        if(!player.isSneaking()) {
                            chargeup.put(player.getUniqueId(), Math.max(0.0F, chargeup.getOrDefault(player.getUniqueId(), 0F) - 0.1F)); // don't go under 0
                        } else {
                            if(chargeup.getOrDefault(player.getUniqueId(), 0F) < 1.0F) {
                                chargeup.put(player.getUniqueId(), chargeup.getOrDefault(player.getUniqueId(), 0F) + 0.1F);

                                if(chargeup.get(player.getUniqueId()) >= 1.0F) {
                                    player.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "Charger is ready!");
                                }

                                player.playSound(player.getLocation(), Sound.NOTE_PIANO, 1f, 1f);
                            }
                        }

                        player.setExp(chargeup.getOrDefault(player.getUniqueId(), 0F));
                    }
                }
            }
        }.runTaskTimerAsynchronously(Brawl.getInstance(), 5L, 5L);
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Crouch to charge",
                "up a blast that",
                "knocks players away!");
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.GOLD_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 10).build(),
                ItemBuilder.of(Material.GOLD_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 10).build(),
                ItemBuilder.of(Material.GOLD_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 10).build(),
                ItemBuilder.of(Material.GOLD_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 10).build());
    }

    /*
    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (this.hasEquipped(player)) {
            boolean inSpawn = RegionUtil.inSpawn(player);
            if (inSpawn) {
                player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                return;
            }

            if(player.hasMetadata("requireLand")) {
                player.sendMessage(ChatColor.RED + "You must land on the ground once you leave Spawn to use this!");
                return;
            }

            if (Timer.hasTimer(player, "Charge Up")) {
                player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Charge Up"), true) + ChatColor.RED + " before using this again!");
                return;
            }
            if (event.isSneaking()) {
                this.chargeup.put(player.getUniqueId(), System.currentTimeMillis());
            } else if (this.chargeup.containsKey(player.getUniqueId())) {
                long time = System.currentTimeMillis() - this.chargeup.get(player.getUniqueId());
                if (time > 5000L) {
                    time = 5000L;
                }
                double kb = 0.5D * (time / 1000L);
                for (Entity entity : player.getNearbyEntities(kb, kb, kb)) {
                    if ((!(entity instanceof Player)) || (!((Player) entity).isSneaking())) {
                        Vector vector = entity.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
                        entity.setVelocity(vector.multiply(kb).add(new Vector(0, (time / 1000L) / 4, 0)));
                    }
                }
                Timer.addTimer(player.getUniqueId(), "Charge Up", TimeUnit.SECONDS.toMillis(10), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Charge Up", 10L, TimeUnit.SECONDS, Material.GOLD_AXE));
            }
        }
    }*/

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
            Player damager = (Player) event.getDamager();

            boolean inSpawn = RegionUtil.inSpawn(damager);

            if(this.hasEquipped(damager)
                    && damager.getItemInHand() != null
                    && damager.getItemInHand().getType() == Material.GOLD_AXE
                    && this.chargeup.getOrDefault(damager.getUniqueId(), 0F) >= 1.0F) {
                Player player = (Player) event.getEntity();

                if (inSpawn) {
                    damager.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }

//                Vector velocity = player.getLocation().toVector().subtract(damager.getLocation().toVector())
//                        .multiply(2.5)
//                        .setY(2.5);
                Vector velocity = player.getLocation().toVector().subtract(damager.getLocation().toVector())
                        .multiply(0.8)
                        .setY(1.9);

                Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
                    damager.setExp(0);
                    damager.setLevel(0);
                    player.setVelocity(velocity);
                    player.getWorld().playEffect(event.getEntity().getLocation(), Effect.EXPLOSION_HUGE, 1, 10);
                    player.playSound(event.getEntity().getLocation(), Sound.ZOMBIE_DEATH, 1f, 1f);

                    Timer.addTimer(damager.getUniqueId(), "Charge Up", TimeUnit.SECONDS.toMillis(10), true);
                    LunarClientAPI.getInstance().sendCooldown(damager, new LCCooldown("Charge Up", 10L, TimeUnit.SECONDS, Material.GOLD_AXE));
                    XPBarTimer.runXpBar(damager, 10);

                    chargeup.put(damager.getUniqueId(), 0F); // reset
                }, 3L);
            }
        }
    }

    @Override
    public Items getItems() {
        return new Items(ItemBuilder.of(Material.GOLD_AXE).name(ChatColor.GOLD + "Dwarf's Axe").enchant(Enchantment.DAMAGE_ALL, 3).enchant(Enchantment.DURABILITY, 10).addToLore(ChatColor.YELLOW + "Launch players").build());
    }

    @Override
    public int getId() {
        return 7;
    }

    @Override
    public boolean isFree() {
        return false;
    }


}

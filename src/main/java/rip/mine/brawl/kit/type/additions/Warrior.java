package rip.mine.brawl.kit.type.additions;


import com.google.common.collect.Maps;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;

import java.util.*;
import java.util.concurrent.TimeUnit;

//WIP
public class Warrior extends Kit {

    private final Map<UUID, UUID> lastHit = Maps.newHashMap();

    @Override
    public Material getIcon () {
        return Material.BLAZE_ROD;
    }

    @Override
    public List<String> getDescription () {
        return Arrays.asList(
                "Fast and stealthy with a lightning strike ability,",
                "sends player flying.");
    }

    @Override
    public Armor getArmor () {
        return Armor.of(ItemBuilder.of(Material.IRON_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 3).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.LEATHER_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 3).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.LEATHER_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 3).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.LEATHER_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 3).enchant(Enchantment.DURABILITY, 3).build());
    }

    @Override
    public PotionEffect[] getPotionEffects () {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1),
                new PotionEffect(PotionEffectType.FAST_DIGGING, Integer.MAX_VALUE, 1),
                new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0)
        };
    }

    @Override
    public int getCost () {
        return 1500;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public Items getItems () {
        return new Items(
                ItemBuilder.of(Material.WOOD_SWORD).enchant(Enchantment.DAMAGE_ALL, 2).enchant(Enchantment.DURABILITY, 10).build(),
                ItemBuilder.of(Material.GLOWSTONE_DUST).name(ChatColor.GOLD + "Warrior Ability" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.YELLOW + "The lord of the skies smites down to send").addToLore(ChatColor.GRAY + "last attacked player flying").build()
        );
    }

    @Override
    public int getId () {
        return 5;
    }

    @Override
    public boolean isFree () {
        return false;
    }


    @EventHandler
    public void onPlayerInteract (PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if((event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) && item != null && item.getType() == Material.GLOWSTONE_DUST && this.hasEquipped(player)) {
            if(RegionUtil.inSpawn(player)) {
                player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                return;
            }

            if(Timer.hasTimer(player, "Warrior")) {
                player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Warrior"), true) + ChatColor.RED + " before using this again!");
                return;
            }

            UUID lastHit = this.lastHit.get(player.getUniqueId());
            if(lastHit == null) {
                player.sendMessage(ChatColor.RED + "You haven't attacked anyone yet.");
                return;
            }

            Player target = Bukkit.getPlayer(lastHit);
            if(target == null) {
                player.sendMessage(ChatColor.RED + "The player you lastly hit is no longer online.");
                return;
            }

            if(player.getLocation().distance(target.getLocation()) > 3) {
                player.sendMessage(ChatColor.RED + "The player you lastly hit is far away from you.");

                this.lastHit.remove(player.getUniqueId());
                return;
            }

            //start

            LightningStrike lightning = target.getWorld().strikeLightning(target.getLocation());


            target.getWorld().strikeLightning(target.getLocation());


            lightning.setFireTicks(0);

            //end
            target.damage(3, player);
            target.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 20 * 2, 3));

            Location loc = player.getLocation().clone();
            loc.setPitch(0);

            Vector vector = loc.getDirection();

            Vector velocity = vector/*.subtract(target.getLocation().toVector())*/
                    .multiply(0.8)
                    .setY(1.7);

            Bukkit.getScheduler().runTask(Brawl.getInstance(), () -> target.setVelocity(velocity));

            Timer.addTimer(player.getUniqueId(), "Warrior", TimeUnit.SECONDS.toMillis(35), true);
            LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Warrior", 35L, TimeUnit.SECONDS, Material.GLOWSTONE_DUST));
            XPBarTimer.runXpBar(player, 35);

        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if(this.hasEquipped(event.getEntity())) {
            this.lastHit.remove(event.getEntity().getUniqueId());
        }

        Player killer = event.getEntity().getKiller();

        if(killer != null && this.hasEquipped(killer)) {
            for(ItemStack item : killer.getInventory().getArmorContents()) {
                if(item != null) {
                    item.setDurability((short) (Math.min(item.getType().getMaxDurability(), item.getDurability() - 30)));
                }
            }

            killer.updateInventory();
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
            Player damager = (Player) event.getDamager();

            if(this.hasEquipped(damager)) {
                this.lastHit.put(damager.getUniqueId(), event.getEntity().getUniqueId());
            }
        }
    }
}


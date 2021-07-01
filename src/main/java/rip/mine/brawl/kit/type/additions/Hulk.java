package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.map.MapView;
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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Hulk extends Kit {

    @Override
    public Material getIcon() {
        return Material.SKULL_ITEM;
    }

    public byte getIconData() {
        return (byte) 2;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Grab a player and",
                "throw it into mist by shifting!"
        );
    }

    @Override
    public Armor getArmor() {
        return Armor.of(
                ItemBuilder.of(Material.IRON_HELMET).build(),
                ItemBuilder.of(Material.LEATHER_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).color(Color.GREEN).build(),
                ItemBuilder.of(Material.LEATHER_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).color(Color.GREEN).build(),
                ItemBuilder.of(Material.LEATHER_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).enchant(Enchantment.DURABILITY, 3).color(Color.GREEN).build());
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
                ItemBuilder.of(Material.STICK).name(ChatColor.GREEN + "Superhuman Strength" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.GREEN + "Place a player in your head").build()
        );
    }

    @Override
    public int getCost() {
        return 3000;
    }

    @Override
    public void onSelect(Player player) {
    }

    @Override
    public int getId() {
        return 17;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        if(event.getRightClicked() instanceof Player) {
            Player player = event.getPlayer();

            if(player.getItemInHand() != null && player.getItemInHand().getType() == Material.STICK && this.hasEquipped(player)) {
                if (RegionUtil.inSpawn(player)) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }

                if(Timer.hasTimer(player, "Hulk")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Hulk"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                Player rightClicked = (Player) event.getRightClicked();

                player.setPassenger(rightClicked);
                player.sendMessage(ChatColor.YELLOW + "You've grabbed " + rightClicked.getDisplayName() + ChatColor.YELLOW + "! Shift to knock him far away.");
                player.playSound(player.getLocation(), Sound.NOTE_PLING, 1f, 1f);

                rightClicked.sendMessage(ChatColor.RED + "You've been grabbed by " + player.getDisplayName() + ChatColor.RED + "!");
                rightClicked.playSound(player.getLocation(), Sound.ANVIL_LAND, 1f, 1f);

                Timer.addTimer(player.getUniqueId(), "Hulk", TimeUnit.SECONDS.toMillis(15), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Hulk", 15L, TimeUnit.SECONDS, Material.FIREWORK));
                XPBarTimer.runXpBar(player, 15);
            }
        }
    }

    @EventHandler
    public void onPlayerSneak(PlayerToggleSneakEvent event) {
        if(event.isSneaking()) {
            Player player = event.getPlayer();

            if(this.hasEquipped(player)) {
                Entity passenger = player.getPassenger();

                if(passenger instanceof Player) {
                    Player passengerPlayer = (Player) passenger;

                    player.sendMessage(ChatColor.GREEN + "You've knocked " + passengerPlayer.getDisplayName() + ChatColor.RED + " far away!");
                    player.playSound(player.getLocation(), Sound.SUCCESSFUL_HIT, 1f, 1f);
                    player.setPassenger(null);
                    player.eject();

                    passengerPlayer.sendMessage(ChatColor.RED + "You've been thrown away by " + player.getDisplayName() + ChatColor.RED + "!");
                    passengerPlayer.playSound(player.getLocation(), Sound.VILLAGER_HIT, 1f, 1f);
                    passengerPlayer.eject();

                    Bukkit.getScheduler().runTask(Brawl.getInstance(), () -> passengerPlayer.setVelocity(player.getEyeLocation().getDirection()
                            .multiply(3.0)
                            .setY(2.5)));
                }
            }
        }
    }
}


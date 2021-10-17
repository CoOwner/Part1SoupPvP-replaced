package rip.mine.brawl.kit.type.additions;

import com.google.common.collect.Lists;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PotionEffectExpireEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class Runner extends Kit {

    @Override
    public Material getIcon() {
        return Material.DIAMOND_BOOTS;
    }

    @Override
    public List<String> getDescription() {
        return Collections.singletonList(
                "Gives you speed V for 3 seconds to dash everywhere"
        ); //todo: change this
    }

    @Override
    public Armor getArmor() {
        return Armor.of(
                ItemBuilder.of(Material.LEATHER_HELMET).color(Color.BLACK).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.LEATHER_CHESTPLATE).color(Color.BLACK).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.LEATHER_LEGGINGS).color(Color.BLACK).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.LEATHER_BOOTS).color(Color.BLACK).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).enchant(Enchantment.DURABILITY, 3).build());
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2)};
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).build(),
                ItemBuilder.of(Material.SULPHUR).name(ChatColor.WHITE + "Dip Ability" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.GREEN + "Ability that lets you dash in any direction").build()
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
        return 11;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler
    public void onPotionEffectExpire(PotionEffectExpireEvent event) {
        if(event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();

            if (this.hasEquipped(player) && event.getEffect().getAmplifier() == 5) {
                Bukkit.getScheduler().runTask(Brawl.getInstance(), () -> player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2)));
            }
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if(event.getTo().getBlockX() != event.getFrom().getBlockX() || event.getTo().getBlockY() != event.getFrom().getBlockY() || event.getTo().getBlockZ() != event.getFrom().getBlockZ()) {
            if(this.hasEquipped(player) && player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                player.getWorld().playEffect(player.getLocation(), Effect.SLIME, 1);
                player.getWorld().playEffect(player.getLocation(), Effect.MAGIC_CRIT, 1);
                player.getWorld().playEffect(player.getLocation(), Effect.CRIT, 1);
                player.getWorld().playEffect(player.getLocation(), Effect.HAPPY_VILLAGER, 1);
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        Player player = event.getPlayer();

        if((action.equals(Action.RIGHT_CLICK_AIR) || action.equals(Action.RIGHT_CLICK_BLOCK)) && this.hasEquipped(player)) {
            ItemStack item = event.getItem();

            if(item != null && item.getType() == Material.SULPHUR) {
                event.setCancelled(true);

                if(Timer.hasTimer(player, "Sprinter")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Sprinter"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 3, 5), true);
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 20 * 3, 1));

                player.sendMessage(ChatColor.BLUE + ChatColor.BOLD.toString() + "DASH!");

                player.playSound(player.getLocation(), Sound.FIREWORK_BLAST, 1F, 1F);
                Timer.addTimer(player.getUniqueId(), "Sprinter", TimeUnit.SECONDS.toMillis(15), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Sprinter", 15L, TimeUnit.SECONDS, Material.FIREWORK));
                XPBarTimer.runXpBar(player, 15);
            }
        }
    }
}


package rip.mine.brawl.kit.type.additions;

import com.google.common.collect.Lists;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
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

public class Kangaroo extends Kit {

    private final List<UUID> jumpingUsers = Lists.newArrayList();

    @Override
    public Material getIcon() {
        return Material.FIREWORK;
    }

    @Override
    public List<String> getDescription() {
        return Collections.singletonList(
                "Jump into the sky like a kangaroo");
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.IRON_HELMET).build(),
                ItemBuilder.of(Material.IRON_CHESTPLATE).build(),
                ItemBuilder.of(Material.GOLD_LEGGINGS).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.IRON_BOOTS).build());
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)};
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.FIREWORK).name(ChatColor.GOLD + "Booster" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.YELLOW + "Powered by stretchy tendons rather than muscles that demand oxygen.").build()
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
        return 3;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if(event.getTo().getBlockX() != event.getFrom().getBlockX() || event.getTo().getBlockY() != event.getFrom().getBlockY() || event.getTo().getBlockZ() != event.getFrom().getBlockZ()) {
            if(this.hasEquipped(player) && player.isOnGround() && this.jumpingUsers.contains(player.getUniqueId())) {
                this.jumpingUsers.remove(player.getUniqueId());
            }
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if(event.getEntity() instanceof Player
                && event.getCause() == EntityDamageEvent.DamageCause.FALL
                && this.jumpingUsers.contains(event.getEntity().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        Player player = event.getPlayer();

        if((action.equals(Action.RIGHT_CLICK_AIR) || action.equals(Action.RIGHT_CLICK_BLOCK)) && this.hasEquipped(player)) {
            ItemStack item = event.getItem();

            if(item != null && item.getType() == Material.FIREWORK) {
                event.setCancelled(true);

                if(Timer.hasTimer(player, "Kangaroo")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Kangaroo"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                player.setVelocity(player.getEyeLocation().getDirection().multiply(1.3).setY(1.3));

                this.jumpingUsers.add(player.getUniqueId());
                player.playSound(player.getLocation(), Sound.BAT_TAKEOFF, 1F, 1F);
                Timer.addTimer(player.getUniqueId(), "Kangaroo", TimeUnit.SECONDS.toMillis(10), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Kangaroo", 10L, TimeUnit.SECONDS, Material.FIREWORK));
                XPBarTimer.runXpBar(player, 10);
            }
        }
    }
}


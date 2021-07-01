package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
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

public class Switcher extends Kit {

    @Getter
    private final Map<UUID, Integer> snowballUses = new HashMap<>();

    @Override
    public Material getIcon() {
        return Material.SNOW_BALL;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Shoot a player, teleporting each",
                "other to opposite locations.");
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)};
    }

    @Override
    public int getCost() {
        return 6000;
    }

    @Override
    public void onSelect(Player player) {
        player.setMetadata("requireLand", new FixedMetadataValue(Brawl.getInstance(), true));
        snowballUses.put(player.getUniqueId(), 3);
    }

    @Override
    public Armor getArmor() {
        return Armor.of(
                ItemBuilder.of(Material.LEATHER_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.IRON_CHESTPLATE).build(),
                ItemBuilder.of(Material.IRON_LEGGINGS).build(),
                ItemBuilder.of(Material.LEATHER_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).build());
    }

    @Override
    public Items getItems() {
        return new Items(ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).build(),
                ItemBuilder.of(Material.SNOW_BALL).name(ChatColor.GOLD + "Snowball" + ChatColor.GRAY + " (Right Click)").amount(3).enchant(Enchantment.DURABILITY, 0).build());
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (item != null && item.getType() == Material.SNOW_BALL && this.hasEquipped(player)) {
                event.setCancelled(true);
                player.updateInventory();

                if (RegionUtil.inSpawn(player)) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }

                // We have this check in order to prevent people glitching back into Spawn in mid air - C0an.
                if(player.hasMetadata("requireLand")) {
                    player.sendMessage(ChatColor.RED + "You must land on the ground once you leave Spawn to use this!");
                    return;
                }

                if (snowballUses.get(player.getUniqueId()) < 1) {
                    player.sendMessage(ChatColor.RED + "You have ran out of snowballs!");
                    return;
                }

                if (Timer.hasTimer(player, "Switcher")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Switcher"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                int remainingUses = snowballUses.get(player.getUniqueId()) - 1;

                player.sendMessage(ChatColor.WHITE.toString() + ChatColor.BOLD + "POOF! " + ChatColor.YELLOW + "You have shot your snowball, you have " + remainingUses + " use" + (remainingUses == 1 ? "" : "s") + " left.");
                snowballUses.replace(player.getUniqueId(), remainingUses);

                item.setAmount(Math.max(1, remainingUses));

                Bukkit.getScheduler().runTask(Brawl.getInstance(), player::updateInventory);

                Snowball snowball = player.launchProjectile(Snowball.class);

                // This allows the player to get marked as the killer if a player dies from a fireball
                snowball.setShooter(player);

                Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
                    if(hasEquipped(player)) {
                        int uses = Math.min(3, snowballUses.get(player.getUniqueId()) + 1);
                        snowballUses.replace(player.getUniqueId(), uses);

                        for (ItemStack itemStack : player.getInventory()) {
                            if (itemStack != null && itemStack.getType() == Material.FIREBALL) {
                                itemStack.setAmount(uses);
                                break;
                            }
                        }

                        Bukkit.getScheduler().runTask(Brawl.getInstance(), player::updateInventory);
                    }
                }, 20L * 10);

                Timer.addTimer(player.getUniqueId(), "Switcher", TimeUnit.SECONDS.toMillis(5), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Switcher", 5L, TimeUnit.SECONDS, Material.SNOW_BALL));
                XPBarTimer.runXpBar(player, 5);
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof Player && event.getDamager() instanceof Snowball) {
            Snowball snowball = (Snowball) event.getDamager();

            if(snowball.getShooter() instanceof Player) {
                Player shooter = (Player) snowball.getShooter();

                if(this.hasEquipped(shooter)) {
                    Location shooterLoc = shooter.getLocation();
                    shooter.teleport(event.getEntity());
                    event.getEntity().teleport(shooterLoc);

                    shooter.sendMessage(ChatColor.YELLOW + "You've switched " + ChatColor.GOLD + ((Player) event.getEntity()).getName() + ChatColor.YELLOW + '!');
                    ((Player) event.getEntity()).sendMessage(ChatColor.YELLOW + "You were switched by " + ChatColor.GOLD + shooter.getName() + ChatColor.YELLOW + "!");
                }
            }
        }
    }

    @Override
    public int getId() {
        return 9;
    }

    @Override
    public boolean isFree() {
        return false;
    }

}
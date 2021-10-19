package rip.mine.brawl.kit.type.defaults;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.List;

public class Archer extends Kit {

    @Override
    public Material getIcon() {
        return Material.BOW;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Special bow that",
                "deals scaling damage",
                "based on distance!",
                "",
                "Gain +10 armor durability per kill!"
        );
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.LEATHER_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.LEATHER_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.LEATHER_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.LEATHER_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).build());
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.WOOD_SWORD).enchant(Enchantment.DAMAGE_ALL, 2).enchant(Enchantment.DURABILITY, 10).build(),
                ItemBuilder.of(Material.BOW).enchant(Enchantment.ARROW_INFINITE, 1).enchant(Enchantment.ARROW_DAMAGE, 1).build(),
                new ItemStack(Material.ENDER_PEARL, 1),
                new ItemStack(Material.ARROW)
        );
    }

    @Override
    public int getId() {
        return 2;
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1),
                new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 0)};
    }

    @Override
    public int getCost() {
        return 0;
    }

    @Override
    public void onSelect(Player player) {
        player.setMetadata("requireLand", new FixedMetadataValue(Brawl.getInstance(), true));
    }

    @Override
    public boolean isFree() {
        return true;
    }

    @EventHandler
    public void onArrowLaunched(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof Arrow && event.getEntity().getShooter() instanceof Player) {
            Arrow arrow = (Arrow) event.getEntity();
            Player shooter = (Player) event.getEntity().getShooter();
            boolean inSpawn = RegionUtil.inSpawn(shooter);

            if(inSpawn) {
                shooter.sendMessage(ChatColor.RED + "You need to leave Spawn to do this!");
                event.setCancelled(true);
                return;
            }

            if (shooter.hasMetadata("requireLand")) {
                shooter.sendMessage(ChatColor.RED + "You must land on the ground once you leave Spawn to use this!");
                event.setCancelled(true);
                return;
            }

            arrow.setMetadata("launcher_location", new FixedMetadataValue(Brawl.getInstance(), shooter.getLocation()));

        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onArrowHit(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player && event.getDamager() instanceof Arrow) {
            Player target = (Player) event.getEntity();
            Arrow arrow = (Arrow) event.getDamager();

            if (arrow.getShooter() instanceof Player) {
                Player shooter = (Player) arrow.getShooter();
                if (hasEquipped(shooter) && arrow.hasMetadata("launcher_location")) {
                    Location launched = (Location) arrow.getMetadata("launcher_location").get(0).value();
                    Location hit = arrow.getLocation();
                    double distance = Math.sqrt(launched.distanceSquared(hit));

                    event.setDamage(event.getDamage() + (distance / 7));
                    shooter.sendMessage(ChatColor.WHITE + target.getDisplayName() + ChatColor.YELLOW + " was hit from " + ChatColor.GOLD + Math.round(distance) + " blocks" + ChatColor.YELLOW + "." + ChatColor.GRAY + " (" + ChatColor.WHITE + Math.round(event.getDamage() / 2) + ChatColor.RED + "\u2764" + ChatColor.GRAY + ")");
                }
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (player.getKiller() != null) {
            Player killer = player.getKiller();
            if (this.hasEquipped(killer)) {
                killer.getInventory().addItem(new ItemStack(Material.ENDER_PEARL, 1));
                if (killer.getInventory().getHelmet() != null) {
                    killer.getInventory().getHelmet().setDurability((short) (killer.getInventory().getHelmet().getDurability() - 10));
                }
                if (killer.getInventory().getChestplate() != null) {
                    killer.getInventory().getChestplate().setDurability((short) (killer.getInventory().getChestplate().getDurability() - 10));
                }
                if (killer.getInventory().getLeggings() != null) {
                    killer.getInventory().getLeggings().setDurability((short) (killer.getInventory().getLeggings().getDurability() - 10));
                }
                if (killer.getInventory().getBoots() != null) {
                    killer.getInventory().getBoots().setDurability((short) (killer.getInventory().getBoots().getDurability() - 10));
                }
            }
        }

    }
}

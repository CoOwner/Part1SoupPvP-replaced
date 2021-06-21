package rip.mine.brawl.kit.type.additions;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PotionEffectExpireEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.List;


public class Palioxis extends Kit {

    @Override
    public Material getIcon() {
        return Material.ENDER_PEARL;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Master the art of escape",
                "and retreat, gain 10 extra",
                "durability and speed 3",
                "per kill.");
    }

    public byte getIconData() {
        return (byte) 16428;
    }

    @Override
    public int getCost() {
        return 2500;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1)};
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.IRON_HELMET).build(),
                ItemBuilder.of(Material.IRON_CHESTPLATE).build(),
                ItemBuilder.of(Material.IRON_LEGGINGS).build(),
                ItemBuilder.of(Material.IRON_BOOTS).build());
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.ENDER_PEARL).amount(1).build()
        );
    }

    @EventHandler
    public void onPotionEffectExpire(PotionEffectExpireEvent event) {
        if(event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();

            if (this.hasEquipped(player) && event.getEffect().getAmplifier() == 2) {
                Bukkit.getScheduler().runTask(Brawl.getInstance(), () -> player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1)));
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (player.getKiller() != null) {
            if (this.hasEquipped(player.getKiller())) {
                Player killer = player.getKiller();

                if (!killer.getInventory().contains(Material.ENDER_PEARL)) {
                    if (killer.getInventory().firstEmpty() == -1){
                        killer.getInventory().setItem(21, ItemBuilder.of(Material.ENDER_PEARL).build());
                    } else {
                        killer.getInventory().setItem(1, ItemBuilder.of(Material.ENDER_PEARL).build());
                    }
                }

                for(ItemStack item : killer.getInventory().getArmorContents()) {
                    if(item != null) {
                        item.setDurability((short) (Math.min(item.getType().getMaxDurability(), item.getDurability() - 10)));
                    }
                }

                killer.updateInventory();

                int speed = killer.getActivePotionEffects().stream()
                        .filter(pot -> pot.getType() == PotionEffectType.SPEED && pot.getAmplifier() == 2)
                        .mapToInt(PotionEffect::getDuration)
                        .sum() + (20 * 10);

                killer.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, speed, 2), true);

                /*
                if(killer.getActivePotionEffects().stream().anyMatch(pot -> pot.getType() == PotionEffectType.SPEED && pot.getAmplifier() == 2)) {
                    BukkitTask task = this.userTasks.remove(killer.getUniqueId());

                    if(task != null) {
                        task.cancel(); // cancel old task
                    }
                }

                this.userTasks.put(killer.getUniqueId(), new BukkitRunnable() {
                    @Override
                    public void run() {
                        if(hasEquipped(killer)) {
                            killer.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));

                            userTasks.remove(killer.getUniqueId());
                        }
                    }
                }.runTaskLater(Brawl.getInstance(), 20L * 10));*/
            }
        }

    }


    @Override
    public int getId() {
        return 16;
    }

    @Override
    public boolean isFree() {
        return false;
    }

}

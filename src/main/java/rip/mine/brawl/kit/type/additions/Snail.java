package rip.mine.brawl.kit.type.additions;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.spartan.Spartan;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Collections;
import java.util.List;

public class Snail extends Kit {

    @Override
    public Material getIcon() {
        return Material.INK_SACK;
    }

//    public byte getIconData() {
//        return (byte) NUMBER_HERE;
//    }

    @Override
    public List<String> getDescription() {
        return Collections.singletonList("Every hit to a player has a chance to give your enemy slowness for 5 seconds.");
    }


    @Override
    public int getCost() {
        return 4500;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)};
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.IRON_HELMET).build(),
                ItemBuilder.of(Material.IRON_CHESTPLATE).build(),
                ItemBuilder.of(Material.IRON_LEGGINGS).build(),
                ItemBuilder.of(Material.LEATHER_BOOTS).color(Color.GRAY).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 3).build());
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build()
        );
    }

    @EventHandler
    public void onEntityDamageByEntityEvent(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof Player
                && event.getDamager() instanceof Player
                && this.hasEquipped((Player) event.getDamager())
                && Spartan.RANDOM.nextInt(100) > 80) {
            ((Player) event.getEntity()).addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 20 * 5, 0));
        }
    }


    @Override
    public int getId() {
        return 13;
    }

    @Override
    public boolean isFree() {
        return false;
    }


}


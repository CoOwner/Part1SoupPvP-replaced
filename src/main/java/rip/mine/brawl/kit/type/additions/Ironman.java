package rip.mine.brawl.kit.type.additions;

import javafx.scene.SnapshotParameters;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.spartan.Spartan;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/*public class Ironman extends Kit { //maybe removing this dog kit

    @Override
    public Material getIcon() {
        return Material.IRON_BLOCK;
    }

    @Override
    public List<String> getDescription() {
        return Collections.singletonList("Reduce damage by 5-10%");
    }

    public byte getIconData() {
        return (byte) 16428;
    }

    @Override
    public int getCost() {
        return 1500;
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
        return Armor.of(
                ItemBuilder.of(Material.CHAINMAIL_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).build(),
                ItemBuilder.of(Material.IRON_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).build(),
                ItemBuilder.of(Material.CHAINMAIL_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).build(),
                ItemBuilder.of(Material.CHAINMAIL_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).build());
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DURABILITY, 3).build()
        );
    }



    @EventHandler
    public void onEntityDamageByEntityEvent(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
            Player player = (Player) event.getEntity();

            if(this.hasEquipped(player)) {
                event.setDamage((event.getDamage() * (double) ThreadLocalRandom.current().nextInt(5, 10)) / 100.0D); // untested.
            }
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


}*/


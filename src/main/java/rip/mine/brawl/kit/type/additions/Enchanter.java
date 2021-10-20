package rip.mine.brawl.kit.type.additions;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.List;

//public class Enchanter extends Kit {
//
//    @Override
//    public Material getIcon() {
//        return Material.POTION;
//    }
//
//    @Override
//    public List<String> getDescription() {
//        return Arrays.asList("Put some description");
//    }
//
//    public byte getIconData() {
//        return (byte) 16428;
//    }
//
//    @Override
//    public int getCost() {
//        return 2500;
//    }
//
//    @Override
//    public void onSelect(Player player) {
//
//    }
//
//    @Override
//    public PotionEffect[] getPotionEffects() {
//        return new PotionEffect[]{new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 3)};
//    }
//
//    @Override
//    public Armor getArmor() {
//        return Armor.of(ItemBuilder.of(Material.GOLD_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
//                ItemBuilder.of(Material.GOLD_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
//                ItemBuilder.of(Material.GOLD_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
//                ItemBuilder.of(Material.GOLD_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build());
//    }
//
//    @Override
//    public Items getItems() {
//        return new Items(
//                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).build()
//        );
//    }
//
//
//    @Override
//    public int getId() {
//        return 21;
//    }
//
//    @Override
//    public boolean isFree() {
//        return false;
//    }
//}

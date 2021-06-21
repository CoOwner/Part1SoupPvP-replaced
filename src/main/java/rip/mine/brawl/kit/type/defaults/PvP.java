package rip.mine.brawl.kit.type.defaults;

import rip.mine.brawl.kit.Kit;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Collections;
import java.util.List;

public class PvP extends Kit {

    @Override
    public Material getIcon() {
        return Material.DIAMOND_SWORD;
    }

    @Override
    public List<String> getDescription() {
        return Collections.singletonList("Basic PvP class.");
    }

    @Override
    public Armor getArmor() {
        return Armor.of(Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS);
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)};
    }

    @Override
    public Items getItems() {
        return new Items(ItemBuilder.of(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build());
    }

    @Override
    public int getCost() {
        return 0;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public int getId() {
        return 1;
    }

    @Override
    public boolean isFree() {
        return true;
    }
}

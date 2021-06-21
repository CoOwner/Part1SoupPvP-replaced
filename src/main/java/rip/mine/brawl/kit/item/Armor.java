package rip.mine.brawl.kit.item;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

@AllArgsConstructor
@Data
public class Armor {
    private ItemStack helmet;
    private ItemStack chestplate;
    private ItemStack leggings;
    private ItemStack boots;

    public void apply(Player player) {
        PlayerInventory pi = player.getInventory();

        pi.setHelmet(helmet);
        pi.setChestplate(chestplate);
        pi.setLeggings(leggings);
        pi.setBoots(boots);
    }

    public void mod(int ordinal, ItemStack it) {
        switch (ordinal) {
            case 0:
                setHelmet(it);
                break;
            case 1:
                setChestplate(it);
                break;
            case 2:
                setLeggings(it);
                break;
            case 3:
                setBoots(it);
                break;
            default:
        }

    }

    public static Armor of(Material... materials) {
        Armor ad = new Armor(null, null, null, null);
        for (int i = 0; i < materials.length; i++) {
            ad.mod(i, new ItemStack(materials[i]));
        }

        return ad;
    }

    public static Armor of(ItemStack... items) {
        Armor ad = new Armor(null, null, null, null);
        for (int i = 0; i < items.length; i++) {
            ad.mod(i, items[i]);
        }

        return ad;
    }
}

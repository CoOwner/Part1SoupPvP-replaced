package rip.mine.brawl.kit;

import org.bukkit.metadata.FixedMetadataValue;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.KitStats;
import rip.mine.brawl.util.CC;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public abstract class Kit implements Listener, Comparable {

    private boolean disabled = false;

    public void onDisable() {

    }

    public void setup() {

    }

    public final boolean hasEquipped(Player player) {
        KitPvPProfile pd = KitPvPProfile.getByPlayer(player);

        return pd.getCurrentKit() == this;
    }

    public final void applyKit(Player player) {

        UUID uuid = player.getUniqueId();


        player.getInventory().clear();
        player.getInventory().setArmorContents(null);


        for (PotionEffect potion : player.getActivePotionEffects()) {
            player.removePotionEffect(potion.getType());
        }

        onSelect(player);

        KitPvPProfile pd = KitPvPProfile.getByUuid(uuid);

        if (player.hasMetadata("CopyCat") && !pd.getCurrentKit().getName().equalsIgnoreCase("Copycat")) {
            player.sendMessage("Kit: " + pd.getCurrentKit().getName());
            if (pd.getCurrentKit().getName().equalsIgnoreCase("Copycat")) {
                player.sendMessage("Copycat kit: " + (pd.getCurrentKit().getName().equalsIgnoreCase("Copycat") ? "Yes" : "No"));
            } else if (player.hasMetadata("CopyCat")) {
                player.sendMessage("Copycat metadata: " + (player.hasMetadata("CopyCat") ? "Yes" : "No"));
            }
            player.removeMetadata("CopyCat", Brawl.getInstance());
            player.sendMessage("Copycat metadata removed " + (player.hasMetadata("CopyCat") ? "Yes" : "No"));
        }

        player.sendMessage(CC.getMENU_BAR());
        player.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "Kit Applied");
        player.sendMessage("");
        player.sendMessage(ChatColor.YELLOW + " Kit: " + ChatColor.GRAY + this.getName());
        player.sendMessage("");
        player.sendMessage(ChatColor.YELLOW + " Description: ");
        player.sendMessage(ChatColor.GRAY.toString() + this.getDescription());
        player.sendMessage(CC.getMENU_BAR());

        Armor armor = getArmor();
        Items items = getItems();

        if (armor != null) {
            armor.apply(player);
        }

        if (items != null) {
            player.getInventory().addItem(items.getItems());
        }

        if (getPotionEffects() != null) {
            for (PotionEffect pe : getPotionEffects()) {
                player.addPotionEffect(pe, true);
            }
        }

        while (player.getInventory().firstEmpty() != -1) {
            player.getInventory().addItem(new ItemStack(Material.MUSHROOM_SOUP));
        }

        player.getInventory().setHeldItemSlot(0);

        pd.setCurrentKit(this);
        pd.setPreviousKit(this);
        pd.changeKitStats(KitStats::addUse);
        pd.save();
    }

    @Override
    public final int compareTo(Object kit) {
        if (kit instanceof Kit) {
            return Integer.valueOf(getId()).compareTo(((Kit) kit).getId());
        }
        return -1;
    }

    public boolean isFree() {
        return false;
    }

    public String getName() {
        return getClass().getSimpleName();
    }

    public abstract Material getIcon();

    public abstract List<String> getDescription();

    public abstract int getId();

    public byte getIconData() {
        return (byte) 0;
    }

    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{};
    }

    public abstract Armor getArmor();

    public abstract Items getItems();

    public abstract int getCost();

    public abstract void onSelect(Player player);
}

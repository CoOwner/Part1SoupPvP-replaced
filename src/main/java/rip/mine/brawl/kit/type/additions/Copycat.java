package rip.mine.brawl.kit.type.additions;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.List;

public class Copycat extends Kit {

    @Override
    public Material getIcon() {
        return Material.MONSTER_EGG;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Start with the basic PvP Kit",
                "then after every kill you will",
                "receive your victim’s kit");
    }

    public byte getIconData() {
        return (byte) 98;
    }

    @Override
    public int getCost() {
        return 2500;
    }

    @Override
    public void onSelect(Player player) {
        player.setMetadata("CopyCat", new FixedMetadataValue(Brawl.getInstance(), null));
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)};
    }

    @Override
    public Armor getArmor() {
        return Armor.of(Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS);
    }

    @Override
    public Items getItems() {
        return new Items(ItemBuilder.of(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build());
    }

    @Override
    public int getId() {
        return 22;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        if(player.hasMetadata("CopyCat")) {
            player.removeMetadata("CopyCat", Brawl.getInstance());
        }

        Player killer = player.getKiller();

        if(killer != null && killer.hasMetadata("CopyCat")) {
            KitPvPProfile profile = KitPvPProfile.getByUuid(player.getUniqueId());
            player.playSound(player.getLocation(), Sound.CAT_MEOW, 1F, 1F);

            if(profile.getCurrentKit() != null) {
                profile.getCurrentKit().applyKit(killer);
            }

            Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
                KitPvPProfile killerProfile = KitPvPProfile.getByUuid(killer.getUniqueId());
                killerProfile.setPreviousKit(this);
                killerProfile.save();
            }, 10L);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        if(player.hasMetadata("CopyCat")) {
            player.removeMetadata("CopyCat", Brawl.getInstance());
        }
    }
}

package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.util.DurationFormatter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Fisherman extends Kit {

    @Override
    public Material getIcon() {
        return Material.FISHING_ROD;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Special fishing rod",
                "that teleports",
                "players to you!");
    }

    @Override
    public int getCost() {
        return 6000;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1), new PotionEffect(PotionEffectType.WATER_BREATHING, Integer.MAX_VALUE, 2)};
    }

    @Override
    public Armor getArmor() {
        return Armor.of(
                ItemBuilder.of(Material.GOLD_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.IRON_CHESTPLATE).build(),
                ItemBuilder.of(Material.IRON_LEGGINGS).build(),
                ItemBuilder.of(Material.GOLD_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 3).build());
    }


    @EventHandler
    public void onFish(PlayerFishEvent event) {
        Player player = event.getPlayer();
        if (this.hasEquipped(player)) {
            if (event.getCaught() instanceof Player) {

                boolean inSpawn = RegionUtil.inSpawn(player);
                if (inSpawn) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }

                if (Timer.hasTimer(player, "Fisherman")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Fisherman"), true) + ChatColor.RED + " before using this again!");
                    return;
                }
                event.getCaught().teleport(player);
                Timer.addTimer(player.getUniqueId(), "Fisherman", TimeUnit.SECONDS.toMillis(15), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Fisherman", 15L, TimeUnit.SECONDS, Material.FISHING_ROD));
                XPBarTimer.runXpBar(player, 15);
            }
        }
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).build(),
                ItemBuilder.of(Material.FISHING_ROD).enchant(Enchantment.DURABILITY, 5).name(ChatColor.BLUE + "Fishing Rod" + ChatColor.GRAY + " (Right Click)").addToLore("Right Click players to pull them towards you.", ChatColor.GRAY.toString()).build());
    }

    @Override
    public int getId() {
        return 4;
    }

    @Override
    public boolean isFree() {
        return false;
    }
}

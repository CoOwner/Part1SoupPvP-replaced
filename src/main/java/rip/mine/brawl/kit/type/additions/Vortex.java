package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.metadata.FixedMetadataValue;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.objects.VortexObject;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.util.DurationFormatter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 03/10/2020
 * Time: 21:52
 */
public class Vortex extends Kit {

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Create a black hole vacuum, sucking",
                "all nearby players in.");
    }

    @Override
    public int getId() {
        return 10;
    }

    @Override
    public Material getIcon() {
        return Material.OBSIDIAN;
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2), new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 0)
        };
    }

    @Override
    public int getCost() {
        return 5000;
    }

    @Override
    public void onSelect(Player player) {
        player.setMetadata("requireLand", new FixedMetadataValue(Brawl.getInstance(), true));
    }


    @Override
    public Armor getArmor() {

        ItemStack helmet = ItemBuilder.of(Material.LEATHER_HELMET).color(Color.BLACK).build();
        ItemStack chestplate = ItemBuilder.of(Material.LEATHER_CHESTPLATE).color(Color.BLACK).build();
        ItemStack leggings = ItemBuilder.of(Material.LEATHER_LEGGINGS).color(Color.BLACK).build();
        ItemStack boots = ItemBuilder.of(Material.LEATHER_BOOTS).color(Color.BLACK).build();


        return Armor.of(helmet, chestplate, leggings, boots);
    }

    @Override
    public Items getItems() {
        return new Items(ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 2).build(),
                ItemBuilder.of(Material.OBSIDIAN).enchant(Enchantment.DURABILITY, 5).name(ChatColor.GOLD + "Black Hole" + ChatColor.GRAY + " (Right Click)")
                .addToLore(ChatColor.GRAY + "Right Click to create a black hole").build());
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Action action = e.getAction();
        Player player = e.getPlayer();
        if (action.equals(Action.RIGHT_CLICK_AIR) || action.equals(Action.RIGHT_CLICK_BLOCK)) {
            if (this.hasEquipped(player)) {
                ItemStack eItem = e.getItem();
                if (eItem != null && eItem.getType() == Material.OBSIDIAN && eItem.hasItemMeta() && eItem.getItemMeta().hasDisplayName() && eItem.getItemMeta().getDisplayName().contains(ChatColor.GOLD + "Black Hole" + ChatColor.GRAY + " (Right Click)")) {
                    boolean inSpawn = RegionUtil.inSpawn(player);
                    if (inSpawn) {
                        player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                        return;
                    }

                    // We have this check in order to prevent people glitching back into Spawn in mid air - C0an.
                    if (player.hasMetadata("requireLand")) {
                        player.sendMessage(ChatColor.RED + "You must land on the ground once you leave Spawn to use this!");
                        return;
                    }


                    if (Timer.hasTimer(player, "Singularity")) {
                        player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Singularity"), true) + ChatColor.RED + " before using this again!");
                        return;
                    }

                    final Item item = player.getWorld().dropItem(player.getLocation().clone().add(0.0, 1.0, 0.0), new ItemStack(Material.OBSIDIAN));
                    item.setPickupDelay(Integer.MAX_VALUE);
                    item.setVelocity(player.getEyeLocation().getDirection().multiply(1.2));
                    Timer.addTimer(player.getUniqueId(), "Singularity", TimeUnit.SECONDS.toMillis(35), true);
                    LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Singularity", 35L, TimeUnit.SECONDS, Material.OBSIDIAN));
                    XPBarTimer.runXpBar(player, 35);
                    Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(Brawl.getInstance(), () -> {
                        new VortexObject(player, item.getLocation().add(0.0, 2.0, 0.0), item);
                        item.remove();
                    }, 40L);
                }
            }
        }
    }
}

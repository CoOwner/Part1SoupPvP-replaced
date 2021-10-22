package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.particles.AdvancedParticleEffect;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 03/10/2020
 * Time: 21:52
 */
public class Frostbite extends Kit {

    @Override
    public List<String> getDescription() {
        return Collections.singletonList("Freeze your enemies.");
    }

    @Override
    public int getId() {
        return 19;
    }

    @Override
    public int getCost() {
        return 3500;
    }

    @Override
    public void onSelect(Player player) {
        player.setMetadata("requireLand", new FixedMetadataValue(Brawl.getInstance(), true));
    }

    @Override
    public Material getIcon() {
        return Material.PACKED_ICE;
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1), new PotionEffect(PotionEffectType.WATER_BREATHING, Integer.MAX_VALUE, 1)
        };
    }

    @Override
    public Armor getArmor() {

        ItemStack helmet = new ItemStack(Material.LEATHER_HELMET);
        LeatherArmorMeta meta = (LeatherArmorMeta) helmet.getItemMeta();
        meta.setColor(Color.AQUA);
        meta.addEnchant(Enchantment.PROTECTION_PROJECTILE, 30, true);
        helmet.setItemMeta(meta);

        ItemStack chestplate = new ItemStack(Material.DIAMOND_CHESTPLATE);
        ItemStack leggings = new ItemStack(Material.IRON_LEGGINGS);
        ItemStack boots = new ItemStack(Material.IRON_BOOTS);


        return Armor.of(helmet, chestplate, leggings, boots);
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).build(),
                ItemBuilder.of(Material.PACKED_ICE).enchant(Enchantment.DURABILITY, 5).name(ChatColor.AQUA + "Snow Storm" + ChatColor.GRAY + " (Right Click)").addToLore("Right Click to cause a snow storm and cause frostbite to the players around you!", ChatColor.GRAY.toString()).build());
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent e) {
        Action action = e.getAction();
        Player player = e.getPlayer();
        if (action.equals(Action.RIGHT_CLICK_AIR) || action.equals(Action.RIGHT_CLICK_BLOCK)) {
            if (this.hasEquipped(player)) {
                ItemStack eItem = e.getItem();
                if (eItem != null && eItem.getType() == Material.PACKED_ICE && eItem.hasItemMeta() && eItem.getItemMeta().hasDisplayName() && eItem.getItemMeta().getDisplayName().contains(ChatColor.AQUA + "Snow Storm" + ChatColor.GRAY + " (Right Click)")) {
                    boolean inSpawn = RegionUtil.inSpawn(player);
                    if (inSpawn) {
                        player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                        return;
                    }

                    // We have this check in order to prevent people killing people in Spawn, because that for some reason happens. - C0an.
                    if (player.hasMetadata("requireLand")) {
                        player.sendMessage(ChatColor.RED + "You must land on the ground once you leave Spawn to use this!");
                        return;
                    }

                    if (Timer.hasTimer(player, "Frostbite")) {
                        player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Frostbite"), true) + ChatColor.RED + " before using this again!");
                        return;
                    }

                    new BukkitRunnable() {
                        double t = 0.0;
                        final double pi = 3.141592653589793;

                        @Override
                        public void run() {
                            this.t += this.pi / 16.0;
                            Location loc = player.getLocation();

                            for (double phi = 0.0; phi <= 2.0 * this.pi; phi += this.pi / 2.0) {
                                final double x = 0.3 * (4.0 * this.pi - this.t) * Math.cos(this.t + phi);
                                final double y = 0.2 * this.t;
                                final double z = 0.3 * (4.0 * this.pi - this.t) * Math.sin(this.t + phi);
                                loc.add(x, y, z);
                                AdvancedParticleEffect.SNOW_SHOVEL.display(0.0f, 0.0f, 0.0f, 0.0f, 5, loc, 1.0);
                                loc.subtract(x, y, z);
                                if (this.t >= 4.0 * this.pi) {
                                    this.cancel();
                                    loc.add(x, y, z);
                                    AdvancedParticleEffect.SNOW_SHOVEL.display(0.0f, 0.0f, 0.0f, 1.0f, 5, loc, 50.0);
                                    loc.subtract(x, y, z);
                                }
                            }
                        }
                    }.runTaskTimer(Brawl.getInstance(), 0L, 5L);

                    // I'd like to say, please next time check your bracket positions, you placed it outside of the item check logic
                    // which caused people to spam right click in the air and kill without a cooldown or using the item. monkaS - C0an

                    Timer.addTimer(player.getUniqueId(), "Frostbite", TimeUnit.SECONDS.toMillis(40), true);
                    LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Frostbite", 40L, TimeUnit.SECONDS, Material.PACKED_ICE));
                    XPBarTimer.runXpBar(player, 40);
                    for (final Entity nearby : player.getNearbyEntities(3.0, 3.0, 3.0)) {
                        if (nearby instanceof Player) {
                            final Player near = (Player) nearby;
                            near.damage(7.0);
                            near.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 3, 3));
                        }
                    }
                }
            }
        }
    }
}

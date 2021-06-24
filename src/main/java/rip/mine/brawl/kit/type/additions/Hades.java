package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.util.DurationFormatter;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 03/10/2020
 * Time: 21:52
 */
public class Hades extends Kit {

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Flame your enemies",
                "to their death");
    }

    @Override
    public int getId() {
        return 18;
    }

    @Override
    public int getCost() {
        return 3500;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)
        };
    }

    @Override
    public Material getIcon() {
        return Material.BLAZE_POWDER;
    }

    @Override
    public Armor getArmor() {

        ItemStack helmet = new ItemStack(Material.LEATHER_HELMET);
        LeatherArmorMeta meta = (LeatherArmorMeta) helmet.getItemMeta();
        meta.setColor(Color.ORANGE);
        meta.addEnchant(Enchantment.PROTECTION_PROJECTILE, 30, true);
        meta.addEnchant(Enchantment.PROTECTION_FIRE, 30, true);
        helmet.setItemMeta(meta);

        ItemStack chestplate = new ItemStack(Material.DIAMOND_CHESTPLATE);
        ItemStack leggings = new ItemStack(Material.IRON_LEGGINGS);
        ItemStack boots = new ItemStack(Material.IRON_BOOTS);


        return Armor.of(helmet, chestplate, leggings, boots);
    }

    @Override
    public Items getItems() {
        return new Items(ItemBuilder.of(Material.DIAMOND_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).build(),
                ItemBuilder.of(Material.BLAZE_ROD).enchant(Enchantment.DURABILITY, 5).name(ChatColor.RED + "Flame Rod" + ChatColor.GRAY + " (Right Click)").addToLore("Right click to shoot a fire-type laser in the direction you're facing.", ChatColor.GRAY.toString()).build());
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Action action = e.getAction();
        Player player = e.getPlayer();
        if (action.equals(Action.RIGHT_CLICK_AIR) || action.equals(Action.RIGHT_CLICK_BLOCK)) {
            if (this.hasEquipped(player)) {
                ItemStack eItem = e.getItem();
                if (eItem != null && eItem.getType() == Material.BLAZE_ROD && eItem.hasItemMeta() && eItem.getItemMeta().hasDisplayName() && eItem.getItemMeta().getDisplayName().contains(ChatColor.RED + "Flame Rod" + ChatColor.GRAY + " (Right Click)")) {
                    boolean inSpawn = RegionUtil.inSpawn(player);
                    if (inSpawn) {
                        player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                        return;
                    }

                    if (Timer.hasTimer(player, "Hades")) {
                        player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Hades"), true) + ChatColor.RED + " before using this again!");
                        return;
                    }

                    if (!this.isAboveVoid(player.getLocation())) {
                        player.getWorld().playSound(player.getLocation(), Sound.BLAZE_HIT, 1.0f, 1.0f);
                        this.playHadesEffect(player);
                        Timer.addTimer(player.getUniqueId(), "Hades", TimeUnit.SECONDS.toMillis(40), true);
                        LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Hades", 40L, TimeUnit.SECONDS, Material.BLAZE_POWDER));
                        XPBarTimer.runXpBar(player, 40);
                    } else {
                        player.sendMessage(ChatColor.RED + "You cannot use hades here!");
                    }
                }
            }
        }
    }

    private void playHadesEffect(final Player player) {
        final Location startLoc = this.getLocationBelow(player.getLocation()).add(0.0, 1.0, 0.0);
        final ArrayList<Location> hitLocations = new ArrayList<>();
        final ArrayList<String> hitPlayers = new ArrayList<>();
        final Location faked = startLoc;
        faked.setPitch(0.0f);
        for (int i = 0; i < 8; ++i) {
            final Location l = faked.getDirection().normalize().multiply(i).toLocation(player.getWorld());
            final Location loc = startLoc.clone().add(l);
            Bukkit.getServer().getScheduler().scheduleSyncDelayedTask(Brawl.getInstance(), () -> {
                if (!hitLocations.contains(loc.getBlock().getLocation())) {
                    for (final Player p : Bukkit.getServer().getOnlinePlayers()) {
                        if (p != player && !hitPlayers.contains(p.getName()) && p.getLocation().distance(loc) < 1.5) {
                            hitPlayers.add(p.getName());
                            p.damage(10.0);
                            p.setFireTicks(200);
                            p.getWorld().playSound(p.getLocation(), Sound.ZOMBIE_METAL, 1.0f, 1.0f);
                            p.setVelocity(faked.getDirection().multiply(1.2).setY(0.4));
                        }
                    }
                }
            }, i);
        }
    }

    private boolean isAboveVoid(final Location location) {
        return this.getLocationBelow(location) == null;
    }

    private Location getLocationBelow(final Location location) {
        for (int i = location.getBlockY(); i > location.getBlockY() - 10; --i) {
            if (!location.getWorld().getBlockAt(location.getBlockX(), i, location.getBlockZ()).getType().equals(Material.AIR)) {
                final Location loc = location.getWorld().getBlockAt(location.getBlockX(), i, location.getBlockZ()).getLocation();
                loc.setPitch(location.getPitch());
                loc.setYaw(location.getYaw());
                return loc;
            }
        }
        return null;
    }
}

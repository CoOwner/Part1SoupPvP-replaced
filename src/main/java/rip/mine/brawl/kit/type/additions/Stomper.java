package rip.mine.brawl.kit.type.additions;

import com.google.common.collect.Lists;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

//disabled cause of double stomp
public class Stomper extends Kit {

    private final List<UUID> usedStomper = Lists.newArrayList();
    private final List<UUID> usedShift = Lists.newArrayList();

    @Override
    public Material getIcon() {
        return Material.ANVIL;
    }

    @Override
    public int getCost() {
        return 3500;
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[] {
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1)
        };
    }

    @Override
    public void onSelect(Player player) {
        player.setMetadata("requireLand", new FixedMetadataValue(Brawl.getInstance(), true));
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Right-click an anvil to launch yourself",
                "into the air and then sneak to thrust",
                "yourself down, dealing massive damage",
                "to whoever is on the ground below",
                "you.");
    }

    @EventHandler
    public void onWater(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (event.getTo().getBlock().isLiquid() && this.hasEquipped(player)) {
            this.usedStomper.remove(player.getUniqueId());
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (item != null && item.getType() == Material.ANVIL && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().contains(ChatColor.GOLD + "Stomper Charge" + ChatColor.GRAY + " (Right Click)") && this.hasEquipped(player)) {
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

                if (Timer.hasTimer(player, "Stomper Charge")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Stomper Charge"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                this.usedStomper.add(player.getUniqueId());
                this.usedShift.remove(player.getUniqueId());

                //event.getPlayer().setVelocity(event.getPlayer().getLocation().getDirection().multiply(1.7));
                event.getPlayer().setVelocity(new Vector(0, 3.0, 0));

                Timer.addTimer(player.getUniqueId(), "Stomper Charge", TimeUnit.SECONDS.toMillis(25), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Stomper Charge", 25L, TimeUnit.SECONDS, Material.ANVIL));
                XPBarTimer.runXpBar(player, 25);
                player.getLocation().getWorld().playSound(player.getLocation(), Sound.WITHER_SHOOT, 1F, 1F);
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();

            if (event.getCause() == EntityDamageEvent.DamageCause.FALL && this.hasEquipped(player)) {
                this.usedStomper.remove(player.getUniqueId());

                if (this.usedShift.contains(player.getUniqueId())) {
                    for (Entity entity : player.getNearbyEntities(3, 3, 3)) {
                        if (entity instanceof LivingEntity) {
                            boolean inSpawn = RegionUtil.inSpawn((Player) entity);

                            if (inSpawn) {
                                continue;
                            }

                            ((LivingEntity) entity).damage(((Player) entity).isSneaking() ? ((Player) entity).isBlocking() ? 6 : 12 : event.getDamage(), player);
                        }
                    }

                    event.setCancelled(true);

                    this.usedShift.remove(player.getUniqueId());

                    player.getWorld().playSound(player.getLocation(), Sound.EXPLODE, 1, 1);
                    player.getWorld().playEffect(player.getLocation(), Effect.EXPLOSION_HUGE, 2);
                } else {
                    event.setDamage(event.getDamage() / 2.0);
                }
            }
        }
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.CHAINMAIL_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.CHAINMAIL_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.CHAINMAIL_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.IRON_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build());
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();

        if (event.isSneaking() && this.hasEquipped(player)) {
            if (RegionUtil.inSpawn(player))
                return; // Prevents players getting a cooldown in Spawn monkaS

            if (player.getLocation().getBlockY() >= 169) {
                player.sendMessage(ChatColor.RED + "Stomper is blocked at this y level.");
                return;
            }

            if (!this.usedStomper.contains(player.getUniqueId())) {
                return;
            }

            player.setVelocity(new Vector(0, -6, 0));

            this.usedStomper.remove(player.getUniqueId());
            this.usedShift.add(player.getUniqueId());
        }
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).build(),
                ItemBuilder.of(Material.ANVIL).name(ChatColor.GOLD + "Stomper Charge" + ChatColor.GRAY + " (Right Click)").build());
    }

    @Override
    public int getId() {
        return 14;
    }

    @Override
    public boolean isFree() {
        return false;
    }


}

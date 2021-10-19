package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.commands.KitCommand;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import lombok.Getter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class Mario extends Kit {

    @Getter
    private final HashMap<UUID, Integer> fireballUses = new HashMap<>();


    @Override
    public Material getIcon() {
        return Material.FIREBALL;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Shoot your enemies",
                "with fireballs that",
                "refill with every",
                "kill you get.");
    }

    @Override
    public int getCost() {
        return 3000;
    }

    @Override
    public void onSelect(Player player) {
        fireballUses.remove(player.getUniqueId());
        fireballUses.put(player.getUniqueId(), 3);
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1), new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0)};
    }

    @Override
    public Armor getArmor() {

        ItemStack helmet = new ItemStack(Material.LEATHER_HELMET);
        LeatherArmorMeta meta = (LeatherArmorMeta) helmet.getItemMeta();
        meta.setColor(Color.RED);
        meta.addEnchant(Enchantment.DURABILITY, 30, true);
        meta.addEnchant(Enchantment.PROTECTION_FIRE, 30, true);
        helmet.setItemMeta(meta);

        ItemStack chestplate = new ItemStack(Material.DIAMOND_CHESTPLATE);
        ItemStack leggings = new ItemStack(Material.IRON_LEGGINGS);
        ItemStack boots = new ItemStack(Material.IRON_BOOTS);


        return Armor.of(helmet, chestplate, leggings, boots);
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.DIAMOND_SWORD).build(),
                ItemBuilder.of(Material.FIREBALL).name(ChatColor.RED + "Fireball" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.RED + "Shoot fireballs to cause damage to enemy players").addToLore(ChatColor.GRAY + "or boost yourself.").amount(3).build());
    }

    @Override
    public int getId() {
        return 5;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (item != null && item.getType() == Material.FIREBALL && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().contains(ChatColor.RED + "Fireball" + ChatColor.GRAY + " (Right Click)") && this.hasEquipped(player)) {
                boolean inSpawn = RegionUtil.inSpawn(player);
                if (inSpawn) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }

                // We have this check in order to prevent people glitching back into Spawn in mid air - C0an.
                if(player.hasMetadata("requireLand")) {
                    player.sendMessage(ChatColor.RED + "You must land on the ground once you leave Spawn to use this!");
                    return;
                }

                if (fireballUses.get(player.getUniqueId()) < 1) {
                    player.sendMessage(ChatColor.RED + "You have ran out of fireballs, get a kill to recharge!");
                    return;
                }

                Fireball fireball = player.launchProjectile(Fireball.class);
                
                // This allows the player to get marked as the killer if a player dies from a fireball
                fireball.setShooter(player);

                // Prevents fireball causing fire.
                fireball.setIsIncendiary(false);
                
                // We assign this to prevent explosion damage in the listener below.
                fireball.setMetadata("MamaMiaSpicyMeatball", new FixedMetadataValue(Brawl.getInstance(), true));

                int remainingUses = fireballUses.get(player.getUniqueId()) - 1;

                player.getLocation().getWorld().playSound(player.getLocation(), Sound.GHAST_FIREBALL, 1F, 1F);

                player.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "YAHOOO! " + ChatColor.YELLOW + "You have shot your fireball, you have " + remainingUses + " use" + (remainingUses == 1 ? "" : "s") + " left.");
                fireballUses.replace(player.getUniqueId(), remainingUses);

                item.setAmount(Math.max(1, remainingUses));

                Bukkit.getScheduler().runTask(Brawl.getInstance(), player::updateInventory);

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if(fireball.isDead() || !fireball.isValid()) {
                            if(fireball.getLocation().distance(player.getLocation()) <= 1.0) {
                                Location loc = player.getLocation().clone();
                                loc.setPitch(0);

                                Vector vector = loc.getDirection();

                                vector.multiply(KitCommand.A);
                                vector.setY(KitCommand.B);

                                player.setVelocity(vector);
                                player.playSound(player.getLocation(), Sound.FIREWORK_LARGE_BLAST2, 5F, 1F);
                            }

                            cancel();
                            return;
                        }

                        List<Player> nearbyEntities = fireball.getNearbyEntities(3, 3, 3).stream()
                                .filter(entity -> entity.getType() == EntityType.PLAYER)
                                .map(Player.class::cast)
                                .filter(p -> !p.getUniqueId().equals(player.getUniqueId()))
                                .collect(Collectors.toList());

                        if(nearbyEntities.isEmpty()) return;

                        for(Player nearbyPlayer : nearbyEntities) {
                            nearbyPlayer.damage(8);
                            nearbyPlayer.setFireTicks(20 * 7);
                            nearbyPlayer.playSound(nearbyPlayer.getLocation(), Sound.ANVIL_LAND, 1f, 1f);
                        }

                        fireball.getLocation().getWorld().playEffect(fireball.getLocation(), Effect.LARGE_SMOKE, 5, 10);
                        cancel();
                    }
                }.runTaskTimer(Brawl.getInstance(), 2L, 2L);

                Timer.addTimer(player.getUniqueId(), "Charge Up", TimeUnit.SECONDS.toMillis(2), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Charge Up", 2L, TimeUnit.SECONDS, Material.FIREBALL));
                XPBarTimer.runXpBar(player, 2);
            }
        }
    }

    @EventHandler
    public void onEntityExplodeEvent(EntityExplodeEvent event) {
        Entity entity = event.getEntity();
        if(entity instanceof Fireball && event.getEntity().hasMetadata("MamaMiaSpicyMeatball")) {
            event.setCancelled(true);
            // We prevent the fireball forcing damage into Spawn.
            if(RegionUtil.inSpawn(entity.getLocation())) return;

            // Since for whatever reason Fireball's refuse to do damage to a player, so we do a ghetto way of doing damage w/ a fireball - C0an.
            List<Player> nearbyEntities = entity.getNearbyEntities(3, 3, 3).stream().filter(anEntity -> anEntity.getType() == EntityType.PLAYER).map(anEntity -> (Player)anEntity).collect(Collectors.toList());
            // No point completing the logic if the entities are empty.
            if(nearbyEntities.isEmpty()) return;

            for (Player nearbyPlayer : nearbyEntities) {
                // We give the nearby players 2 hearts of damage and set them on fire for 1 second.
                nearbyPlayer.damage(4);
                nearbyPlayer.setFireTicks(20);
            }

            entity.getLocation().getWorld().playEffect(entity.getLocation(), Effect.LARGE_SMOKE, 5, 10);

        }
    }
    
    @EventHandler
    public void onPlayerDeathEvent(PlayerDeathEvent event) {
        if(event.getEntity().getKiller() == null) return;
        Player player = event.getEntity(), killer = player.getKiller();
        if(!this.hasEquipped(killer)) return;

        int remainingUses = fireballUses.get(killer.getUniqueId()) + 1;
        fireballUses.replace(killer.getUniqueId(), remainingUses);

        for (ItemStack itemStack : killer.getInventory()) {
            if(itemStack != null && itemStack.getType() == Material.FIREBALL) {
                itemStack.setAmount(Math.max(1, remainingUses));
                break;
            }
        }

        Bukkit.getScheduler().runTask(Brawl.getInstance(), killer::updateInventory);
        killer.sendMessage(ChatColor.RED.toString() + ChatColor.BOLD + "LESS-A-GO! " + ChatColor.YELLOW + "You earned an extra fireball, you now have " + remainingUses + " fireball" + (remainingUses == 1 ? "" : "s") + " left.");
    }

}

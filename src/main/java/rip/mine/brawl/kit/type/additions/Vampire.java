package rip.mine.brawl.kit.type.additions;


import com.google.common.collect.Lists;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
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
import java.util.concurrent.TimeUnit;

public class Vampire extends Kit {

    @Override
    public Material getIcon() {
        return Material.MONSTER_EGG;
    }

    public byte getIconData() {
        return (byte) 65;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Bat shooting ability with a perk",
                "of Regen V after each kill.");
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.CHAINMAIL_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.CHAINMAIL_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.CHAINMAIL_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.CHAINMAIL_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build());
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1)
        };
    }

    @Override
    public int getCost() {
        return 5500;
    }

    @Override
    public void onSelect(Player player) {
        player.setMetadata("requireLand", new FixedMetadataValue(Brawl.getInstance(), true));
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.MONSTER_EGG).data((short) 65).name(ChatColor.DARK_AQUA + "Bat Blast" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.BLUE + "Spawn bats to send the player flying").build()
        );
    }

    @Override
    public int getId() {
        return 12;
    }

    @Override
    public boolean isFree() {
        return false;
    }


    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (this.hasEquipped(player) && (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) && item != null && item.getType() == Material.MONSTER_EGG) {
            event.setCancelled(true);

            if (RegionUtil.inSpawn(player)) {
                player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                return;
            }

            if (player.hasMetadata("requireLand")) {
                player.sendMessage(ChatColor.RED + "You must land on the ground once you leave Spawn to use this!");
                return;
            }

                if (Timer.hasTimer(player, "Bat Blast")) {
                player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Bat Blast"), true) + ChatColor.RED + " before using this again!");
                return;
            }

            List<Entity> entities = Lists.newArrayList();

            for(int i = 1; i <= 6; i++) {
                entities.add(player.getWorld().spawnEntity(player.getLocation(), EntityType.BAT));
            }

            new BukkitRunnable() {

                final long stayTime = System.currentTimeMillis() + TimeUnit.MILLISECONDS.toMillis(1000L);
                final long boostTime = System.currentTimeMillis() + 50L;

                final Location location = player.getEyeLocation().clone();

                @Override
                public void run() {
                    if(System.currentTimeMillis() >= this.stayTime) {
                        this.cancel();

                        entities.forEach(Entity::remove);
                        return;
                    }

                    entities.stream()
                            .filter(Entity::isValid)
                            .forEach(bat -> {
                                if(System.currentTimeMillis() < this.boostTime) {
                                    bat.setVelocity(this.location.getDirection().clone().multiply(1.9));
                                }

                                bat.setVelocity(this.location.getDirection().clone().multiply(0.4));

                                bat.getNearbyEntities(3, 3, 3)
                                        .stream()
                                        .filter(entity -> entity instanceof Player)
                                        .map(Player.class::cast)
                                        .filter(found -> !found.getUniqueId().equals(player.getUniqueId()))
                                        .forEach(found -> {
                                            bat.setVelocity(bat.getVelocity().add(new Vector(0, 0.40, 0)));
                                            bat.getWorld().playSound(bat.getLocation(), Sound.BAT_HURT, 0.1F, 0.1F);

                                            found.setVelocity(bat.getVelocity().clone().add(new Vector(0, 0.07, 0)));

                                            if(MinecraftServer.currentTick % 3 == 0) {
                                                found.damage(10, player);
                                            }
                                        });
                            });
                }
            }.runTaskTimer(Brawl.getInstance(), 1L, 1L);

            player.getLocation().getWorld().playSound(player.getLocation(), Sound.BAT_TAKEOFF, 1F, 1F);
            Timer.addTimer(player.getUniqueId(), "Bat Blast", TimeUnit.SECONDS.toMillis(45), true);
            LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Bat Blast", 45L, TimeUnit.SECONDS, Material.GLOWSTONE_DUST));
            XPBarTimer.runXpBar(player, 45);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();

        if(killer != null && !killer.getUniqueId().equals(event.getEntity().getUniqueId()) && this.hasEquipped(killer)) {
            killer.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 10, 4));
        }
    }
}


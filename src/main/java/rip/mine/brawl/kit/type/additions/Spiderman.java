package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.*;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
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
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.region.Tag;
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Spiderman extends Kit {

    ArrayList<BlockState> toRollback = new ArrayList<>();

    @Override
    public Material getIcon() {
        return Material.WEB;
    }

    @Override
    public List<String> getDescription() {
        return Collections.singletonList(
                "Shoot webs, trapping those in sight!");
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1), new PotionEffect(PotionEffectType.WATER_BREATHING, Integer.MAX_VALUE, 0)};
    }

    @Override
    public int getCost() {
        return 6000;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public Armor getArmor() {
        return Armor.of(
                ItemBuilder.of(Material.LEATHER_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 9).color(Color.RED).build(),
                ItemBuilder.of(Material.IRON_CHESTPLATE).build(),
                ItemBuilder.of(Material.LEATHER_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 9).color(Color.BLUE).build(),
                ItemBuilder.of(Material.IRON_BOOTS).build());
    }


    @Override
    public Items getItems() {
        return new Items(ItemBuilder.of(Material.DIAMOND_SWORD).build(),
                ItemBuilder.of(Material.WEB).name(ChatColor.RED + "Web Shooter" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.WHITE + "Shoot thin strands of a special \"web fluid\" to trap").addToLore(ChatColor.WHITE + "on sight").build());
    }

    @Override
    public int getId() {
        return 6;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    public ArrayList<Location> getSurroundingLocations(Location location) {
        ArrayList<Location> list = new ArrayList<Location>();
        list.add(location.clone().add(1.0D, 0.0D, -1.0D));
        list.add(location.clone().add(-1.0D, 0.0D, -1.0D));
        list.add(location.clone().add(1.0D, 0.0D, 1.0D));
        list.add(location.clone().add(-1.0D, 0.0D, 1.0D));
        list.add(location.clone().add(0.0D, 0.0D, 0.0D));
        list.add(location.clone().add(-1.0D, 0.0D, 0.0D));
        list.add(location.clone().add(1.0D, 0.0D, 0.0D));
        list.add(location.clone().add(0.0D, 0.0D, -1.0D));
        list.add(location.clone().add(0.0D, 0.0D, 1.0D));

        list.add(location.clone().add(-1.0D, 0.0D, 0.0D));
        list.add(location.clone().add(0.0D, 0.0D, 1.0D));
        list.add(location.clone().add(0.0D, 0.0D, -1.0D));
        list.add(location.clone().add(1.0D, 0.0D, -1.0D));
        list.add(location.clone().add(1.0D, 0.0D, 1.0D));
        list.add(location.clone().add(-0.0D, 0.0D, 1.0D));
        list.add(location.clone().add(-1.0D, 0.0D, -1.0D));
        list.add(location.clone().add(1.0D, 0.0D, -1.0D));
        list.add(location.clone().add(1.0D, 0.0D, 0.0D));
        return list;
    }

    public void returnBack(BlockState blockState) {
        if (blockState instanceof Sign) {
            final Sign sign = (Sign)blockState;
            final Location location = sign.getLocation();
            location.getWorld().getBlockAt(location).setType(blockState.getType());
            final Sign sign2 = (Sign)location.getWorld().getBlockAt(location).getState();
            for (int i = 0; i < 4; ++i) {
                sign2.setLine(i, sign.getLines()[i]);
            }
            sign2.update(true);
        }
        else {
            blockState.update(true);
        }
    }


    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if(event.getEntity() instanceof Player) {
            if(this.hasEquipped((Player) event.getEntity())) {
                if(event.getCause() == DamageCause.FALL) {
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (item != null && item.getType() == Material.WEB && item.hasItemMeta()
                    && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().contains(ChatColor.RED + "Web Shooter" + ChatColor.GRAY + " (Right Click)") && this.hasEquipped(player)) {
                boolean inSpawn = RegionUtil.inSpawn(player);
                if (inSpawn) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }

                if (Timer.hasTimer(player, "Spiderman")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Spiderman"), true) + ChatColor.RED + " before using this again!");
                    return;
	        	}
	        	@SuppressWarnings("deprecation")
				FallingBlock block = player.getWorld().spawnFallingBlock(player.getEyeLocation(), Material.WEB, (byte) 0);
	        	block.setMetadata("spiderman", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId()));
	        	block.setDropItem(false);
	        	block.setVelocity(player.getEyeLocation().getDirection().multiply(2.3).add(new Vector(0, 0.3, 0)));

	        	new BukkitRunnable() {
	        	    @Override
                    public void run() {
                        if (block.isDead() || !block.isValid()) {
                            cancel();
                            player.sendMessage("dead block rip");
                            return;
                        }

                        for(Entity entity : block.getNearbyEntities(3, 3, 3)) {
                            if(entity instanceof Player) {
                                if(entity.getUniqueId().equals(player.getUniqueId()) || KitPvPProfile.getByPlayer((Player) entity).getPlayerState() != PlayerState.FIGHTING) {
                                    continue;
                                }

                                block.remove();
                                cancel();

                                Player found = (Player) entity;
//                                found.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 120, 4));

                                Location location = found.getLocation();
                                ArrayList<BlockState> blockList = new ArrayList<>();
                                //Block block = location.getBlock();

                                //if(block.getType() == Material.WATER || block.getType() == Material.STATIONARY_WATER || block.getType() == Material.LAVA || block.getType() == Material.STATIONARY_LAVA) {
                                    //location = location.add(0, 0.0D, 0);
                                //}

                                for(Location scan : getSurroundingLocations(location)) {
                                    if(scan.getBlock().getType().equals(Material.WEB)) {
                                        continue;
                                    }

                                    if(scan.getBlock().getType() != Material.AIR) continue;
                                    if(Tag.SPAWN.isTagged(scan.getBlock().getLocation())) continue;

                                    blockList.add(scan.getBlock().getState());
                                }

                                for (BlockState blockState : blockList) {
                                    toRollback.add(blockState);
                                    blockState.getBlock().setType(Material.WEB);
                                }

                                Bukkit.getScheduler().scheduleSyncDelayedTask(Brawl.getInstance(), () -> {
                                    for (BlockState blockState : blockList) {
                                        returnBack(blockState);
                                        toRollback.remove(blockState);
                                    }
                                }, 120L);

                                break;
                            }
                        }
                    }
                }.runTaskTimer(Brawl.getInstance(), 2L, 2L);

                player.getLocation().getWorld().playSound(player.getLocation(), Sound.WITHER_SHOOT, 1F, 1F);
	        	Timer.addTimer(player.getUniqueId(), "Spiderman", TimeUnit.SECONDS.toMillis(30), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Spiderman", 30L, TimeUnit.SECONDS, Material.WATER));
                XPBarTimer.runXpBar(player, 30);
            }
        }
    }


    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (event.isSneaking() && this.hasEquipped(player) && !player.isOnGround()) {
            if (Timer.hasTimer(player, "Spiderman Jump")) {
                player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Spiderman Jump"), true) + ChatColor.RED + " before using this again!");
                return;
            }

            Timer.addTimer(player.getUniqueId(), "Spiderman Jump", TimeUnit.SECONDS.toMillis(15), true);
            LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Spiderman Jump", 15L, TimeUnit.SECONDS, Material.FEATHER));
            player.setVelocity(event.getPlayer().getEyeLocation().getDirection().multiply(1.9));
            player.playSound(player.getLocation(), Sound.FIREWORK_LARGE_BLAST2, 5F, 1F);

            /*
            new BukkitRunnable() {
                @Override
                public void run() {
                    if(player.isOnGround()) {
                        cancel();
                        return;
                    }

                    player.getWorld().playEffect(player.getLocation(), Effect.MOBSPAWNER_FLAMES, 1);

                    player.getNearbyEntities(1.0, 1.0, 1.0).stream()
                            .filter(entity -> entity instanceof Player)
                            .forEach(entity -> entity.setFireTicks(20 * 5));
                }
            }.runTaskTimer(Brawl.getInstance(), 0L, 1L);*/
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (player.hasMetadata("spiderman")) {
            try {
                rip.mine.brawl.util.particles.ParticleEffect.HUGE_EXPLOSION.sendToPlayers(Bukkit.getOnlinePlayers(), player.getLocation(), 0, 0, 0, 0, 1);
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (player.getLocation().subtract(0, 1, 0).getBlock().getType() != Material.AIR) {
                player.removeMetadata("spiderman", Brawl.getInstance());
            }
        }
    }


    @EventHandler
    public void onEntityChangeBlockEvent(EntityChangeBlockEvent event) {
        if(event.getEntityType() == EntityType.FALLING_BLOCK && event.getEntity().hasMetadata("spiderman")) {
            event.getEntity().remove();
            event.setCancelled(true);

        }
    }
}
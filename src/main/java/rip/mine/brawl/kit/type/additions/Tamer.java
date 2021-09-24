package rip.mine.brawl.kit.type.additions;


import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import net.minecraft.server.v1_8_R3.AttributeInstance;
import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.GenericAttributes;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PotionEffectExpireEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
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
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class Tamer extends Kit {

    {
        this.setDisabled(true);
    }

    private final Map<UUID, Entity> horseMap = Maps.newHashMap();

    @Override
    public Material getIcon() {
        return Material.DIAMOND_BARDING;
    }

//    public byte getIconData() {
//        return (byte) NUMBER_HERE;
//    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Ride your horse into battle with",
                "a perk of Regen V to you and your",
                "horse after each kill.");
    }


    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.GOLD_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.GOLD_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.IRON_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.LEATHER_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build());
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)
        };
    }

    @Override
    public int getCost() {
        return 1500;
    }

    @Override
    public void onSelect(Player player) {
        this.horseMap.remove(player.getUniqueId());
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.GOLD_SWORD).enchant(Enchantment.DAMAGE_ALL, 2).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.MONSTER_EGG).data((short) 100).name(ChatColor.GOLD + "Spawn Horse" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.YELLOW + "Spawn a horse and switch to hay shooter").build()
        );
    }

    @Override
    public int getId() {
        return 8;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (this.hasEquipped(player) && (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) && item != null) {
            if (RegionUtil.inSpawn(player)) {
                player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                return;
            }

            if(item.getType() == Material.MONSTER_EGG && event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                event.setCancelled(true);

                player.setItemInHand(ItemBuilder.of(Material.INK_SACK).data((short) 11).name(ChatColor.GOLD + "Hay Shooter").addToLore(ChatColor.YELLOW + "Shoot at target to send them flying vertically").build());

                Horse horse = (Horse) player.getLocation().getWorld().spawnEntity(player.getLocation(), EntityType.HORSE);

                horse.getInventory().setArmor(new ItemStack(Material.DIAMOND_BARDING));
                horse.getInventory().setSaddle(new ItemStack(Material.SADDLE));
                horse.setTamed(true);

                horse.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0));
                horse.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 0));
                horse.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0));

                horse.setMetadata("tamer", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId().toString()));

                horse.setAdult();
                horse.setAgeLock(true);
                horse.setOwner(player);
                horse.setVariant(Horse.Variant.HORSE);
                horse.setColor(Horse.Color.WHITE);
                horse.setStyle(Horse.Style.NONE);
                AttributeInstance speed = ((EntityLiving) ((CraftEntity) horse).getHandle()).getAttributeInstance(GenericAttributes.c);
                speed.setValue(0.75D);
                horse.setJumpStrength(1.0D);
                horse.getInventory().setSaddle(new ItemStack(Material.SADDLE));
                horse.setMaxHealth(30.0D);
                horse.setHealth(30.0D);
                horse.setCustomName(ChatColor.GOLD + player.getName() + ChatColor.YELLOW + "'s horse");
                horse.setCustomNameVisible(true);
                horse.setPassenger(player);
                player.sendMessage(ChatColor.YELLOW + "You have spawned your horse.");

                this.horseMap.put(player.getUniqueId(), horse);
            } else if(item.getType() == Material.INK_SACK) {
                if (Timer.hasTimer(player, "Tamer")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Tamer"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                Location standingLoc = player.getEyeLocation();
                Item droppedItem = player.getWorld().dropItem(standingLoc, ItemBuilder.of(Material.HAY_BLOCK).name("1").build());
                Vector vector = player.getEyeLocation().getDirection().multiply(1.20).add(new Vector(0, 0.2, 0));

                droppedItem.setPickupDelay(Integer.MAX_VALUE);
                droppedItem.setVelocity(vector);

                player.getLocation().getWorld().playSound(player.getLocation(), Sound.WITHER_SHOOT, 1F, 1F);

                List<Item> droppedItems = Lists.newArrayList();

                new BukkitRunnable() {

                    long lastDrop = System.currentTimeMillis() + 500L;
                    int dropped = 0;

                    @Override
                    public void run() {
                        if (droppedItem.isOnGround() || droppedItem.isDead() || !droppedItem.isValid()) {
                            cancel();
                            droppedItem.remove();
                            droppedItems.forEach(Item::remove);
                            //player.sendMessage("dead item rip");
                            return;
                        }

                        if(!droppedItems.isEmpty()) {
                            Iterator<Item> iterator = droppedItems.iterator();

                            iterator.forEachRemaining(item -> {
                                if (item.isOnGround() || item.isDead() || !item.isValid()) {
                                    item.remove();
                                    iterator.remove();
                                }
                            });
                        }

                        for(Entity entity : droppedItem.getNearbyEntities(1, 1, 1)) {
                            if(entity instanceof Player) {
                                if(entity.getUniqueId().equals(player.getUniqueId()) || KitPvPProfile.getByPlayer((Player) entity).getPlayerState() != PlayerState.FIGHTING) {
                                    continue;
                                }

                                droppedItem.remove();
                                cancel();

                                player.playSound(player.getLocation(), Sound.ANVIL_LAND, 1f, 1f);

                                Player found = (Player) entity;
                                found.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 20 * 3, 1));
                                found.playSound(player.getLocation(), Sound.ANVIL_LAND, 1f, 1f);
                                found.damage(4, player);

                                Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () ->
                                        found.setVelocity(new Vector(0, 3.0, 0)), 2L);
                                return;
                            }
                        }

                        if(this.dropped < 2 && System.currentTimeMillis() >= this.lastDrop) {
                            this.dropped++;
                            this.lastDrop = System.currentTimeMillis() + 500L;

                            Item newDroppedItem = player.getWorld().dropItem(standingLoc, ItemBuilder.of(Material.HAY_BLOCK).name(String.valueOf(this.dropped)).build());
                            newDroppedItem.setVelocity(vector);

                            droppedItems.add(newDroppedItem);
                        }
                    }
                }.runTaskTimer(Brawl.getInstance(), 1L, 1L);

                Timer.addTimer(player.getUniqueId(), "Tamer", TimeUnit.SECONDS.toMillis(30), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Tamer", 30L, TimeUnit.SECONDS, Material.GLOWSTONE_DUST));
                XPBarTimer.runXpBar(player, 30);
            }
        }
    }

    @EventHandler
    public void onPotionEffectExpire(PotionEffectExpireEvent event) {
        if(event.getEntity() instanceof Horse && event.getEntity().hasMetadata("tamer")) {
            Bukkit.getScheduler().runTask(Brawl.getInstance(), () -> event.getEntity().addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0)));
        }
    }

    @EventHandler
    public void onRightClick(PlayerInteractEntityEvent event) {
        if(event.getRightClicked() instanceof Horse && event.getRightClicked().hasMetadata("tamer") && !event.getPlayer().getUniqueId().equals(UUID.fromString(event.getRightClicked().getMetadata("tamer").get(0).asString()))) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof Horse && event.getDamager() instanceof Player) {
            Player player = (Player) event.getDamager();
            Entity entity = this.horseMap.get(player.getUniqueId());

            if(entity != null && entity.getUniqueId().equals(event.getEntity().getUniqueId())) {
                event.setCancelled(true);
                player.sendMessage(ChatColor.RED + "You cannot damage your horse.");
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        if(this.hasEquipped(player)) {
            Entity entity = this.horseMap.remove(player.getUniqueId());

            if(entity != null) {
                entity.remove();
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        if(this.hasEquipped(player)) {
            Entity entity = this.horseMap.remove(player.getUniqueId());

            if(entity != null) {
                entity.remove();
            }
        }

        Player killer = player.getKiller();

        if(killer != null && this.hasEquipped(killer)) {
            killer.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 5, 4), true);

            Entity entity = this.horseMap.get(player.getUniqueId());

            if(entity != null) {
                ((Horse) entity).addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 5, 4), true);
            }
        }
    }
}


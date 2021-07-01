package rip.mine.brawl.kit.type.additions;


import com.google.common.collect.Lists;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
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

//REPLACE THE WITHER SKULLS
public class Wither extends Kit {

    @Override
    public Material getIcon () {
        return Material.SKULL_ITEM;
    }

    public byte getIconData() {
        return (byte) 1;
    }

    @Override
    public List<String> getDescription () {
        return Arrays.asList(
                "Surround your enemies with strong Wither Skeletons");
    }

    @Override
    public Armor getArmor () {
        return Armor.of(ItemBuilder.of(Material.IRON_HELMET).build(),
                ItemBuilder.of(Material.CHAINMAIL_CHESTPLATE).build(),
                ItemBuilder.of(Material.IRON_LEGGINGS).build(),
                ItemBuilder.of(Material.DIAMOND_BOOTS).build());
    }

    @Override
    public PotionEffect[] getPotionEffects () {
        return null;
    }

    @Override
    public int getCost () {
        return 1500;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public Items getItems () {
        return new Items(ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 2).build(),
                ItemBuilder.of(Material.INK_SACK).data((short) 12).name(ChatColor.GOLD + "Spawn Withers" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.GOLD + "Right-click to spawn wither skeletons").addToLore(ChatColor.GOLD + "that attacks other players.").build());
    }

    @Override
    public int getId () {
        return 5;
    }

    @EventHandler
    public void onPlayerInteract (PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (item != null && item.getType() == Material.INK_SACK && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().contains(ChatColor.GOLD + "Spawn Withers" + ChatColor.GRAY + " (Right Click)") && this.hasEquipped(player)) {
                boolean inSpawn = RegionUtil.inSpawn(player);
                if (inSpawn) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }
                if (Timer.hasTimer(player, "Wither")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Wither"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                List<Entity> entities = Lists.newArrayList();

                for(int i = 0; i < 3; i++) {
                    Skeleton entity = (Skeleton) player.getWorld().spawnEntity(player.getLocation(), EntityType.SKELETON);
                    entity.setSkeletonType(Skeleton.SkeletonType.WITHER);
                    entity.setMetadata("owner", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId().toString()));
                    entity.setTarget(this.closestPlayer(entity));
                    entity.getEquipment().setHelmet(ItemBuilder.of(Material.LEATHER_HELMET).color(Color.BLACK).build());
                    entity.getEquipment().setChestplate(ItemBuilder.of(Material.LEATHER_CHESTPLATE).color(Color.BLACK).build());
                    entity.getEquipment().setItemInHand(new ItemStack(Material.STONE_SWORD));
                    entity.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 3, 2));

                    entities.add(entity);
                }

                new BukkitRunnable() {

                    final long start = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(10L);

                    @Override
                    public void run() {
                        if(System.currentTimeMillis() >= this.start || player.isDead() || !player.isOnline()) {
                            cancel();
                            entities.stream().filter(Entity::isValid).forEach(Entity::remove);
                            return;
                        }

                        entities.forEach(entity -> ((Skeleton) entity).setTarget(closestPlayer(entity)));
                    }
                }.runTaskTimer(Brawl.getInstance(), 5L, 5L);

                Timer.addTimer(player.getUniqueId(), "Wither", TimeUnit.SECONDS.toMillis(35), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Wither", 35L, TimeUnit.SECONDS, Material.EGG));
                XPBarTimer.runXpBar(player, 35);
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof Skeleton && event.getDamager() instanceof Player) {
            Skeleton wither = (Skeleton) event.getEntity();
            Player player = (Player) event.getDamager();

            if(wither.hasMetadata("owner") && UUID.fromString(wither.getMetadata("owner").get(0).asString()).equals(player.getUniqueId())) {
                event.setCancelled(true);
                player.sendMessage(ChatColor.RED + "You cannot damage your own creatures.");
            }
         } else if(event.getEntity() instanceof Player && event.getDamager() instanceof Skeleton) {
            Player player = (Player) event.getEntity();
            Skeleton wither = (Skeleton) event.getDamager();

            event.setCancelled(true);

            if(wither.hasMetadata("owner")) {
                Player owner = Bukkit.getPlayer(UUID.fromString(wither.getMetadata("owner").get(0).asString()));

                if(owner != null) {
                    player.damage(5, owner);
                    player.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 20 * 10, 0));
                }
            }
        }
    }

    @EventHandler
    public void onEntityTarget(EntityTargetEvent event) {
        if(event.getEntity() instanceof Skeleton
                && event.getTarget() instanceof Player
                && event.getEntity().hasMetadata("owner")
                && UUID.fromString(event.getEntity().getMetadata("owner").get(0).asString()).equals(event.getTarget().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    private Player closestPlayer(Entity wither) {
        UUID owner = UUID.fromString(wither.getMetadata("owner").get(0).asString());

        Player closest = null;
        double lastDistance = 0;

        for(Entity entity : wither.getNearbyEntities(5, 5, 5)) {
            if(!(entity instanceof Player)) {
                continue;
            }

            Player possiblePlayer = (Player) entity;

            if(owner.equals(possiblePlayer.getUniqueId())) {
                continue;
            }

            double possibleNewDistance = wither.getLocation().distance(possiblePlayer.getLocation());

            if(closest == null) {
                closest = possiblePlayer;
                lastDistance = possibleNewDistance;
                continue;
            }

            if(possibleNewDistance < lastDistance) {
                closest = possiblePlayer;
                lastDistance = possibleNewDistance;
            }
        }

        return closest;
    }

    @Override
    public boolean isFree () {
        return false;
    }
}

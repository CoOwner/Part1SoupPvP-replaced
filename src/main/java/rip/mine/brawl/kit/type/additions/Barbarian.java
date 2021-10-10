package rip.mine.brawl.kit.type.additions;


import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Silverfish;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.entity.SilverfishSwarmEntity;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.EntityTypes;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

//WIP
public class Barbarian extends Kit {

    @Override
    public Material getIcon () {
        return Material.STONE_SWORD;
    }

    @Override
    public List<String> getDescription () {
        return Arrays.asList(
                "Surround your enemies with",
                "a swarm of silverfish.");
    }

    @Override
    public Armor getArmor () {
        return null;
    }

    @Override
    public PotionEffect[] getPotionEffects () {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 2)
        };
    }

    @Override
    public int getCost () {
        return 5000;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public Items getItems () {
        return new Items(ItemBuilder.of(Material.STONE_SWORD).enchant(Enchantment.DAMAGE_ALL, 2).enchant(Enchantment.DURABILITY, 10).build(),
                ItemBuilder.of(Material.INK_SACK).data((short) 12).name(ChatColor.DARK_AQUA + "Silverfish Swarm" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.GRAY + "Releases the leash").build());
    }

    @Override
    public int getId () {
        return 7;
    }

    @EventHandler
    public void onPlayerInteract (PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (item != null && item.getType() == Material.INK_SACK && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().contains(ChatColor.DARK_AQUA + "Silverfish Swarm" + ChatColor.GRAY + " (Right Click)") && this.hasEquipped(player)) {
                boolean inSpawn = RegionUtil.inSpawn(player);
                if (inSpawn) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }
                if (Timer.hasTimer(player, "Silverfish Swarm")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Silverfish Swarm"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 20 * 6, 1), true);

                Player closest = null;
                double lastDistance = 0;

                for(Entity entity : player.getNearbyEntities(10, 10, 10)) {
                    if(!(entity instanceof Player)) {
                        continue;
                    }

                    Player possiblePlayer = (Player) entity;

                    if(player.getUniqueId().equals(possiblePlayer.getUniqueId())) {
                        continue;
                    }

                    double possibleNewDistance = player.getLocation().distance(possiblePlayer.getLocation());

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

                for(int i = 0; i < 4; i++) {
                    Entity entity = player.getWorld().spawnEntity(player.getLocation(), EntityType.SILVERFISH);
                    entity.setMetadata("owner", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId().toString()));

                    if(closest != null) {
                        ((Silverfish) entity).setTarget(closest);
                    }

                    Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
                        if(entity.isValid()) {
                            entity.remove();
                        }
                    }, 20L * 5); // remove after 5 seconds
                }

                //EntityTypes.spawnEntity(new SilverfishSwarmEntity(player.getWorld()), player.getLocation());
                //EntityTypes.spawnEntity(new SilverfishSwarmEntity(player.getWorld()), player.getLocation());
                //EntityTypes.spawnEntity(new SilverfishSwarmEntity(player.getWorld()), player.getLocation());

                player.playSound(player.getLocation(), Sound.WITHER_SHOOT, 1F, 1F);
                Timer.addTimer(player.getUniqueId(), "Silverfish Swarm", TimeUnit.SECONDS.toMillis(35), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Silverfish Swarm", 35L, TimeUnit.SECONDS, Material.EGG));
                XPBarTimer.runXpBar(player, 35);
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(event.getEntity() instanceof Silverfish && event.getDamager() instanceof Player) {
            Silverfish silverfish = (Silverfish) event.getEntity();
            Player player = (Player) event.getDamager();

            if(silverfish.hasMetadata("owner") && UUID.fromString(silverfish.getMetadata("owner").get(0).asString()).equals(player.getUniqueId())) {
                event.setCancelled(true);
                player.sendMessage(ChatColor.RED + "You cannot damage your own creatures.");
            }
         } else if(event.getEntity() instanceof Player && event.getDamager() instanceof Silverfish) {
            Player player = (Player) event.getEntity();
            Silverfish silverfish = (Silverfish) event.getDamager();

            event.setCancelled(true);

            if(silverfish.hasMetadata("owner")) {
                Player owner = Bukkit.getPlayer(UUID.fromString(silverfish.getMetadata("owner").get(0).asString()));

                if(owner != null) {
                    player.damage(4, owner);
                }
            }
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        event.setDroppedExp(0);
    }

    @EventHandler
    public void onEntityTarget(EntityTargetEvent event) {
        if(event.getEntity() instanceof Silverfish
                && event.getTarget() instanceof Player
                && event.getEntity().hasMetadata("owner")
                && UUID.fromString(event.getEntity().getMetadata("owner").get(0).asString()).equals(event.getTarget().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @Override
    public boolean isFree() {
        return false;
    }
}

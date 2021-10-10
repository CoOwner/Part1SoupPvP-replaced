package rip.mine.brawl.kit.type.additions;


import com.google.common.collect.Maps;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.entity.SilverfishSwarmEntity;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.EntityTypes;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

//WIP
public class Grappler extends Kit {

    private final Map<UUID, Long> grap = Maps.newHashMap();

    @Override
    public Material getIcon () {
        return Material.LEASH;
    }

    @Override
    public List<String> getDescription () {
        return Arrays.asList(
                "Grapple around the map",
                "Swing target to target by grappling");
    }

    @Override
    public Armor getArmor () {
        return Armor.of(ItemBuilder.of(Material.CHAINMAIL_HELMET).build(),
                ItemBuilder.of(Material.IRON_CHESTPLATE).build(),
                ItemBuilder.of(Material.LEATHER_LEGGINGS).build(),
                ItemBuilder.of(Material.DIAMOND_BOOTS).build());
    }

    @Override
    public PotionEffect[] getPotionEffects () {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)};
    }

    @Override
    public int getCost () {
        return 3500;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public Items getItems () {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.FISHING_ROD).name(ChatColor.GOLD + "Grappler" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.YELLOW + "Scout away or to enemies.").build()
        );
    }

    @Override
    public int getId () {
        return 19;
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        Player player = event.getPlayer();

        if(this.hasEquipped(player) && event.getState() != PlayerFishEvent.State.FISHING) {
            boolean inSpawn = RegionUtil.inSpawn(player);
            if (inSpawn) {
                player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                return;
            }
            if(Timer.hasTimer(player, "Grappler")) {
                player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Grappler"), true) + ChatColor.RED + " before using this again!");
                return;
            }

            Fish hook = event.getHook();

            Vector vector = hook.getLocation().toVector();
            vector.subtract(player.getLocation().toVector());
            vector.normalize();
            vector.multiply(2.2);

            player.setVelocity(vector);

            hook.remove();

            player.playSound(player.getLocation(), Sound.FIREWORK_BLAST2, 1F, 1F);
            Timer.addTimer(player.getUniqueId(), "Grappler", TimeUnit.SECONDS.toMillis(15), true);
            LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Grappler", 15L, TimeUnit.SECONDS, Material.FISHING_ROD));
            XPBarTimer.runXpBar(player, 15);

            grap.put(player.getUniqueId(), System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(5L));
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if(event.getEntity() instanceof Player && event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            Player player = (Player) event.getEntity();

            if(this.hasEquipped(player) && this.grap.getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis()) {
                event.setCancelled(true);
                this.grap.remove(player.getUniqueId());
            }
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if(this.hasEquipped(player) && this.grap.getOrDefault(player.getUniqueId(), 0L) < System.currentTimeMillis()) {
            this.grap.remove(player.getUniqueId());
        }
    }

    @Override
    public boolean isFree () {
        return false;
    }
}

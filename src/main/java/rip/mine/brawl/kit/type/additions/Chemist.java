package rip.mine.brawl.kit.type.additions;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.Sound;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.particles.ParticleEffect;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;


public class Chemist extends Kit {

    @Override
    public Material getIcon() {
        return Material.POTION;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Slow down your enemies",
                "with poison or take them",
                "down with damage pots",
                "that refill upon kills.");
    }

    public byte getIconData() {
        return (byte) 16428;
    }

    @Override
    public int getCost() {
        return 4500;
    }

    @Override
    public void onSelect(Player player) {

    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1)};
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.CHAINMAIL_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.IRON_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.CHAINMAIL_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build(),
                ItemBuilder.of(Material.CHAINMAIL_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).build());
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.STONE_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.FIREWORK_CHARGE).amount(1).name(ChatColor.GOLD + "Smoke Bomb" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.GOLD + "Reduces enemy visibility to the enemy").addToLore(ChatColor.GOLD + "players by 50% for 6 seconds").build(),
                new ItemStack(Material.POTION, 3, (short) 16428),
                new ItemStack(Material.POTION, 1, (short) 16420)
        );
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (player.getKiller() != null) {
            if (this.hasEquipped(player.getKiller())) {
                Player killer = player.getKiller();
                killer.getInventory().setItem(2, ItemBuilder.of(Material.POTION).data((short) 16428).amount(2).build());
                killer.getInventory().setItem(3, ItemBuilder.of(Material.POTION).data((short) 16420).amount(1).build());
                killer.updateInventory();
            }
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (item != null && item.getType() == Material.FIREWORK_CHARGE && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().contains(ChatColor.GOLD + "Smoke Bomb" + ChatColor.GRAY + " (Right Click)") && this.hasEquipped(player)) {
                event.setUseInteractedBlock(Event.Result.DENY);
                event.setUseItemInHand(Event.Result.DENY);
                event.setCancelled(true);
                boolean inSpawn = RegionUtil.inSpawn(player);
                if (inSpawn) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }
                if (Timer.hasTimer(player, "Smoke Bomb")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Smoke Bomb"), true) + ChatColor.RED + " before using this again!");
                    return;
                }
                ItemStack bomb = new ItemStack(Material.POTION);
                PotionMeta meta = (PotionMeta) bomb.getItemMeta();
                meta.addCustomEffect(new PotionEffect(PotionEffectType.SLOW, 100, 3), true);
                meta.addCustomEffect(new PotionEffect(PotionEffectType.CONFUSION, 100, 3), true);
                meta.addCustomEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 3), true);
                bomb.setItemMeta(meta);


                ThrownPotion thrownPotion = player.launchProjectile(ThrownPotion.class);
                thrownPotion.setItem(bomb);
                List<Block> lineOfSight = player.getLineOfSight((Set<Material>) null, 5);
                for (Block block : lineOfSight) {
                    try {
                        ParticleEffect.SMOKE_LARGE.sendToPlayers(Bukkit.getOnlinePlayers(), block.getLocation(), 0, 0, 0, 0, 1);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                player.playSound(player.getLocation(), Sound.SPLASH, 1F, 1F);
                thrownPotion.setMetadata("chemist", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId()));
                Timer.addTimer(player.getUniqueId(), "Smoke Bomb", TimeUnit.SECONDS.toMillis(30), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Smoke Bomb", 30L, TimeUnit.SECONDS, Material.FIREWORK_CHARGE));
                XPBarTimer.runXpBar(player, 30);
            }
        }
    }


    @Override
    public int getId() {
        return 15;
    }

    @Override
    public boolean isFree() {
        return false;
    }


}

package rip.mine.brawl.kit.type.additions;

import com.google.common.collect.Maps;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.MaterialData;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.item.Armor;
import rip.mine.brawl.kit.item.Items;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.util.DurationFormatter;
import rip.mine.brawl.util.XPBarTimer;
import rip.mine.spartan.util.ItemBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class Kidnapper extends Kit {

    @Override
    public Material getIcon() {
        return Material.TRIPWIRE_HOOK;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "Create a sphere of ice around you",
                "and get strength two for 5 seconds.");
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
        player.setMetadata("requireLand", new FixedMetadataValue(Brawl.getInstance(), true));
    }

    @Override
    public PotionEffect[] getPotionEffects() {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0)
        };
    }

    @Override
    public Armor getArmor() {
        return Armor.of(ItemBuilder.of(Material.LEATHER_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 10).color(Color.WHITE).build(),
                    ItemBuilder.of(Material.LEATHER_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 10).color(Color.WHITE).build(),
                ItemBuilder.of(Material.LEATHER_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 10).color(Color.WHITE).build(),
                ItemBuilder.of(Material.LEATHER_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 2).enchant(Enchantment.DURABILITY, 10).color(Color.WHITE).build());
    }

    @Override
    public Items getItems() {
        return new Items(
                ItemBuilder.of(Material.IRON_SWORD).enchant(Enchantment.DAMAGE_ALL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.TRIPWIRE_HOOK).name(ChatColor.LIGHT_PURPLE + "Fluffy handcuffs" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.LIGHT_PURPLE + "Restraint devices designed to secure a box to").addToLore(ChatColor.LIGHT_PURPLE + "lock enemy in proximity to each other").build()
        );
    }

    @Override
    public int getId() {
        return 16;
    }

    @Override
    public boolean isFree() {
        return false;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        Player player = event.getPlayer();

        if((action.equals(Action.RIGHT_CLICK_AIR) || action.equals(Action.RIGHT_CLICK_BLOCK)) && this.hasEquipped(player)) {
            ItemStack item = event.getItem();

            if(item != null && item.getType() == Material.PACKED_ICE) {
                if(RegionUtil.inSpawn(player)) {
                    player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                    return;
                }

                if (player.hasMetadata("requireLand")) {
                    player.sendMessage(ChatColor.RED + "You must land on the ground once you leave Spawn to use this!");
                    return;
                }

                if(Timer.hasTimer(player, "IceSpawner")) {
                    player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "IceSpawner"), true) + ChatColor.RED + " before using this again!");
                    return;
                }

                Map<Location, MaterialData> materials = Maps.newHashMap();

                for(Location location : this.generateSphere(player.getLocation(), 5)) {
                    Block block = location.getBlock();

                    if(block != null
                            && !block.getType().isSolid()
                            && !block.getType().isOccluding()
                            && !block.isLiquid()
                            && block.getType() != Material.PACKED_ICE) {
                        materials.put(location, new MaterialData(block.getType(), block.getData()));

                        block.setType(Material.PACKED_ICE);
                    }
                }

                player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 100, 1)); // give str 2

                Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () ->
                        materials.forEach((loc, data) -> loc.getBlock().setTypeIdAndData(data.getItemTypeId(), data.getData(), false)), 20L * 5);

                Timer.addTimer(player.getUniqueId(), "IceSpawner", TimeUnit.SECONDS.toMillis(30), true);
                LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("IceSpawner", 30L, TimeUnit.SECONDS, Material.ICE));
                XPBarTimer.runXpBar(player, 30);
            }
        }
    }

    private List<Location> generateSphere(Location centerBlock, int radius) {
        List<Location> circleBlocks = new ArrayList<>();

        int bx = centerBlock.getBlockX();
        int by = centerBlock.getBlockY();
        int bz = centerBlock.getBlockZ();

        for (int x = bx - radius; x <= bx + radius; x++) {
            for (int y = by - radius; y <= by + radius; y++) {
                for (int z = bz - radius; z <= bz + radius; z++) {
                    double distance = ((bx - x) * (bx - x) + ((bz - z) * (bz - z)) + ((by - y) * (by - y)));

                    if (distance < radius * radius && !(distance < ((radius - 1) * (radius - 1)))) {
                        Location l = new Location(centerBlock.getWorld(), x, y, z);
                        circleBlocks.add(l);
                    }
                }
            }
        }

        return circleBlocks;
    }
}

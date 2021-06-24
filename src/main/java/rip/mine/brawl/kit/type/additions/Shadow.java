package rip.mine.brawl.kit.type.additions;


import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.google.common.collect.Maps;
import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import lombok.AllArgsConstructor;
import net.minecraft.server.v1_7_R4.EntityEnderman;
import net.minecraft.server.v1_7_R4.PacketPlayOutNamedSoundEffect;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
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

import java.util.*;
import java.util.concurrent.TimeUnit;

public class Shadow extends Kit {

    private final String[] sounds = {
            "mob.endermen.scream", "mob.endermen.idle", "mob.endermen.hit",
            "mob.endermen.death", "mob.endermen.portal", "mob.endermen.stare"
    };

    @Override
    public void setup() {
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(Brawl.getInstance(),
                ListenerPriority.NORMAL,
                PacketType.Play.Server.NAMED_SOUND_EFFECT) {
            @Override
            public void onPacketSending(PacketEvent event) {
                if(event.getPacketType() == PacketType.Play.Server.NAMED_SOUND_EFFECT) {
                    String effect = event.getPacket().getStrings().read(0);

                    if(effect != null) {
                        for(String sound : sounds) {
                            if(sound.equalsIgnoreCase(effect)) {
                                event.setCancelled(true);
                                return;
                            }
                        }
                    }
                }
            }
        });
    }

    @Override
    public Material getIcon () {
        return Material.SULPHUR;
    }

    @Override
    public List<String> getDescription () {
        return Arrays.asList(
                "Spawn in a ring of",
                "Endermen for defense.",
                "Gain +10 armor durability per kill!");
    }

    @Override
    public Armor getArmor () {
        return Armor.of(ItemBuilder.of(Material.LEATHER_HELMET).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.IRON_CHESTPLATE).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.GOLD_LEGGINGS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.LEATHER_BOOTS).enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1).enchant(Enchantment.DURABILITY, 3).build());
    }

    @Override
    public PotionEffect[] getPotionEffects () {
        return new PotionEffect[]{
                new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1)
        };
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
        return new Items(
                ItemBuilder.of(Material.DIAMOND_BOOTS).enchant(Enchantment.DURABILITY, 3).build(),
                ItemBuilder.of(Material.SULPHUR).name(ChatColor.GOLD + "Shadow Endermen" + ChatColor.GRAY + " (Right Click)").addToLore(ChatColor.GOLD + "Spawn a circle of endermens").build(),
                new ItemStack(Material.POTION, 3, (short) 16428)

        );
    }

    @Override
    public int getId () {
        return 5;
    }

    @Override
    public boolean isFree () {
        return false;
    }


    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if(this.hasEquipped(player) && (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) && item != null && item.getType() == Material.SULPHUR) {
            if(RegionUtil.inSpawn(player)) {
                player.sendMessage(ChatColor.RED + "You cannot do this while in Spawn!");
                return;
            }

            if(Timer.hasTimer(player, "Shadow")) {
                player.sendMessage(ChatColor.RED + "You must wait " + ChatColor.BOLD + DurationFormatter.getRemaining(Timer.getRemaining(player.getUniqueId(), "Shadow"), true) + ChatColor.RED + " before using this again!");
                return;
            }

            List<XLocation> xLocations = this.getSurroundingLocations(player.getLocation());
            Map<Entity, Location> entities = Maps.newHashMap();

            xLocations.stream().filter(xLoc -> xLoc.endermen).forEach(xLoc -> {
                Entity entity = xLoc.location.getWorld().spawnEntity(xLoc.location, EntityType.ENDERMAN);
                entity.setMetadata("shadowEndermen", new FixedMetadataValue(Brawl.getInstance(), player.getUniqueId().toString()));
                entity.setVelocity(new Vector());

                entities.put(entity, entity.getLocation());
            });

            long start = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(10);

            new BukkitRunnable() {

                long lastHit = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(1L);

                @Override
                public void run() {
                    if(System.currentTimeMillis() >= start) {
                        cancel();
                        entities.keySet().forEach(Entity::remove);
                        return;
                    }

                    for (Map.Entry<Entity, Location> entry : entities.entrySet()) {
                        Entity entity = entry.getKey();
                        Location defaultLoc = entry.getValue();

                        if(entity.getLocation().getBlockX() != defaultLoc.getBlockX() || entity.getLocation().getBlockZ() != defaultLoc.getBlockZ()) {
                            entity.teleport(defaultLoc);
                        }
                    }

                    if(System.currentTimeMillis() >= this.lastHit) {
                        for (Player p : Bukkit.getOnlinePlayers()) {
                            if (p.getUniqueId().equals(player.getUniqueId())) {
                                continue;
                            }

                            xLocations.stream()
                                    .filter(xLocation -> xLocation.location.getBlockX() == p.getLocation().getBlockX() && xLocation.location.getBlockZ() == p.getLocation().getBlockZ())
                                    .findFirst().ifPresent(xLoc -> p.damage(8.0, player));
                        }

                        this.lastHit = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(1L);
                    }
                }
            }.runTaskTimer(Brawl.getInstance(), 2L, 2L);

            Timer.addTimer(player.getUniqueId(), "Shadow", TimeUnit.SECONDS.toMillis(60), true);
            LunarClientAPI.getInstance().sendCooldown(player, new LCCooldown("Shadow", 60L, TimeUnit.SECONDS, Material.GLOWSTONE_DUST));
            XPBarTimer.runXpBar(player, 60);
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if(event.getEntity() instanceof Enderman) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if(event.getEntity().getType() == EntityType.ENDERMAN) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityTeleport(EntityTeleportEvent event) {
        if(event.getEntity().hasMetadata("shadowEndermen")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(event.getEntity().hasMetadata("shadowEndermen") || event.getDamager().hasMetadata("shadowEndermen")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityTarget(EntityTargetEvent event) {
        if(event.getEntity().hasMetadata("shadowEndermen")) {
            event.setCancelled(true);
            event.setTarget(null);
        }
    }

    @AllArgsConstructor
    public static class XLocation {

        private final Location location;
        private final boolean endermen;
    }

    public ArrayList<XLocation> getSurroundingLocations(Location location) {
        ArrayList<XLocation> xlist = new ArrayList<>();
        ArrayList<Location> list = new ArrayList<>();

        xlist.add(new XLocation(location.clone().add(2.0D, 0.0D, 0.0D), true));
        xlist.add(new XLocation(location.clone().add(-2.0D, 0.0D, 0.0D), true));

        xlist.add(new XLocation(location.clone().add(0.0D, 0.0D, 2.0D), true));
        xlist.add(new XLocation(location.clone().add(0.0D, 0.0D, -2.0D), true));

        xlist.add(new XLocation(location.clone().add(1.0D, 0.0D, 1.0D), true));
        xlist.add(new XLocation(location.clone().add(-1.0D, 0.0D, -1.0D), true));
        xlist.add(new XLocation(location.clone().add(-1.0D, 0.0D, 1.0D), true));
        xlist.add(new XLocation(location.clone().add(1.0D, 0.0D, -1.0D), true));

        list.add(location.clone().add(0.0D, 0.0D, 0.0D));
        list.add(location.clone().add(-1.0D, 0.0D, 0.0D));
        list.add(location.clone().add(1.0D, 0.0D, 0.0D));
        list.add(location.clone().add(0.0D, 0.0D, -1.0D));
        list.add(location.clone().add(0.0D, 0.0D, 1.0D));

        list.add(location.clone().add(-1.0D, 0.0D, 0.0D));
        list.add(location.clone().add(0.0D, 0.0D, 1.0D));
        list.add(location.clone().add(0.0D, 0.0D, -1.0D));
        list.add(location.clone().add(-0.0D, 0.0D, 1.0D));
        list.add(location.clone().add(1.0D, 0.0D, 0.0D));

        list.forEach(loc -> xlist.add(new XLocation(loc, false)));

        return xlist;
    }
}


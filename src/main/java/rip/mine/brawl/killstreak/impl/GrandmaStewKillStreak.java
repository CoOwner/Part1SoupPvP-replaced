package rip.mine.brawl.killstreak.impl;

import com.google.common.collect.Lists;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.killstreak.KillStreak;
import rip.mine.pivot.player.PlayerData;
import rip.mine.pivot.util.Msg;
import rip.mine.spartan.util.ItemBuilder;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class GrandmaStewKillStreak extends KillStreak implements Listener {

    private static final List<PotionEffect> EFFECTS = Arrays.asList(
            new PotionEffect(PotionEffectType.SPEED, 20 * 20, 2),
            new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20 * 8, 1),
            new PotionEffect(PotionEffectType.REGENERATION, 20 * 20, 2),
            new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 20 * 60 * 10, 0)
    );

    private final List<UUID> checkPlayers = Lists.newArrayList();

    @Override
    public void onEnable() {
        new BukkitRunnable() {

            @Override
            public void run() {
                Iterator<UUID> iterator = checkPlayers.iterator();

                while (iterator.hasNext()) {
                    UUID uuid = iterator.next();
                    Player player = Bukkit.getPlayer(uuid);

                    if(player == null) {
                        iterator.remove();
                        continue;
                    }

                    if(!isSame(player.getItemInHand(), getItem())) {
                        iterator.remove();

                        player.setFoodLevel(20);
                    }
                }
            }
        }.runTaskTimer(Brawl.getInstance(), 40L, 40L);
    }

    @EventHandler
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        if(this.isSame(event.getItem(), this.getItem())) {
            Player player = event.getPlayer();
            player.addPotionEffects(EFFECTS);

            PlayerData data = PlayerData.getByUuid(player.getUniqueId());

            Msg.sendMessage("&4&lAlert! " + data.getDisplayRank().getColor() + data.getDisplayName() + " &eis on a rampage and has consumed &dGrandma's Stew &ekeep your distance!");
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            ItemStack item = player.getItemInHand();

            if(this.isSame(item, this.getItem())) {
                this.checkPlayers.add(player.getUniqueId());

                player.setFoodLevel(player.getFoodLevel() - 1);
            }
        }
    }

    @Override
    public ItemStack getItem() {
        return ItemBuilder.of(Material.MUSHROOM_SOUP)
                .name(ChatColor.GOLD + "Grandma's Stew" + ChatColor.GRAY + " (Right Click)")
                .addToLore("&bSpeed III &7(0:30)")
                .addToLore("&dRegeneration III &7(0:30)")
                .addToLore("&4Strength II &7(0:05)")
                .addToLore("&6Fire Resistance &7(10:00)")
                .enchant(Enchantment.DURABILITY, 3)
                .build();
    }

    @Override
    public String getDisplayMessage() {
        return "Grandma's Stew";
    }

    @Override
    public int getStreak() {
        return 50;
    }
}

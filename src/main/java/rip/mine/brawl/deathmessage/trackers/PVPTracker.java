package rip.mine.brawl.deathmessage.trackers;

import rip.mine.brawl.deathmessage.event.CustomPlayerDamageEvent;
import rip.mine.brawl.deathmessage.objects.PlayerDamage;
import rip.mine.brawl.deathmessage.util.MobUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import rip.mine.pivot.player.PlayerData;
import rip.mine.pivot.util.CC;
import rip.mine.spartan.util.UUIDUtils;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class PVPTracker implements Listener {

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCustomPlayerDamage(CustomPlayerDamageEvent event) {
        if (event.getCause() instanceof EntityDamageByEntityEvent) {
            EntityDamageByEntityEvent e = (EntityDamageByEntityEvent) event.getCause();

            if (e.getDamager() instanceof Player) {
                Player damager = (Player) e.getDamager();
                Player damaged = event.getPlayer();

                event.setTrackerDamage(new PVPDamage(damaged.getName(), event.getDamage(), damager.getName(), damager.getItemInHand()));
            }
        }
    }

    public static class PVPDamage extends PlayerDamage {

        private String itemString;
        private final List<String> slainMessageList = Arrays.asList("destroyed", "demolished", "laid out", "wrecked"); // finish this (make it proper)
        //"diagnosed with coronavirus" removed
//        "sent to the hub", removed
        //"taken out live"

        public PVPDamage(String damaged, double damage, String damager, ItemStack itemStack) {
            super(damaged, damage, damager);
            this.itemString = "Error";

            if (itemStack.getType() == Material.AIR) {
                itemString = "their fists";
            } else {
                itemString = MobUtil.getItemName(itemStack);
            }
        }

        public String getDeathMessage() {
            String extension = " using " + ChatColor.RED + "[" + itemString + ChatColor.RED + "]"; // + extention, no longer used cause :vomit: THIS IS NOT HCF
            String slainMessage;
            PlayerData data = PlayerData.getByUuid(UUIDUtils.uuid(getDamager()));

            if(data.getDeathMessage() != null) {
                slainMessage = data.getRandomDeathMessage();
            } else {
                slainMessage = slainMessageList.get(ThreadLocalRandom.current().nextInt(slainMessageList.size()));;
            }

            return ChatColor.RED + (wrapName(getDamaged()) + " was " + slainMessage + " by " + CC.GREEN + wrapName(getDamager()));
        }
    }
}
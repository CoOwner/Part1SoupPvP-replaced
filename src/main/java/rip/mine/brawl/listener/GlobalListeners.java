package rip.mine.brawl.listener;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.pivot.player.PlayerData;
import rip.mine.pivot.player.punishment.Punishment;
import rip.mine.pivot.player.punishment.PunishmentType;
import rip.mine.pivot.rank.Rank;
import rip.mine.pivot.util.CC;

/**
 * Created by Chris
 * Date: 19/09/2020
 * Time: 21:48
 */
public class GlobalListeners implements Listener {

    /*@EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent e) {
        e.setCancelled(true);

        PlayerData profile = PlayerData.getByUuid(e.getPlayer().getUniqueId());
        if (profile == null) {
            return;
        }

        Punishment punishment = profile.getActivePunishmentByType(PunishmentType.MUTE);

        if(punishment != null) {
            e.getPlayer().sendMessage(ChatColor.RED + "You are currently muted" + (punishment.isPermanent() ? "" : " for " + punishment.getNiceDuration()) + ".");
            return;
        }*/

        /*
        Filter filter = BridgeShared.getFilterManager().isViolatingFilter(ChatColor.stripColor(e.getMessage()));

        if(filter != null && !e.getPlayer().hasPermission("basic.staff")) {
            if(filter.getFilterAction() == FilterAction.MUTE) MuteCommands.muteCmd(Bukkit.getConsoleSender(), false, profile, filter.getMuteTime(), "[FILTER] " + e.getMessage());
            FrozenXPacketHandler.sendToAll(new FilterViolationPacket(Bukkit.getServerName(), e.getPlayer().getName(), null, e.getMessage()));

            ChatPlayer chatPlayer = ChatHandler.getChatPlayer(e.getPlayer().getUniqueId());

            ChatPopulator chatPopulator = chatPlayer.getRegisteredPopulators().stream().filter(chatPopulator1 -> chatPopulator1.getChatChar() == e.getMessage().charAt(0)).findFirst().orElse(null);
            if(chatPopulator == null) chatPopulator = chatPlayer.getSelectedPopulator();

            e.getPlayer().sendMessage(chatPopulator.layout(e.getPlayer(), e.getMessage()));
            return;
        }
         */

        /*String leaderboardPrefix = KitPvPProfile.getByPlayer(e.getPlayer()).getLeaderboardPrefix(" ", "");
        Rank r = profile.getDisplayRank();
        String message = ChatColor.translateAlternateColorCodes('&', r.getPrefix() + r.getColor() + e.getPlayer().getName() + leaderboardPrefix + "§r: ") + (r.isAbove(Rank.BUILDER) ? ChatColor.translateAlternateColorCodes('&', e.getMessage()) : e.getMessage());

        for(Player o : Bukkit.getOnlinePlayers()) {
            o.sendMessage(message);
        }

        /*
        e.setMessage(r.isStaff() ? ChatColor.translateAlternateColorCodes('&', e.getMessage()) : e.getMessage());
        e.setFormat(ChatColor.translateAlternateColorCodes('&', BukkitAPI.getPrefix(e.getPlayer()) + BukkitAPI.getColor(e.getPlayer()) + e.getPlayer().getName() + BukkitAPI.getSuffix(e.getPlayer()) + leaderboardPrefix + "§r: %2$s"));

    }*/

    @EventHandler
    public void onFlow(BlockFromToEvent event) {
        int id = event.getBlock().getTypeId();
        if (id == 8 || id == 9) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPotionSplash(PotionSplashEvent event) {
        Player shooter = (Player) event.getPotion().getShooter();

        if (RegionUtil.inSpawn(shooter.getLocation())) {
            shooter.updateInventory();
            shooter.sendMessage(CC.B_RED + "Hey! " + CC.GRAY + "Sorry, but you can't use that here");
            event.setCancelled(true);
        }
    }

}

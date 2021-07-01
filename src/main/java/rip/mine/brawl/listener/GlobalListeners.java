package rip.mine.brawl.listener;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.bridge.BridgeShared;
import rip.mine.bridge.bukkit.BukkitAPI;
import rip.mine.bridge.bukkit.commands.punishment.MuteCommands;
import rip.mine.bridge.bukkit.utils.impl.packets.filter.FilterViolationPacket;
import rip.mine.bridge.shared.filter.Filter;
import rip.mine.bridge.shared.filter.FilterAction;
import rip.mine.bridge.shared.profile.Profile;
import rip.mine.bridge.shared.ranks.Rank;
import rip.mine.spartan.chat.ChatHandler;
import rip.mine.spartan.chat.ChatPlayer;
import rip.mine.spartan.chat.ChatPopulator;
import rip.mine.spartan.xpacket.FrozenXPacketHandler;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Created by Chris
 * Date: 19/09/2020
 * Time: 21:48
 */
public class GlobalListeners implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent e) {
        e.setCancelled(true);

        Profile profile = BukkitAPI.getProfile(e.getPlayer());
        if (profile == null) {
            return;
        }

        if(profile.isMuted()) {
            e.getPlayer().sendMessage(ChatColor.RED + "You are currently muted" + (profile.getMute().isPermanent() ? "" : " for " + profile.getMute().getRemainingString()) + ".");
            return;
        }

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

        String leaderboardPrefix = KitPvPProfile.getByPlayer(e.getPlayer()).getLeaderboardPrefix(" ", "");
        Rank r = BukkitAPI.getPlayerRank(e.getPlayer());
        String message = ChatColor.translateAlternateColorCodes('&', BukkitAPI.getPrefix(e.getPlayer()) + BukkitAPI.getColor(e.getPlayer()) + e.getPlayer().getName() + BukkitAPI.getSuffix(e.getPlayer()) + leaderboardPrefix + "§r: ") + (r.isStaff() ? ChatColor.translateAlternateColorCodes('&', e.getMessage()) : e.getMessage());

        for(Player o : Bukkit.getOnlinePlayers()) {
            o.sendMessage(message);
        }

        /*
        e.setMessage(r.isStaff() ? ChatColor.translateAlternateColorCodes('&', e.getMessage()) : e.getMessage());
        e.setFormat(ChatColor.translateAlternateColorCodes('&', BukkitAPI.getPrefix(e.getPlayer()) + BukkitAPI.getColor(e.getPlayer()) + e.getPlayer().getName() + BukkitAPI.getSuffix(e.getPlayer()) + leaderboardPrefix + "§r: %2$s"));
        */
    }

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
            shooter.sendMessage(ChatColor.RED + "You cannot launch debuffs from inside spawn!");
            event.setCancelled(true);
        }
    }

}

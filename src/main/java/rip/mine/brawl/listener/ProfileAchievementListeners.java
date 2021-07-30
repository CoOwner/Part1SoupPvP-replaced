package rip.mine.brawl.listener;

import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.RewardType;
import rip.mine.brawl.profile.achievement.Achievement;
import rip.mine.brawl.profile.achievement.AchievementType;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class ProfileAchievementListeners implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        KitPvPProfile profile = KitPvPProfile.getByUuid(player.getUniqueId());

        if(profile.getAchievementByType(AchievementType.JOINED_SERVER) == null) {
            addAchievement(player, profile, AchievementType.JOINED_SERVER);
        }
    }

    public void addAchievement(Player player, KitPvPProfile profile, AchievementType type) {
        player.sendMessage(" ");
        player.sendMessage(ChatColor.GOLD.toString() + ChatColor.BOLD + "ACHIEVEMENT COMPLETE!");
        player.sendMessage(ChatColor.GRAY + type.getDescription());
        player.sendMessage("");
        player.sendMessage(ChatColor.GOLD + ChatColor.BOLD.toString() + "REWARD " + ChatColor.WHITE + type.getRewardAmount() + " " + type.getReward().getName());
        player.sendMessage(" ");
        profile.addAchievement(new Achievement(type));
        if(type.getReward() == RewardType.MONEY) {
            profile.setCoins(profile.getCoins() + type.getRewardAmount());
        }
    }
}


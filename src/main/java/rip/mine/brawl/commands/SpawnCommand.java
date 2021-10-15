package rip.mine.brawl.commands;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.Material;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.spartan.command.Command;
import rip.mine.brawl.timer.utils.PlayerTimer;
import rip.mine.brawl.util.CC_SOUP;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 18/05/2020
 * Time: 19:29
 */
public class SpawnCommand {

    @Command(names = {"respawn", "spawn"}, permission = "")
    public static void spawn(Player sender) {

        if (sender.getGameMode() == GameMode.CREATIVE && sender.hasPermission("spawn.admin")) {
//            sender.sendMessage(CC_SOUP.translate("&eWarped to &dspawn&e."));
//            sender.sendMessage(CC_SOUP.translate("&eClear your active kit by using &d/clearkit&e."));
            sender.teleport(Bukkit.getWorld("world").getSpawnLocation());
            Timer.timerPlayersMap.remove(sender.getUniqueId());
        } else {

            if (PlayerTimer.isOnCooldown("pvpTag", sender)) {
                sender.sendMessage(CC_SOUP.translate("&cYou can not warp while in combat."));
                return;
            }

            if(PlayerTimer.isOnCooldown("enderpearl", sender)) {
                sender.sendMessage(CC_SOUP.translate("&cYou can not warp while under enderpearl cooldown."));
                return;
            }


            if (PlayerTimer.isOnCooldown("spawn", sender)) {
                sender.sendMessage(CC_SOUP.translate("&cYou are already awaiting a warp."));
                return;
            }

            PlayerTimer.addCooldown("spawn", sender, 5);
//            sender.sendMessage(CC_SOUP.translate("&eWarping to spawn in &d&l" + PlayerTimer.getCooldownForPlayerInt("spawn", sender) + "&d seconds&e. &eDo not move or take damage."));
            sender.sendMessage(CC_SOUP.translate("&eWarping to spawn in &d&l" + PlayerTimer.getCooldownForPlayerInt("spawn", sender) + "&d seconds&e. &eStay still and do not take damage."));
            LunarClientAPI.getInstance().sendCooldown(sender, new LCCooldown("spawn", PlayerTimer.getCooldownForPlayerInt("spawn", sender), TimeUnit.SECONDS, Material.WOOD_DOOR));
        }

        if (PlayerTimer.isOnCooldown("pvpTag", sender) && sender.getGameMode() == GameMode.CREATIVE && sender.hasPermission("spawn.admin")) {
            sender.sendMessage(CC_SOUP.translate("&4&lWARNING: &cThe abuse of this command in"));
            sender.sendMessage(CC_SOUP.translate("&ccombat will result in a demote, use it as"));
            sender.sendMessage(CC_SOUP.translate("&cyour own risk."));
        }
    }

//    @Command(names = {"setspawn"}, permission = "kitpvp.admin")
//    public void execute(Player player) {
//        Bukkit.getWorlds().get(0).setSpawnLocation(player.getLocation().getBlockX(), player.getLocation().getBlockY(), player.getLocation().getBlockZ());
//        Bukkit.getWorlds().get(0).getSpawnLocation().setPitch(player.getLocation().getPitch());
//        Bukkit.getWorlds().get(0).getSpawnLocation().setYaw(player.getLocation().getYaw());
//
//        player.sendMessage(CC.translate("&aYou have set the world spawn to your location."));
//    }
}

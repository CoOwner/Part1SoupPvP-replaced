package rip.mine.brawl.commands;

import com.lunarclient.bukkitapi.LunarClientAPI;
import com.lunarclient.bukkitapi.object.LCCooldown;
import org.bukkit.Material;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Horse;
import rip.mine.brawl.kit.timer.Timer;
import rip.mine.spartan.command.Command;
import rip.mine.brawl.timer.utils.PlayerTimer;
import rip.mine.brawl.util.CC;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Created by Chris
 * Date: 18/05/2020
 * Time: 19:29
 */
public class SpawnCommand {

    @Command(names = {"respawn", "spawn"}, permission = "")
    public static void spawn(Player sender) {


        final EnderPearl pearl = sender.getWorld().spawn(sender.getLocation(), EnderPearl.class);
        final Horse horse = sender.getWorld().spawn(sender.getLocation(), Horse.class);

        if (sender.getGameMode() == GameMode.CREATIVE && sender.hasPermission("spawn.admin")) {
            sender.sendMessage(CC.translate("&eWarped to &dspawn&e."));
            sender.sendMessage(CC.translate("&eClear your kit by using &d/clearkit&e."));
            sender.teleport(Bukkit.getWorld("world").getSpawnLocation());

            pearl.remove(); //untested
            horse.remove(); //untested


        } else {

            if (PlayerTimer.isOnCooldown("pvpTag", sender)) {
                sender.sendMessage(CC.translate("&cYou can not warp while in combat."));
                return;
            }

            if(PlayerTimer.isOnCooldown("enderpearl", sender)) {
                sender.sendMessage(CC.translate("&cYou can not warp while under enderpearl cooldown."));
                return;
            }


            if (PlayerTimer.isOnCooldown("spawn", sender)) {
                sender.sendMessage(CC.translate("&cYou are already awaiting a warp."));
                return;
            }

            PlayerTimer.addCooldown("spawn", sender, 5);
            sender.sendMessage(CC.translate("&eWarping to spawn in &d&l" + PlayerTimer.getCooldownForPlayerInt("spawn", sender) + "&d seconds&e. &eDo not move or take damage."));
            LunarClientAPI.getInstance().sendCooldown(sender, new LCCooldown("spawn", PlayerTimer.getCooldownForPlayerInt("spawn", sender), TimeUnit.SECONDS, Material.WOOD_DOOR));
        }

        if (PlayerTimer.isOnCooldown("pvpTag", sender) && sender.getGameMode() == GameMode.CREATIVE && sender.hasPermission("spawn.admin")) {
            sender.sendMessage(CC.translate("&4&lWARNING: &cThe abuse of this command in"));
            sender.sendMessage(CC.translate("&ccombat will result in a demote, use it as"));
            sender.sendMessage(CC.translate("&cyour own risk."));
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

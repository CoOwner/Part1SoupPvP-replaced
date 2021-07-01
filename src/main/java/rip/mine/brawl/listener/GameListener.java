package rip.mine.brawl.listener;

import mkremins.fanciful.FancyMessage;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.game.Game;
import rip.mine.brawl.game.GameHandler;
import rip.mine.brawl.game.events.GameJoinEvent;
import rip.mine.brawl.game.events.GameLeaveEvent;
import rip.mine.brawl.game.events.GamePreStartEvent;
import rip.mine.brawl.game.states.GamePlayerState;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class GameListener implements Listener {

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        GameHandler gameHandler = Brawl.getInstance().getGameHandler();
        if (gameHandler.getPlayers().contains(player)) {
            gameHandler.leave(player);
        }
        if (gameHandler.getRunningGame() != null && gameHandler.getRunningGame().getPlayers().containsKey(player)) {
            gameHandler.getRunningGame().quit(player);
            gameHandler.getRunningGame().eliminate(player);
        }
    }

    @EventHandler
    public void onMove(PlayerQuitEvent e) {
        Game g = Brawl.getInstance().getGameHandler().getRunningGame();
        if (g != null && g.getPlayers(GamePlayerState.ALIVE).contains(e.getPlayer())) {
            g.eliminate(e.getPlayer());
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (player.getLocation().getBlockY() <= 0) {
            GameHandler gameHandler = Brawl.getInstance().getGameHandler();
            if (gameHandler.getSpectators().contains(player)) {
                player.teleport(gameHandler.chooseEventSpawnLocation());
            }
            else if (gameHandler.getPlayers().contains(player)) {
                player.teleport(gameHandler.chooseEventSpawnLocation());
            }
        }
    }

    @EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player)event.getEntity();
            GameHandler game = Brawl.getInstance().getGameHandler();
            if (game.getPlayers().contains(player)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void gamePlayerJoin(GameJoinEvent event) {
        Game game = event.getGame();
        Player player = event.getPlayer();
        game.broadcast(String.valueOf(GameHandler.getPrefix()) + ChatColor.WHITE + player.getDisplayName() + ChatColor.YELLOW + " has joined the game." + ChatColor.GRAY + " (" + Brawl.getInstance().getGameHandler().getPlayers().size() + "/" + game.getMaxPlayers() + ")");
    }

    @EventHandler
    public void gamePlayerLeft(GameLeaveEvent event) {
        Game game = event.getGame();
        Player player = event.getPlayer();
        game.broadcast(String.valueOf(GameHandler.getPrefix()) + ChatColor.WHITE + player.getDisplayName() + ChatColor.YELLOW + " has left the game." + ChatColor.GRAY + " (" + Brawl.getInstance().getGameHandler().getPlayers().size() + "/" + game.getMaxPlayers() + ")");
    }




    @EventHandler
    public void gamePlayerLeave(GamePreStartEvent event) {
        Game game = event.getGame();
        Player player = event.getPlayer();
        FancyMessage message = new FancyMessage("").then("").color(ChatColor.GRAY);
        if (player != null) {
            Bukkit.broadcastMessage(
                    String.valueOf(GameHandler.getPrefix()) + player.getDisplayName() + ChatColor.YELLOW + " is hosting the " + ChatColor.BLUE + game.getName() + ChatColor.YELLOW + " event for a prize of " + ChatColor.GREEN + "null" + ChatColor.YELLOW + " credits. Click " + message.then("here").color(ChatColor.AQUA).suggest("/join").formattedTooltip(new FancyMessage("Click to join the " + game.getName() + "event!").color(ChatColor.YELLOW)));
        }
    }
}

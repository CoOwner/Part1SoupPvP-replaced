package rip.mine.brawl.game.types;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.game.Game;
import rip.mine.brawl.game.GameHandler;
import rip.mine.brawl.game.events.GameStartEvent;
import rip.mine.brawl.game.states.GamePlayerState;
import rip.mine.brawl.game.states.GameState;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.region.Region;
import rip.mine.brawl.util.PlayerUtil;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.spartan.util.PlayerUtils;
import rip.mine.spartan.util.TimeUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
public class FFAGame extends Game {
    
    private GameState gameState;
    private Kit kitType;
    private int i;
    
    public FFAGame() {
        super("FFA", "FFA");
    }
    
    @Override
    public void start() {
        this.gameState = GameState.STARTING;
        for (Chunk chunk : Brawl.getInstance().getRegionHandler().getRegion("event_ffa").getChunks()) {
            chunk.load();
        }
        this.kitType = Brawl.getInstance().getKitHandler().getDefault();
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            Player player = entry.getKey();
            for (Player target : this.getPlayers(GamePlayerState.ALIVE)) {
                player.showPlayer(target);
            }
            player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
            if (entry.getValue() == GamePlayerState.ALIVE) {
                this.kitType.applyKit(player);
            }
        }
        this.i = 5;
        new BukkitRunnable() {
            public void run() {
                if (i == 0) {
                    startGame();
                    this.cancel();
                }
                switch (i) {
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                    case 5: {
                        for (Map.Entry<Player, GamePlayerState> entry : getPlayers().entrySet()) {
                            entry.getKey().playSound(entry.getKey().getLocation(), Sound.NOTE_PIANO, 1.0f, 1.0f);
                        }
                        broadcast(GameHandler.getPrefix() + ChatColor.YELLOW + "Event starting in " + ChatColor.LIGHT_PURPLE + TimeUtils.formatIntoDetailedString(i) + ChatColor.YELLOW + "...");
                        break;
                    }
                }
                i = i -1;
            }
        }.runTaskTimer(Brawl.getInstance(), 20L, 20L);
    }
    
    public void startGame() {
        this.i = 0;
        this.broadcast(String.valueOf(GameHandler.getPrefix()) + ChatColor.YELLOW + "Event started.");
        this.gameState = GameState.STARTED;
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            if (entry.getValue() == GamePlayerState.LEFT) {
                continue;
            }
            for (Map.Entry<Player, GamePlayerState> entry2 : this.getPlayers().entrySet()) {
                if (entry.getValue() == GamePlayerState.LEFT) {
                    continue;
                }
                entry.getKey().showPlayer(entry2.getKey());
            }
        }
    }
    
    public boolean isWinner() {
        int players = this.getPlayers(GamePlayerState.ALIVE).size();
        return players <= 1;
    }
    
    @Override
    public void eliminate(Player player) {
        if (this.gameState != GameState.STARTED) {
            return;
        }
        if (this.getPlayers().get(player) == GamePlayerState.DEAD) {
            return;
        }
        if (this.getPlayers().get(player) == GamePlayerState.LEFT) {
            return;
        }
        this.getPlayers().put(player, GamePlayerState.DEAD);
        this.broadcast(String.valueOf(GameHandler.getPrefix()) + ChatColor.LIGHT_PURPLE + player.getName() + ChatColor.YELLOW + " has been disqualified.");
        if (this.isWinner()) {
            this.finish(this.getPlayers(GamePlayerState.ALIVE).get(0));
        }
        else {
            this.eliminated(player);
            player.teleport(this.getLocation());
        }
    }
    
    @Override
    public void finish(Player player) {
        if (this.gameState == GameState.FINISHED) {
            return;
        }
        this.gameState = GameState.FINISHED;
        if (player != null) {
            this.winner = player;
            Bukkit.broadcastMessage(GameHandler.getPrefix() + player.getDisplayName() + ChatColor.YELLOW + " has won the " + ChatColor.LIGHT_PURPLE + this.getLongName() + ChatColor.YELLOW + " event.");
        }
        else {
            Bukkit.broadcastMessage(String.valueOf(GameHandler.getPrefix()) + ChatColor.RED + "Failed to find a winner.");
        }
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            Player player2 = entry.getKey();
            if (entry.getValue() == GamePlayerState.LEFT) {
                continue;
            }
            PlayerUtil.reset(player2);
            if (!Brawl.getInstance().getGameHandler().inSpectator(player2)) {
                continue;
            }
            Brawl.getInstance().getGameHandler().removeEventSpectator(player2);
        }
        this.getPlayers().clear();
        Brawl.getInstance().getGameHandler().destroy();
    }
    
    @Override
    public String getDescription() {
        return "Everyone fights for their life, last man standing wins!";
    }
    
    @Override
    public List<String> getScoreboardEntries(Player player) {
        List<String> lines = new ArrayList<>();
        lines.add("&cEvent: &f" + this.getName());
        lines.add("&cPlayers: &f" + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getPlayers().size());
        if (this.i > 0) lines.add("&cStarting: &f" + this.i + "s");
        lines.add("&d&m");
        return lines;
    }
    
    @Override
    public Integer getMaxPlayers() {
        return 50;
    }
    
    @Override
    public Material getIcon() {
        return Material.DIAMOND_SWORD;
    }
    
    @Override
    public boolean hasPermission(Player player) {
        return player.hasPermission("command.host");
    }

    @Override
    public boolean isTeamsGame() {
        return false;
    }

    @Override
    public Integer getTeamSize() {
        return null;
    }

    @Override
    public Location getLocation() {
        Region eventSpawn = Brawl.getInstance().getRegionHandler().getRegion("event_ffa");
        double x = eventSpawn.getX1() + (eventSpawn.getX2() - eventSpawn.getX1()) * Brawl.getInstance().getRandom().nextDouble();
        double y = eventSpawn.getY1() + (eventSpawn.getY2() - eventSpawn.getY1()) * Brawl.getInstance().getRandom().nextDouble();
        double z = eventSpawn.getZ1() + (eventSpawn.getZ2() - eventSpawn.getZ1()) * Brawl.getInstance().getRandom().nextDouble();
        return new Location(eventSpawn.getWorld(), x, y, z);
    }
    
    @Override
    public void spectator(Player player) {
        player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
    }
    
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        GameHandler gameHandler = Brawl.getInstance().getGameHandler();
        Game game = gameHandler.getRunningGame();
        if (game instanceof FFAGame && this.getPlayers(GamePlayerState.ALIVE).contains(event.getPlayer()) && event.getTo().getBlock().isLiquid() && this.gameState == GameState.STARTED) {
            this.eliminate(player);
        }
    }
    
    @EventHandler
    public void onGameStart(GameStartEvent event) {
        if (!event.getGame().getName().equals(this.getName())) {
            return;
        }
        for (Player player : event.getPlayers()) {
            if (player != null) {
                PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
                this.getPlayers().put(player, GamePlayerState.ALIVE);
            }
        }
        this.start();
    }
}

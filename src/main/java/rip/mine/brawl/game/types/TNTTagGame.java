package rip.mine.brawl.game.types;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.game.Game;
import rip.mine.brawl.game.GameHandler;
import rip.mine.brawl.game.events.GameStartEvent;
import rip.mine.brawl.game.states.GamePlayerState;
import rip.mine.brawl.game.states.GameState;
import rip.mine.brawl.region.Region;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.spartan.util.PlayerUtils;
import rip.mine.spartan.util.TimeUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TNTTagGame extends Game {
    
    private GameState gameState;
    private List<Player> tagged;
    private int round;
    private List<Player> alreadyPlayed;
    private int i;
    
    public TNTTagGame() {
        super("TNTTag", "TNT Tag");
    }
    
    public void setTagged(Player player, boolean tag) {
        if (tag) {
            if (this.tagged.contains(player)) return;

            this.tagged.remove(player);
            this.broadcast(String.valueOf(GameHandler.getPrefix()) + ChatColor.LIGHT_PURPLE + player.getName() + ChatColor.YELLOW + " is no longer tagged.");
            player.getInventory().setHelmet(null);
            player.getInventory().clear();
        }
        else {
            if (!this.tagged.contains(player)) return;

            this.tagged.add(player);
            this.broadcast(String.valueOf(GameHandler.getPrefix()) + ChatColor.LIGHT_PURPLE + player.getName() + ChatColor.YELLOW + " is has been tagged.");
            player.getInventory().setHelmet(new ItemStack(Material.TNT));
            player.playSound(player.getLocation(), Sound.FIZZ, 1.0f, 1.0f);
            player.getInventory().addItem(new ItemStack(Material.TNT, 576));
        }
    }
    
    public void purgeTagged() {
    }
    
    @EventHandler
    public void onMove(PlayerQuitEvent e) {
        Game g = Brawl.getInstance().getGameHandler().getRunningGame();
        if (g instanceof TNTTagGame && g.getPlayers().containsKey(e.getPlayer())) {
            this.eliminate(e.getPlayer());
        }
    }
    
    @Override
    public void start() {
        this.gameState = GameState.STARTING;
        for (Chunk chunk : Brawl.getInstance().getRegionHandler().getRegion("event_tag").getChunks()) {
            chunk.load();
        }
        this.round = 0;
        this.alreadyPlayed = new ArrayList<>();
        for (Player spectators : Brawl.getInstance().getGameHandler().getSpectators()) {
            spectators.teleport(this.getLocation().add(0.0, 1.0, 0.0));
        }
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            Player player = entry.getKey();
            player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
        }
        Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), this::startNewRound, 60L);
    }
    
    public void startNewRound() {
        this.gameState = GameState.STARTING;
        ++this.round;
        if (this.alreadyPlayed.size() >= this.getPlayers(GamePlayerState.ALIVE).size()) {
            this.alreadyPlayed.clear();
        }
        this.i = 3;
        new BukkitRunnable() {
            public void run() {
                if (i == 0) {
                    newFight();
                    this.cancel();
                }
                switch (i) {
                    case 1:
                    case 2:
                    case 3: {
                        for (Map.Entry<Player, GamePlayerState> entry : getPlayers().entrySet()) {
                            entry.getKey().playSound(entry.getKey().getLocation(), Sound.NOTE_PIANO, 1.0f, 1.0f);
                        }
                        broadcast(String.valueOf(GameHandler.getPrefix()) + ChatColor.WHITE + "Round #" + round + ChatColor.YELLOW + " will be starting in " + ChatColor.LIGHT_PURPLE + TimeUtils.formatIntoDetailedString(i) + ChatColor.YELLOW + ".");
                        break;
                    }
                }
                i = i - 1;
            }
        }.runTaskTimer(Brawl.getInstance(), 20L, 20L);
    }
    
    public void newFight() {
        this.gameState = GameState.STARTED;
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            entry.getKey().playSound(entry.getKey().getLocation(), Sound.NOTE_PIANO, 1.0f, 20.0f);
        }


    }
    
    public boolean isWinner() {
        int players = this.getPlayers(GamePlayerState.ALIVE).size();
        return players <= 1;
    }
    
    @Override
    public void eliminate(Player player) {
        if (this.getPlayers(GamePlayerState.DEAD).contains(player)) {
            return;
        }
        if (this.gameState == GameState.ENDED) {
            return;
        }
        this.getPlayers().put(player, GamePlayerState.DEAD);
    }
    
    @Override
    public void finish(Player player) {
        if (this.gameState == GameState.FINISHED) {
            return;
        }
        this.gameState = GameState.FINISHED;
        if (player != null) {
            this.winner = player;
            Bukkit.broadcastMessage(GameHandler.getPrefix() + player.getName() + ChatColor.YELLOW + " has won the event.");
        }
        else {
            Bukkit.broadcastMessage(String.valueOf(GameHandler.getPrefix()) + ChatColor.RED + "Failed to find a winner.");
        }
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            Player player2 = entry.getKey();
            if (Brawl.getInstance().getGameHandler().inSpectator(player2)) {
                Brawl.getInstance().getGameHandler().removeEventSpectator(player2);
            }
        }
        this.getPlayers().clear();
        this.alreadyPlayed.clear();
        Brawl.getInstance().getGameHandler().destroy();
    }
    
    @EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player)event.getEntity();
            Game game = Brawl.getInstance().getGameHandler().getRunningGame();
            if (game instanceof TNTTagGame) {

            }
        }
    }
    
    @Override
    public List<String> getScoreboardEntries(Player player) {
        List<String> lines = new ArrayList<>();
        lines.add("&cEvent: &f" + this.getName());
        lines.add("&cPlayers: &f" + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getPlayers().size());
        lines.add("&cRound: &f" + this.round + ((this.i >= 0) ? (" (" + this.i + "s)") : ""));
        return lines;
    }
    
    @Override
    public Integer getMaxPlayers() {
        return 50;
    }

    @EventHandler
    public void onGameStart(GameStartEvent event) {
        if (event.getGame().getName() != this.getName()) {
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
    
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        GameHandler gameHandler = Brawl.getInstance().getGameHandler();
        Game game = gameHandler.getRunningGame();
        if (game != null && this.getPlayers().containsKey(event.getPlayer()) && event.getTo().getBlock().isLiquid() && this.gameState != GameState.ENDED) {
            this.eliminate(player);
        }
    }
    
    @Override
    public String getDescription() {
        return "hit man u are boom lol";
    }
    
    @Override
    public Material getIcon() {
        return Material.TNT;
    }
    
    @Override
    public void spectator(Player player) {
        player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
    }
    
    @Override
    public boolean hasPermission(Player player) {
        return player.hasPermission("event.host");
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
        Region eventSpawn = Brawl.getInstance().getRegionHandler().getRegion("event_tag");
        double x = eventSpawn.getX1() + (eventSpawn.getX2() - eventSpawn.getX1()) * Brawl.getInstance().getRandom().nextDouble();
        double y = eventSpawn.getY1() + (eventSpawn.getY2() - eventSpawn.getY1()) * Brawl.getInstance().getRandom().nextDouble();
        double z = eventSpawn.getZ1() + (eventSpawn.getZ2() - eventSpawn.getZ1()) * Brawl.getInstance().getRandom().nextDouble();
        return new Location(eventSpawn.getWorld(), x, y, z);
    }
    
}

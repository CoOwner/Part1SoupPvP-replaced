package rip.mine.brawl.game.types;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.game.Game;
import rip.mine.brawl.game.GameHandler;
import rip.mine.brawl.game.events.GameStartEvent;
import rip.mine.brawl.game.map.GameMap;
import rip.mine.brawl.game.map.GameMapHandler;
import rip.mine.brawl.game.states.GamePlayerState;
import rip.mine.brawl.game.states.GameState;
import rip.mine.brawl.region.Region;
import rip.mine.brawl.region.Tag;
import rip.mine.brawl.util.PlayerUtil;
import org.apache.commons.lang.WordUtils;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.spartan.util.PlayerUtils;
import rip.mine.spartan.util.TimeUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SumoGame extends Game
{
    private GameState gameState;
    private Player player1;
    private Player player2;
    private int round;
    private List<Player> alreadyPlayed;
    private int i;
    
    public SumoGame() {
        super("Sumo", "Sumo");
    }
    
    @Override
    public void start() {
        this.gameState = GameState.STARTING;
        for (Chunk chunk : Brawl.getInstance().getRegionHandler().getRegion("event_sumo").getChunks()) {
            chunk.load();
        }
        this.round = 0;
        this.alreadyPlayed = new ArrayList<Player>();
        for (Player spectators : Brawl.getInstance().getGameHandler().getSpectators()) {
            spectators.teleport(this.getLocation().add(0.0, 1.0, 0.0));
        }
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            Player player = entry.getKey();
            player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
        }
        Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), this::startNewRound, 60L);
    }
    
    @Deprecated
    public Region mapSelector() {
        List<Region> regionList = Brawl.getInstance().getRegionHandler().getRegionsByNameAndTag("sumo_", Tag.EVENT);
        Region region = regionList.get(Brawl.getInstance().getRandom().nextInt(regionList.size()));
        if (region == null) {
            this.broadcast("Failed to find map.");
            this.finish(null);
            return null;
        }
        this.broadcast(GameHandler.prefix + "The map selected is " + ChatColor.LIGHT_PURPLE + WordUtils.capitalizeFully(region.getName()) + ChatColor.YELLOW + ".");
        return region;
    }
    
    public void startNewRound() {
        this.gameState = GameState.STARTING;
        ++this.round;
        int already = 0;
        int playing = 0;
        for (Player player : this.getPlayers(GamePlayerState.ALIVE)) {
            if (player == null) {
                continue;
            }
            if (player == null) {
                continue;
            }
            if (this.alreadyPlayed.contains(player)) {
                ++already;
            }
            ++playing;
        }
        if (playing <= already) {
            this.alreadyPlayed.clear();
        }
        this.i = 3;
        Player gay1 = null;
        Player gay2 = null;
        for (Player player2 : this.getPlayers(GamePlayerState.ALIVE)) {
            if (player2 == null) {
                continue;
            }
            if (this.alreadyPlayed.contains(player2)) {
                continue;
            }
            if (this.player1 == player2) {
                continue;
            }
            if (gay1 == player2) {
                continue;
            }
            gay2 = player2;
            break;
        }
        for (Player player2 : this.getPlayers(GamePlayerState.ALIVE)) {
            if (player2 == null) {
                continue;
            }
            if (this.alreadyPlayed.contains(player2)) {
                continue;
            }
            if (this.player2 == player2) {
                continue;
            }
            if (gay2 == player2) {
                continue;
            }
            gay1 = player2;
            break;
        }
        if (gay2 == null) {
            this.alreadyPlayed.clear();
            for (Player player2 : this.getPlayers(GamePlayerState.ALIVE)) {
                if (player2 == null) {
                    continue;
                }
                if (this.alreadyPlayed.contains(player2)) {
                    continue;
                }
                if (this.player1 == player2) {
                    continue;
                }
                if (gay1 == player2) {
                    continue;
                }
                gay2 = player2;
                break;
            }
        }
        if (gay1 == null) {
            this.alreadyPlayed.clear();
            for (Player player2 : this.getPlayers(GamePlayerState.ALIVE)) {
                if (player2 == null) {
                    continue;
                }
                if (this.alreadyPlayed.contains(player2)) {
                    continue;
                }
                if (this.player2 == player2) {
                    continue;
                }
                if (gay2 == player2) {
                    continue;
                }
                gay1 = player2;
                break;
            }
        }
        this.player2 = gay2;
        this.player1 = gay1;
        if (playing == 2) {
            for (Player player2 : this.getPlayers(GamePlayerState.ALIVE)) {
                if (this.player2 == player2) {
                    continue;
                }
                this.player1 = player2;
            }
            for (Player player2 : this.getPlayers(GamePlayerState.ALIVE)) {
                if (this.player1 == player2) {
                    continue;
                }
                this.player2 = player2;
            }
        }
        this.player1.sendMessage(String.valueOf(ChatColor.YELLOW.toString()) + ChatColor.BOLD + "Opponent Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.LIGHT_PURPLE + this.player2.getName());
        this.player2.sendMessage(String.valueOf(ChatColor.YELLOW.toString()) + ChatColor.BOLD + "Opponent Found! " + ChatColor.YELLOW + "Opponent: " + ChatColor.LIGHT_PURPLE + this.player1.getName());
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
                            if (entry.getValue() == GamePlayerState.LEFT) {
                                continue;
                            }
                            entry.getKey().playSound(entry.getKey().getLocation(), Sound.NOTE_PIANO, 1.0f, 1.0f);
                        }
                        broadcast(GameHandler.getPrefix() + ChatColor.WHITE + "Round #" + round + ChatColor.YELLOW + " will be starting in " + ChatColor.LIGHT_PURPLE + TimeUtils.formatIntoDetailedString(i) + ChatColor.YELLOW + ".");
                        break;
                    }
                }
                i = i - 1;
            }
        }.runTaskTimerAsynchronously(Brawl.getInstance(), 20L, 20L);
    }
    
    public void newFight() {
        this.gameState = GameState.STARTED;
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            if (entry.getValue() == GamePlayerState.LEFT) {
                continue;
            }
            entry.getKey().showPlayer(this.player1);
            entry.getKey().showPlayer(this.player2);
            entry.getKey().playSound(entry.getKey().getLocation(), Sound.NOTE_PIANO, 1.0f, 20.0f);
        }

        GameMapHandler gm = Brawl.getInstance().getGameHandler().getMapHandler();
        GameMap map = gm.getGameMap(this.getName().toUpperCase());

        Location loc1 = map.getLocations().get(0);
        Location loc2 = map.getLocations().get(1);

        this.player1.teleport(loc1 == null ? this.getLocation() : loc1);
        this.player2.teleport(loc2 == null ? this.getLocation() : loc2);
        this.broadcast(GameHandler.getPrefix() + ChatColor.YELLOW + this.player1.getDisplayName() + ChatColor.YELLOW + " vs " +  this.player2.getDisplayName());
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
        if (this.player1 == player || this.player2 == player) {
            this.gameState = GameState.ENDED;
            this.broadcast(GameHandler.getPrefix() + player.getDisplayName() + ChatColor.YELLOW + " has been eliminated.");
            this.alreadyPlayed.add(this.getOpposite(player));
            this.alreadyPlayed.add(player);
        }
        if (this.isWinner()) {
            this.finish(this.getPlayers(GamePlayerState.ALIVE).get(0));
        }
        else if (this.player1 == player || this.player2 == player) {
            this.getOpposite(player).teleport(Brawl.getInstance().getRegionHandler().getRegion("event_sumo").getLowerCorner());
            this.eliminated(player);
            player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
            this.startNewRound();
        }
        else {
            PlayerUtil.reset(player);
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
            Bukkit.broadcastMessage(GameHandler.getPrefix() + player.getDisplayName() + ChatColor.YELLOW + " has won the " + ChatColor.LIGHT_PURPLE + this.getLongName() + ChatColor.YELLOW + " event!");
        }
        else {
            Bukkit.broadcastMessage(GameHandler.getPrefix() + ChatColor.RED + "Failed to find a winner.");
        }
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            Player player2 = entry.getKey();
            if (entry.getValue() == GamePlayerState.LEFT) {
                continue;
            }
            if (!Brawl.getInstance().getGameHandler().inSpectator(player2)) {
                continue;
            }
            Brawl.getInstance().getGameHandler().removeEventSpectator(player2);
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
            if (game instanceof SumoGame && (game.getPlayers(GamePlayerState.ALIVE).contains(player) || game.getPlayers(GamePlayerState.DEAD).contains(player))) {
                if (this.player1 == player || this.player2 == player) {
                    if (this.gameState == GameState.STARTING) {
                        event.setCancelled(true);
                        return;
                    }
                    event.setDamage(0.0);
                }
                else {
                    event.setCancelled(true);
                }
            }
        }
    }
    
    @Override
    public List<String> getScoreboardEntries(Player player) {
        List<String> lines = new ArrayList<>();
        lines.add("&cEvent: &f" + this.getName());
        lines.add("&cPlayers: &f" + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getPlayers().size());
        lines.add("&cRound: &f" + this.round + ((this.i >= 0) ? (" (" + this.i + "s)") : ""));
        if (this.gameState == GameState.STARTED) {
            lines.add(ChatColor.LIGHT_PURPLE + this.player1.getName() + ChatColor.WHITE + " vs " + ChatColor.LIGHT_PURPLE + this.player2.getName());
        }
        else {
            lines.add(ChatColor.LIGHT_PURPLE.toString() + "Waiting...");
        }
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
        if (game != null && game instanceof SumoGame && (game.getPlayers(GamePlayerState.ALIVE).contains(player) || game.getPlayers(GamePlayerState.DEAD).contains(player)) && event.getTo().getBlock().isLiquid() && this.gameState != GameState.ENDED) {
            this.eliminate(player);
        }
    }
    
    public Player getOpposite(Player player) {
        if (player.equals(this.player1)) {
            return this.player2;
        }
        return this.player1;
    }
    
    @Override
    public String getDescription() {
        return "Fight players on a platform. Last man standing wins.";
    }

    @Override
    public Material getIcon() {
        return Material.LEASH;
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
    public void spectator(Player player) {
        player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
        this.getPlayers().put(player, GamePlayerState.SPECTATING);
    }
    
    
    @Override
    public Location getLocation() {
        Region eventSpawn = Brawl.getInstance().getRegionHandler().getRegion("event_sumo");
        double x = eventSpawn.getX1() + (eventSpawn.getX2() - eventSpawn.getX1()) * Brawl.getInstance().getRandom().nextDouble();
        double y = eventSpawn.getY1() + (eventSpawn.getY2() - eventSpawn.getY1()) * Brawl.getInstance().getRandom().nextDouble();
        double z = eventSpawn.getZ1() + (eventSpawn.getZ2() - eventSpawn.getZ1()) * Brawl.getInstance().getRandom().nextDouble();
        return new Location(eventSpawn.getWorld(), x, y, z);
    }
    
    static /* synthetic */ void access$2(SumoGame sumoGame, int i) {
        sumoGame.i = i;
    }
}

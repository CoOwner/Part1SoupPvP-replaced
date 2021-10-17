package rip.mine.brawl.game.types;

import com.google.common.collect.Lists;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.game.Game;
import rip.mine.brawl.game.GameHandler;
import rip.mine.brawl.game.events.GameStartEvent;
import rip.mine.brawl.game.map.GameMap;
import rip.mine.brawl.game.map.GameMapHandler;
import rip.mine.brawl.game.states.GamePlayerState;
import rip.mine.brawl.game.states.GameState;
import rip.mine.brawl.game.team.GameTeam;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.region.Region;
import rip.mine.brawl.util.PlayerUtil;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.spartan.util.PlayerUtils;
import rip.mine.spartan.util.TimeUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SumoDuoGame extends Game {
    
    private GameState gameState;
    private List<GameTeam> teams;
    private int round;
    private GameTeam team1;
    private GameTeam team2;
    private List<GameTeam> alreadyPlayed;
    private int i;
    
    public SumoDuoGame() {
        super("SumoDuos", "Sumo Duos");
    }
    
    @Override
    public void start() {
        this.gameState = GameState.STARTING;
        this.alreadyPlayed = new ArrayList<>();
        this.teams = new ArrayList<>();
        this.round = 1;
        this.teams.addAll(Brawl.getInstance().getGameHandler().getTeams());
        this.createGameTeams();
        for (final Player spectators : Brawl.getInstance().getGameHandler().getSpectators()) {
            spectators.teleport(this.getLocation().add(0.0, 1.0, 0.0));
        }
        for (final Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            final Player player = entry.getKey();
            player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
        }
        for (final GameTeam team : this.teams) {
            team.sendMessage(ChatColor.YELLOW + "Your team is " + ChatColor.LIGHT_PURPLE + team.formatTeam() + ChatColor.YELLOW + ".");
        }
        Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), this::startNewRound, 60L);
    }
    
    public void shuffle(final List<GameTeam> myList) {
        for (int n = myList.size(), i = 0; i < n; ++i) {
            final int randIdx = (int) (Math.random() * n);
            this.swap(myList, i, randIdx);
        }
    }
    
    private void swap(final List<GameTeam> list, final int idx1, final int idx2) {
        if (idx1 != idx2) {
            final GameTeam tmp = list.get(idx1);
            list.set(idx1, list.get(idx2));
            list.set(idx2, tmp);
        }
    }
    
    @Deprecated
    public void createGameTeams() {
        int teamId = 0;
        final List<List<Player>> teams = (List<List<Player>>)Lists.partition((List)this.getPlayersNoGameTeam(GamePlayerState.ALIVE), 2);
        for (final List<Player> teams2 : teams) {
            ++teamId;
            final GameTeam team = GameTeam.registerTeam(teams2, "#" + teamId);
            this.teams.add(team);
        }
    }
    
    public List<Player> getPlayersNoGameTeam(final GamePlayerState state) {
        final List<Player> players2 = new ArrayList<>();
        for (final Map.Entry<Player, GamePlayerState> entry : this.players.entrySet()) {
            if (entry.getValue() == state && this.getByPlayer(entry.getKey()) == null) {
                players2.add(entry.getKey());
            }
        }
        this.shuffle2(players2);
        return players2;
    }
    
    public List<GameTeam> getAliveGameTeams() {
        final List<GameTeam> aliveGameTeams = new ArrayList<>();
        for (final GameTeam team : this.teams) {
            if (!team.getPlayers(GamePlayerState.ALIVE).isEmpty()) {
                aliveGameTeams.add(team);
            }
        }
        this.shuffle(aliveGameTeams);
        return aliveGameTeams;
    }
    
    public List<GameTeam> getDeadGameTeams() {
        final List<GameTeam> deadGameTeams = new ArrayList<>();
        for (final GameTeam team : this.teams) {
            if (team.isEliminated()) {
                deadGameTeams.add(team);
            }
        }
        this.shuffle(deadGameTeams);
        return deadGameTeams;
    }
    
    public GameTeam getByPlayer(final Player player) {
        for (final GameTeam team : this.teams) {
            if (team.getPlayers().containsKey(player)) {
                return team;
            }
        }
        return null;
    }
    
    public void startNewRound() {
        if (this.gameState != GameState.STARTING) {
            this.gameState = GameState.STARTING;
            ++this.round;
        }
        int already = 0;
        int playing = 0;
        for (final GameTeam team : this.getAliveGameTeams()) {
            if (this.alreadyPlayed.contains(team)) {
                ++already;
            }
            ++playing;
        }
        if (playing <= already) {
            this.alreadyPlayed.clear();
        }
        this.i = 3;
        GameTeam team1L = null;
        GameTeam team2L = null;
        for (final GameTeam team2 : this.getAliveGameTeams()) {
            if (this.alreadyPlayed.contains(team2)) {
                continue;
            }
            if (this.team1 == team2) {
                continue;
            }
            if (team1L == team2) {
                continue;
            }
            team2L = team2;
            break;
        }
        for (final GameTeam team2 : this.getAliveGameTeams()) {
            if (this.alreadyPlayed.contains(team2)) {
                continue;
            }
            if (this.team2 == team2) {
                continue;
            }
            if (team2L == team2) {
                continue;
            }
            team1L = team2;
            break;
        }
        if (team2L == null) {
            this.alreadyPlayed.clear();
            for (final GameTeam team2 : this.getAliveGameTeams()) {
                if (this.alreadyPlayed.contains(team2)) {
                    continue;
                }
                if (this.team1 == team2) {
                    continue;
                }
                if (team1L == team2) {
                    continue;
                }
                team2L = team2;
                break;
            }
        }
        if (team1L == null) {
            this.alreadyPlayed.clear();
            for (final GameTeam team2 : this.getAliveGameTeams()) {
                if (this.alreadyPlayed.contains(team2)) {
                    continue;
                }
                if (this.team2 == team2) {
                    continue;
                }
                if (team2L == team2) {
                    continue;
                }
                team1L = team2;
                break;
            }
        }
        this.team1 = team1L;
        this.team2 = team2L;
        if (playing == 2) {
            for (final GameTeam team2 : this.getAliveGameTeams()) {
                if (this.team2 == team2) {
                    continue;
                }
                this.team1 = team2;
            }
            for (final GameTeam team2 : this.getAliveGameTeams()) {
                if (this.team1 == team2) {
                    continue;
                }
                this.team2 = team2;
            }
        }
        this.team1.sendMessage(String.valueOf(ChatColor.YELLOW.toString()) + ChatColor.BOLD + "GameTeam Found! " + ChatColor.YELLOW + "Opponent(s): " + ChatColor.LIGHT_PURPLE + this.team2.formatTeam());
        this.team2.sendMessage(String.valueOf(ChatColor.YELLOW.toString()) + ChatColor.BOLD + "GameTeam Found! " + ChatColor.YELLOW + "Opponent(s): " + ChatColor.LIGHT_PURPLE + this.team1.formatTeam());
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
                        for (final Map.Entry<Player, GamePlayerState> entry : getPlayers().entrySet()) {
                            if (entry.getValue() == GamePlayerState.LEFT) {
                                continue;
                            }
                            entry.getKey().playSound(entry.getKey().getLocation(), Sound.NOTE_PIANO, 1.0f, 1.0f);
                        }
                        broadcast(String.valueOf(GameHandler.getPrefix()) + ChatColor.WHITE + "Round #" + round + ChatColor.YELLOW + " will be starting in " + ChatColor.LIGHT_PURPLE + TimeUtils.formatIntoDetailedString(i) + ChatColor.YELLOW + ".");
                        break;
                    }
                }
                i = i - 1;
            }
        }.runTaskTimerAsynchronously(Brawl.getInstance(), 20L, 20L);
    }
    
    public void newFight() {
        this.gameState = GameState.STARTED;
        for (final GameTeam team : this.teams) {
            for (final Map.Entry<Player, GamePlayerState> entry : team.getPlayers().entrySet()) {
                if (entry.getValue() == GamePlayerState.LEFT) {
                    continue;
                }
                entry.getKey().playSound(entry.getKey().getLocation(), Sound.NOTE_PIANO, 1.0f, 20.0f);
                for (final Player player : this.team1.getPlayers().keySet()) {
                    entry.getKey().showPlayer(player);
                }
                for (final Player player : this.team2.getPlayers().keySet()) {
                    entry.getKey().showPlayer(player);
                }
            }
        }

        GameMapHandler gm = Brawl.getInstance().getGameHandler().getMapHandler();
        GameMap map = gm.getGameMap(this.getName().toUpperCase());

        Location loc1 = map.getLocations().get(0);
        Location loc2 = map.getLocations().get(1);

        //final Location loc1 = Brawl.getInstance().getArenaHandler().getArena("Sumo").getFirstTeamLocation();
        //final Location loc2 = Brawl.getInstance().getArenaHandler().getArena("Sumo").getSecondTeamLocation();
        for (final Player p1 : this.team1.getPlayers().keySet()) {
            if (this.team1.getPlayers().get(p1) == GamePlayerState.LEFT) {
                continue;
            }
            this.team1.getPlayers().put(p1, GamePlayerState.ALIVE);
        }
        for (final Player p1 : this.team2.getPlayers().keySet()) {
            if (this.team1.getPlayers().get(p1) == GamePlayerState.LEFT) {
                continue;
            }
            this.team2.getPlayers().put(p1, GamePlayerState.ALIVE);
        }

        this.team1.teleport(loc1 == null ? this.getLocation() : loc1);
        this.team2.teleport(loc2 == null ? this.getLocation() : loc2);

        //this.team1.teleport(loc1);
        //this.team2.teleport(loc2);
        this.broadcast(String.valueOf(GameHandler.getPrefix()) + ChatColor.LIGHT_PURPLE + this.team1.formatTeam() + ChatColor.YELLOW + " vs " + ChatColor.LIGHT_PURPLE + this.team2.formatTeam());
    }
    
    public boolean isWinner() {
        final int players = this.getAliveGameTeams().size();
        return players <= 1;
    }
    
    @Override
    public void eliminate(final Player player) {
        final GameTeam team = this.getByPlayer(player);
        if (team.getPlayers().get(player) == GamePlayerState.DEAD) {
            return;
        }
        if (team.getPlayers().get(player) == GamePlayerState.LEFT) {
            return;
        }
        if (this.gameState == GameState.ENDED) {
            return;
        }
        if (team.isEliminated()) {
            return;
        }
        team.getPlayers().put(player, GamePlayerState.DEAD);
        if (this.team1 == team || this.team2 == team) {
            if (team.isEliminated()) {
                this.gameState = GameState.ENDED;
                this.broadcast(String.valueOf(GameHandler.getPrefix()) + ChatColor.LIGHT_PURPLE + team.formatTeam() + ChatColor.YELLOW + ((team.getPlayers(GamePlayerState.ALIVE).size() + team.getPlayers(GamePlayerState.DEAD).size() >= 2) ? " have" : " has") + " been eliminated.");
            }
            this.alreadyPlayed.add(this.getOpposite(team));
            this.alreadyPlayed.add(team);
        }
        if (this.isWinner()) {
            this.teamFinish(this.getAliveGameTeams().get(0));
            return;
        }
        if (this.team1 == team || this.team2 == team) {
            if (team.isEliminated()) {
                for (final Player p : team.getPlayers().keySet()) {
                    this.eliminated(p);
                }
                this.team1.teleport(Brawl.getInstance().getRegionHandler().getRegion("event_sumo").getLowerCorner());
                this.team2.teleport(Brawl.getInstance().getRegionHandler().getRegion("event_sumo").getLowerCorner());
                for (final Player p : this.getOpposite(team).getPlayers().keySet()) {
                    this.getOpposite(team).getPlayers().put(p, GamePlayerState.ALIVE);
                }
                for (final Player p : team.getPlayers().keySet()) {
                    team.getPlayers().put(p, GamePlayerState.DEAD);
                }
                this.startNewRound();
            }
            player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
        }
        else {
            PlayerUtil.reset(player);
        }
    }
    
    public void teamFinish(final GameTeam team) {
        if (this.gameState == GameState.FINISHED) {
            return;
        }
        this.gameState = GameState.FINISHED;
        if (team != null) {
            for (final Player player : team.getPlayers().keySet()) {
                final KitPvPProfile profile = KitPvPProfile.getByUuid(player.getUniqueId());
                profile.setEventWins(profile.getEventWins() + 1);
            }
            Bukkit.broadcastMessage(GameHandler.getPrefix() + team.formatColorTeam() + ChatColor.YELLOW + ChatColor.YELLOW + ((team.getPlayers(GamePlayerState.ALIVE).size() + team.getPlayers(GamePlayerState.DEAD).size() >= 2) ? " have" : " has") + " won the " + ChatColor.LIGHT_PURPLE + this.getLongName() + ChatColor.YELLOW + " event.");
        }
        else {
            Bukkit.broadcastMessage(String.valueOf(GameHandler.getPrefix()) + ChatColor.RED + "Failed to find a winner.");
        }
        for (final Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            final Player player2 = entry.getKey();
            if (entry.getValue() == GamePlayerState.LEFT) {
                continue;
            }
            
            if (!Brawl.getInstance().getGameHandler().inSpectator(player2)) {
                continue;
            }
            Brawl.getInstance().getGameHandler().removeEventSpectator(player2);
        }
        this.teams.clear();
        this.getPlayers().clear();
        this.alreadyPlayed.clear();
        Brawl.getInstance().getGameHandler().destroy();
    }
    
    @Override
    public void finish(final Player player) {
        if (this.gameState == GameState.FINISHED) {
            return;
        }
        this.gameState = GameState.FINISHED;
        if (player != null) {
            this.winner = player;
            Bukkit.broadcastMessage(GameHandler.getPrefix() + player.getName() + ChatColor.YELLOW + " has won the " + ChatColor.LIGHT_PURPLE + this.getLongName() + ChatColor.YELLOW + " event.");
        }
        else {
            Bukkit.broadcastMessage(String.valueOf(GameHandler.getPrefix()) + ChatColor.RED + "Failed to find a winner.");
        }
        for (final Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            final Player player2 = entry.getKey();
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
    public void onPlayerDamage(final EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            final Game game = Brawl.getInstance().getGameHandler().getRunningGame();
            if (game instanceof SumoDuoGame) {
                final Player damaged = (Player)event.getEntity();
                Player damager;
                if (event.getDamager() instanceof Player) {
                    damager = (Player)event.getDamager();
                }
                else {
                    if (!(event.getDamager() instanceof Projectile)) {
                        return;
                    }
                    final Projectile projectile = (Projectile)event.getDamager();
                    if (!(projectile.getShooter() instanceof Player)) {
                        return;
                    }
                    damager = (Player)projectile.getShooter();
                }
                if (damager == damaged) {
                    return;
                }
                final GameTeam damagedGameTeam = this.getByPlayer(damaged);
                final GameTeam damagerGameTeam = this.getByPlayer(damager);
                if (damagedGameTeam == null || damagerGameTeam == null) {
                    return;
                }
                if (damagedGameTeam.getPlayers().get(damaged) != GamePlayerState.ALIVE) {
                    if (damagedGameTeam.getPlayers().get(damaged) == GamePlayerState.LEFT) {
                        return;
                    }
                    event.setCancelled(true);
                    return;
                }
                else if (damagedGameTeam == damagerGameTeam) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
        if (event.getEntity() instanceof Player) {
            final Player player = (Player)event.getEntity();
            final Game game2 = Brawl.getInstance().getGameHandler().getRunningGame();
            if (game2 instanceof SumoDuoGame && (game2.getPlayers(GamePlayerState.ALIVE).contains(player) || game2.getPlayers(GamePlayerState.DEAD).contains(player))) {
                if (this.team1 == this.getByPlayer(player) || this.team2 == this.getByPlayer(player)) {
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
    public List<String> getScoreboardEntries(final Player player) {
        final List<String> lines = new ArrayList<>();
        if (this.gameState == GameState.STARTED) {
            lines.add(ChatColor.LIGHT_PURPLE.toString() + ChatColor.BOLD + "Team #1" + ChatColor.GRAY + " (" + this.team1.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.team1.getPlayers().size() + ")");
            for (final Map.Entry<Player, GamePlayerState> entry : this.team1.getPlayers().entrySet()) {
                final Player p = entry.getKey();
                String displayName = p.getDisplayName() + ((entry.getValue() != GamePlayerState.ALIVE) ? (String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH) : "");
                boolean dead = false;
                if (entry.getValue() != GamePlayerState.ALIVE) {
                    displayName = String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + ChatColor.stripColor(displayName);
                    dead = true;
                }
            }
            lines.add(ChatColor.DARK_PURPLE.toString() + ChatColor.GOLD);
            lines.add(ChatColor.LIGHT_PURPLE.toString() + ChatColor.BOLD + "Team #2" + ChatColor.GRAY + " (" + this.team2.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.team2.getPlayers().size() + ")");
            for (final Map.Entry<Player, GamePlayerState> entry : this.team2.getPlayers().entrySet()) {
                final Player p = entry.getKey();
                String displayName = p.getDisplayName();
                boolean dead = false;
                if (entry.getValue() != GamePlayerState.ALIVE) {
                    displayName = String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + ChatColor.stripColor(displayName);
                    dead = true;
                }
            }
        }
        else {
            lines.add("&cEvent: &f" + this.getName());
            lines.add("&cPlayers: &f" + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getPlayers().size());
            lines.add("&cRound: &f" + this.round + ((this.i >= 0) ? (" (" + this.i + "s)") : ""));
            lines.add("&b&o");
            lines.add(ChatColor.LIGHT_PURPLE.toString() +"Waiting...");
        }
        return lines;
    }
    
    @Override
    public Integer getMaxPlayers() {
        return 50;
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


    @EventHandler
    public void onGameStart(final GameStartEvent event) {
        if (!event.getGame().getName().equals(this.getName())) {
            return;
        }
        for (final Player player : event.getPlayers()) {
            if (player != null) {
                PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
                this.getPlayers().put(player, GamePlayerState.ALIVE);
            }
        }
        this.start();
    }
    
    @EventHandler
    public void onMove(final PlayerMoveEvent event) {
        final Player player = event.getPlayer();
        final GameHandler gameHandler = Brawl.getInstance().getGameHandler();
        final Game game = gameHandler.getRunningGame();
        if (game instanceof SumoDuoGame) {
            final GameTeam team = this.getByPlayer(player);
            if (team == null) {
                return;
            }
            if (team.isEliminated()) {
                return;
            }
            if (this.gameState == GameState.ENDED) {
                return;
            }
            if (event.getTo().getBlock().isLiquid()) {
                this.eliminate(player);
            }
        }
    }
    
    public GameTeam getOpposite(final GameTeam team) {
        if(team1 == team) return team2;
        else return team1;
    }
    
    @Override
    public String getDescription() {
        return "Fight players on a platform. Last man standing wins.";
    }
    
    
    @Override
    public void spectator(final Player player) {
        player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
        this.getPlayers().put(player, GamePlayerState.SPECTATING);
    }
    
    @Override
    public Location getLocation() {
        final Region eventSpawn = Brawl.getInstance().getRegionHandler().getRegion("event_sumo");
        final double x = eventSpawn.getX1() + (eventSpawn.getX2() - eventSpawn.getX1()) * Brawl.getInstance().getRandom().nextDouble();
        final double y = eventSpawn.getY1() + (eventSpawn.getY2() - eventSpawn.getY1()) * Brawl.getInstance().getRandom().nextDouble();
        final double z = eventSpawn.getZ1() + (eventSpawn.getZ2() - eventSpawn.getZ1()) * Brawl.getInstance().getRandom().nextDouble();
        return new Location(eventSpawn.getWorld(), x, y, z);
    }
    
    public List<GameTeam> getGameTeams() {
        return this.teams;
    }
    
    public GameTeam getGameTeam1() {
        return this.team1;
    }
    
    public GameTeam getGameTeam2() {
        return this.team2;
    }
    
}

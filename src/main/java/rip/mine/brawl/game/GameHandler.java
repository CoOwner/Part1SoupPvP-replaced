package rip.mine.brawl.game;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.game.events.GameEndEvent;
import rip.mine.brawl.game.events.GamePreStartEvent;
import rip.mine.brawl.game.events.GameStartEvent;
import rip.mine.brawl.game.map.GameMapHandler;
import rip.mine.brawl.game.states.GamePlayerState;
import rip.mine.brawl.game.team.GamePlayerInvite;
import rip.mine.brawl.game.team.GameTeam;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.region.Region;
import rip.mine.brawl.region.Tag;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.PlayerUtil;
import lombok.Data;
import lombok.Getter;
import mkremins.fanciful.FancyMessage;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.pivot.PivotConstants;
import rip.mine.pivot.util.CC;
import rip.mine.pivot.util.StringUtil;
import rip.mine.spartan.util.ClassUtils;
import rip.mine.spartan.util.ItemBuilder;
import rip.mine.spartan.util.PlayerUtils;
import rip.mine.spartan.util.TimeUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Data
public class GameHandler {

    @Getter public static String prefix = CC.B_AQUA + "Event " + CC.D_GRAY +  PivotConstants.SPLITTER + ' ' + ChatColor.RESET;

    private Game runningGame, upcomingGame;
    private GameMapHandler mapHandler;
    private Player host;

    private HashMap<Game, Long> cooldown;
    
    private List<Game> games;
    private List<Player> players, spectators;
    private List<GameTeam> teams;
    private Set<GamePlayerInvite> invites;

    private int startTime;

    public GameHandler() {
        games = new ArrayList<>();
        players = new ArrayList<>();
        spectators = new ArrayList<>();
        cooldown = new HashMap<>();
        invites = new HashSet<GamePlayerInvite>();
        teams = new ArrayList<>();
        runningGame = null;
        mapHandler = new GameMapHandler();
        loadClasses();
    }

    public GamePlayerInvite[] getAllPlayerInvites(UUID target) {
        return invites.stream().filter(i -> i.getTarget() == target && i.isValid()).toArray(GamePlayerInvite[]::new);
    }

    public void acceptInvitation(GamePlayerInvite acceptedInvite) {
        for (GamePlayerInvite invite : invites) {
            if (invite.getSender().equals(acceptedInvite.getSender()) && invite.getTarget().equals(acceptedInvite.getTarget())) {
                Bukkit.getPlayer(acceptedInvite.getSender()).sendMessage(getPrefix() + ChatColor.RED + "You have already requested to partner to this player.");
                return;
            }
        }
        Player senderPlayer = Bukkit.getPlayer(acceptedInvite.getSender());
        Player targetPlayer = Bukkit.getPlayer(acceptedInvite.getTarget());
        GameTeam team = getTeam(senderPlayer);
        if (team != null) {
            senderPlayer.sendMessage(getPrefix() + ChatColor.RED + "You are already in a team!");
            return;
        }
        GameTeam team2 = getTeam(targetPlayer);
        if (team2 != null) {
            senderPlayer.sendMessage(ChatColor.RED + "That player is already in a team!");
            return;
        }
        senderPlayer.sendMessage(getPrefix() + ChatColor.WHITE + targetPlayer.getDisplayName() + ChatColor.GREEN + " has accepted your team request.");
        targetPlayer.sendMessage(getPrefix() + ChatColor.GREEN + "You have accepted " + ChatColor.WHITE + senderPlayer.getDisplayName() + ChatColor.GREEN + (senderPlayer.getDisplayName().endsWith("s") ? "'" : "'s") + " team request.");
        teams.add(GameTeam.registerTeam(Arrays.asList(senderPlayer, targetPlayer), "$team"));
    }

    public boolean hasPlayerInvite(UUID sender, UUID target) {
        return getPlayerInvite(sender, target) != null;
    }

    public void registerInvitation(GamePlayerInvite newInvite) {
        Iterator<GamePlayerInvite> inviteIterator = invites.iterator();
        while (inviteIterator.hasNext()) {
            GamePlayerInvite invite = inviteIterator.next();
            if (invite.getSender().equals(newInvite.getSender()) && invite.getTarget().equals(newInvite.getTarget())) {
                inviteIterator.remove();
            }
        }
        inviteIterator = invites.iterator();
        while (inviteIterator.hasNext()) {
            GamePlayerInvite invite = inviteIterator.next();
            if (invite.getSender().equals(newInvite.getTarget()) && invite.getTarget().equals(newInvite.getSender())) {
                inviteIterator.remove();
                acceptInvitation(invite);
                return;
            }
        }
        Player senderPlayer = Bukkit.getPlayer(newInvite.getSender());
        Player targetPlayer = Bukkit.getPlayer(newInvite.getTarget());
        senderPlayer.sendMessage(getPrefix() + ChatColor.GREEN + "You have sent a team request to " + ChatColor.WHITE + targetPlayer.getDisplayName() + ChatColor.GREEN + ".");
        new FancyMessage(getPrefix() + ChatColor.WHITE + senderPlayer.getDisplayName() + ChatColor.GREEN + " has sent you a team request. " + ChatColor.GRAY + "(Click Here to accept)").tooltip(ChatColor.GREEN + "Click to accept request.").command("/gameteam " + senderPlayer.getName()).send(targetPlayer);
        invites.add(newInvite);
    }

    public GamePlayerInvite getPlayerInvite(UUID sender, UUID target) {
        for (GamePlayerInvite invite : invites) {
            if ((sender == null || invite.getSender().equals(sender)) && invite.getTarget().equals(target) && invite.isValid()) {
                return invite;
            }
        }
        return null;
    }

    public void addSpectator(Player player) {
        if (!spectators.contains(player)) spectators.add(player);
        
        if (runningGame != null) {
            runningGame.spectator(player);
            runningGame.getPlayers().put(player, GamePlayerState.SPECTATING);
        } else player.teleport(chooseEventSpawnLocation());

    }

    public void removeSpectator(Player player) {
        spectators.remove(player);
        player.teleport(Bukkit.getWorld("world").getSpawnLocation());
    }

    public void startTimer(int seconds) {
        startTime = seconds;
        new BukkitRunnable() {
            public void run() {
                if (startTime == 0) {
                    setup();
                    cancel();
                }
                switch (startTime) {
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                    case 5:
                    case 10:
                    case 15:
                    case 20:
                    case 30:
                    case 60:
                    case 120:
                    case 180:
                    case 240:
                    case 300: {
                        Bukkit.broadcastMessage(getPrefix() + ChatColor.WHITE + upcomingGame.getLongName() + ChatColor.YELLOW + " will be starting in " + ChatColor.LIGHT_PURPLE + TimeUtils.formatIntoDetailedString(startTime) + ChatColor.YELLOW + "." + ChatColor.GRAY + " (/join)");
                        break;
                    }
                }
                startTime = startTime - 1;
            }
        }.runTaskTimer(Brawl.getInstance(), 20L, 20L);
    }

    public void join(Player player) {
        if (getPlayers().contains(player)) return;
        getPlayers().add(player);

        player.teleport(chooseEventSpawnLocation());
        broadcast(getPrefix() + player.getDisplayName() + ChatColor.WHITE + " has joined the event. " + ChatColor.GRAY + "(" + Brawl.getInstance().getGameHandler().getPlayers().size() + "/" + upcomingGame.getMaxPlayers() + ")");

        KitPvPProfile kitPvPProfile = KitPvPProfile.getByPlayer(player);
        kitPvPProfile.setPlayerState(PlayerState.EVENT);
        kitPvPProfile.setDead(false);
        kitPvPProfile.setCurrentKit(null);
        PlayerUtils.resetInventory(player, GameMode.SURVIVAL);

        player.getInventory().setItem(8, ItemBuilder.of(Material.INK_SACK).data((byte)1).name(ChatColor.BLUE + "» " + ChatColor.RED + "Leave Event" + ChatColor.BLUE + "«" ).build());
    }

    public void leave(Player player) {
        if (!getPlayers().contains(player)) return;
        getPlayers().remove(player);

        GameTeam gameTeam = getTeam(player);
        if (gameTeam != null) {
            gameTeam.sendMessage(getPrefix() + "Your team was disbanded as " + player.getDisplayName() + ChatColor.WHITE + " left the event.");
            teams.remove(gameTeam);
        }

        PlayerUtil.reset(player);
    }

    public Location chooseEventSpawnLocation() {
        Region eventSpawn = Tag.EVENT_LOBBY.getRegions().get(0);
        double x = eventSpawn.getX1() + (eventSpawn.getX2() - eventSpawn.getX1()) * Brawl.getInstance().getRandom().nextDouble();
        double y = eventSpawn.getY1() + (eventSpawn.getY2() - eventSpawn.getY1()) * Brawl.getInstance().getRandom().nextDouble();
        double z = eventSpawn.getZ1() + (eventSpawn.getZ2() - eventSpawn.getZ1()) * Brawl.getInstance().getRandom().nextDouble();
        return new Location(eventSpawn.getWorld(), x, y, z);
    }

    public void startGame(Game game, Integer startTime) {
        upcomingGame = game;
        startTimer(startTime);
        this.startTime = startTime;
        for (Player player : getPlayers()) {
            player.closeInventory();
        }
        teams.clear();
        invites.clear();
        players.clear();
        getPlayers().clear();
        Bukkit.getPluginManager().callEvent(new GamePreStartEvent(upcomingGame, startTime, null));
    }

    public GameTeam getTeam(Player player) {
        for (GameTeam gameTeam : teams) {
            if (gameTeam.getPlayers().containsKey(player)) {
                return gameTeam;
            }
        }
        return null;
    }

    public void startGame(Game game, Integer startTime, Player player) {
        upcomingGame = game;
        startTimer(startTime);
        this.startTime = startTime;
        this.host = player;
        this.players.clear();
        this.teams.clear();
        invites.clear();
        getPlayers().clear();
        Bukkit.getPluginManager().callEvent(new GamePreStartEvent(upcomingGame, startTime, player));
    }

    public Game getGameByName(String string) {
        return games.stream().filter(game -> game.getName().equalsIgnoreCase(string)).findAny().orElse(null);
    }

    public Game getGameByClass(Class<? extends Game> clazz) {
        return games.stream().filter(game -> clazz.isAssignableFrom(game.getClass())).findAny().orElse(null);
    }

    public void setup() {
        runningGame = upcomingGame;
        upcomingGame = null;
        host = null;
        if(getPlayers().size() <= 1) {
//        if (getPlayers().size() <= ((runningGame instanceof DuoSumo) ? 2 : 1)) {
            for (Player player : getPlayers()) {
                leave(player);
            }
            players.clear();
            getPlayers().clear();
            Bukkit.broadcastMessage(getPrefix() + ChatColor.WHITE + "There was not enough players for the event!");
            destroy();
            return;
        }
        Bukkit.broadcastMessage(CC_SOUP.translate("&6The event &9" + runningGame.getName() + " &6has started. &e(" + getPlayers().size() + '/' + runningGame.getMaxPlayers() + ')'));
        Bukkit.getPluginManager().callEvent(new GameStartEvent(runningGame, players));
        getPlayers().clear();
    }

    public void destroy() {
        if (runningGame != null) {
            getPlayers().clear();
            getSpectators().clear();
            teams.clear();
            invites.clear();
            cooldown.put(runningGame, System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(60L));
            Bukkit.getPluginManager().callEvent(new GameEndEvent(runningGame, null));
            runningGame = null;
        }
    }

    public void broadcast(String message) {
        if (getPlayers() != null) {
            for (Player player : getPlayers()) {
                player.sendMessage(message);
            }
        }
        if (runningGame != null) {
            for (Player player : runningGame.getPlayers().keySet()) {
                if (!getPlayers().contains(player)) {
                    player.sendMessage(message);
                }
            }
        }
    }

    public void loadClasses() {
        try {
            for (Class<?> gameClass : ClassUtils.getClassesInPackage(Brawl.getInstance(), "rip.mine.brawl.game.types")) {
                if (Game.class.isAssignableFrom(gameClass)) {
                    Game game = (Game) gameClass.newInstance();
                    games.add(game);
                    Bukkit.getPluginManager().registerEvents(game, Brawl.getInstance());
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public boolean inSpectator(Player player) {
        return Brawl.getInstance().getGameHandler().getSpectators().contains(player);
    }

    public void addEventSpectator(Player player) {
        KitPvPProfile profile = KitPvPProfile.getByPlayer(player);
        GameHandler gh = Brawl.getInstance().getGameHandler();
        if (gh.getUpcomingGame() != null) {
            player.sendMessage(ChatColor.RED + "The event has not started!");
            return;
        }
        PlayerUtils.resetInventory(player, GameMode.CREATIVE);
        profile.setPlayerState(PlayerState.EVENT);
        profile.setCurrentKit(null);
        gh.addSpectator(player);
        if (gh.getRunningGame() != null) {
            player.teleport(gh.getRunningGame().getLocation());
        }
        addSpectatorItems(player);
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (inSpectator(online)) player.hidePlayer(online);
            if (!inSpectator(player)) continue;

            online.hidePlayer(player);
        }
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
        player.updateInventory();
    }

    public void addSpectatorItems(final Player player) {
        player.getInventory().setItem(8, ItemBuilder.of(Material.INK_SACK).data((byte)1).name(ChatColor.BLUE + "» " + ChatColor.RED + "Leave Event" + ChatColor.BLUE + "«" ).build());
        player.updateInventory();
    }
    
    public void removeEventSpectator(Player player) {
        KitPvPProfile profile = KitPvPProfile.getByUuid(player.getUniqueId());
        GameHandler gh = Brawl.getInstance().getGameHandler();
        if (gh.getSpectators().contains(player)) {
            profile.setCurrentKit(null);

            gh.removeSpectator(player);
            if (gh.getRunningGame() != null && gh.getRunningGame().getPlayers().containsKey(player)) {
                gh.getRunningGame().getPlayers().put(player, GamePlayerState.LEFT);
                Game game = gh.getRunningGame();
//                if (game instanceof DuoSumo) {
//                    DuoSumo fat = (DuoSumo)game;
//                    if (fat != null && fat.getByPlayer(player) != null) {
//                        Team team = fat.getByPlayer(player);
//                        team.getPlayers().put(player, GamePlayerState.REMOVED);
//                    }
//                }
            }
            player.setFlying(false);
            player.setAllowFlight(false);
            PlayerUtil.reset(player);
            player.sendMessage(getPrefix() + "You are no longer spectating.");
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online != null) {
                    if (player.hasMetadata("hidden")) {
                        continue;
                    }
                    online.showPlayer(player);
                }
            }
        }
    }


}

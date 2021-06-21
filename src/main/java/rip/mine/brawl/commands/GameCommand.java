package rip.mine.brawl.commands;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.game.Game;
import rip.mine.brawl.game.GameHandler;
import rip.mine.brawl.game.map.GameMap;
import rip.mine.brawl.game.map.GameMapHandler;
import rip.mine.brawl.game.menu.GameMenu;
import rip.mine.brawl.game.states.GamePlayerState;
import rip.mine.brawl.game.team.GamePlayerInvite;
import rip.mine.brawl.game.team.GameTeam;
import rip.mine.brawl.game.types.SumoDuoGame;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.spartan.command.Command;
import rip.mine.spartan.command.Param;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.util.PlayerUtil;
import mkremins.fanciful.FancyMessage;
import net.md_5.bungee.api.ChatColor;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class GameCommand {

    @Command(names = { "host" }, permission = "")
    public static void game(Player sender) {
        new GameMenu().openMenu(sender);
    }

    @Command(names = { "game host"}, permission = "op", hidden = true)
    public static void gameHost(Player sender, @Param(name = "eventName") Game event) {
        GameHandler gameHandler = Brawl.getInstance().getGameHandler();
        if (gameHandler.getRunningGame() != null || gameHandler.getUpcomingGame() != null) {
            sender.sendMessage(ChatColor.RED + "There is already an active event!");
            return;
        }
        gameHandler.startGame(event, 45, sender);
    }

    @Command(names = { "game join", "event join", "join" }, permission = "")
    public static void gameJoin(Player sender) {
        GameHandler gameHandler = Brawl.getInstance().getGameHandler();
        KitPvPProfile profile = KitPvPProfile.getByUuid(sender.getUniqueId());
        if (profile.getPlayerState() != PlayerState.SPAWN) {
            sender.sendMessage(ChatColor.RED + "You can only join events while in spawn");
            return;
        }
        if (gameHandler.getRunningGame() != null) {
            sender.sendMessage(ChatColor.RED + "The event has already started!");
            return;
        }
        if (gameHandler.getUpcomingGame() == null) {
            sender.sendMessage(ChatColor.RED + "There is currently no ongoing events! Type /host to start an event.");
            return;
        }
        if (gameHandler.getPlayers().contains(sender)) {
            sender.sendMessage(ChatColor.RED + "You are already in the event! Type /quit to leave the event.");
            return;
        }
        gameHandler.join(sender);
        profile.setPlayerState(PlayerState.EVENT);
        profile.setCurrentKit(null);
        sender.sendMessage(ChatColor.GREEN + "You have joined the event!");
    }

    @Command(names = { "quit", "leave", "game leave" }, permission = "")
    public static void quit(Player player) {
        GameHandler gh = Brawl.getInstance().getGameHandler();
        KitPvPProfile profile = KitPvPProfile.getByUuid(player.getUniqueId());
        Game game = null;
        if (Brawl.getInstance().getGameHandler().inSpectator(player)) {
            player.sendMessage(ChatColor.RED + "You are not in an event!");
        }
        else if (gh.getPlayers().contains(player)) {
            gh.leave(player);
            player.sendMessage(ChatColor.YELLOW + "You are no longer in the event.");
            profile.setCurrentKit(null);
            PlayerUtil.reset(player);
        }
        else if (gh.getUpcomingGame() != null && gh.getUpcomingGame().getPlayers().containsKey(player)) {
            game = gh.getUpcomingGame();
            if (game.getPlayers().containsKey(player)) {
                if (game.getPlayers(GamePlayerState.ALIVE).contains(player)) {
                    game.eliminate(player);
                    game.getPlayers().put(player, GamePlayerState.LEFT);
                }
                else {
                    game.getPlayers().put(player, GamePlayerState.LEFT);
                }
            }
            player.sendMessage(ChatColor.YELLOW + "You have left the event.");
            profile.setCurrentKit(null);
            PlayerUtil.reset(player);
        }
        else if (gh.getRunningGame() != null && gh.getRunningGame().getPlayers().containsKey(player)) {
            game = gh.getRunningGame();
            if (game.getPlayers().containsKey(player)) {
                game.eliminate(player);
                game.getPlayers().put(player, GamePlayerState.LEFT);
                if (game instanceof SumoDuoGame) {
                    SumoDuoGame sumo = (SumoDuoGame)game;
                    if (sumo.getByPlayer(player) != null) {
                        sumo.getByPlayer(player).getPlayers().put(player, GamePlayerState.LEFT);
                    }
                }
                player.sendMessage(ChatColor.YELLOW + "You are no longer in the event.");
                profile.setCurrentKit(null);
                PlayerUtil.reset(player);
            }
        }
        else {
            player.sendMessage(ChatColor.RED + "You are not in an event!");
        }
    }

    @Command(names = { "game list", "games list", "event list", "events list" }, permission = "op", hidden = true)
    public static void gameList(Player sender) {
        GameHandler gameHandler = Brawl.getInstance().getGameHandler();
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 50));
        sender.sendMessage(String.valueOf(ChatColor.LIGHT_PURPLE.toString()) + ChatColor.BOLD + "List of Games" + ChatColor.GRAY + " \u2758 " + ChatColor.WHITE + gameHandler.getGames().size());
        sender.sendMessage("");
        sender.sendMessage(ChatColor.YELLOW + "Games: " + ChatColor.WHITE + gameHandler.getGames().toString());
        sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 50));
    }

    @Command(names = { "game location list", "games location list", "event location list", "events location list" }, permission = "op", hidden = true)
    public static void gameLocationList(Player sender, @Param(name = "eventName") Game event) {
        GameHandler gh = Brawl.getInstance().getGameHandler();
        GameMapHandler map = gh.getMapHandler();
        if (map.getGameMap(event.getName().toUpperCase()) == null) {
            sender.sendMessage(ChatColor.RED + "No locations provided for this event.");
        }
        else {
            GameMap gMap = map.getGameMap(event.getName().toUpperCase());
            sender.sendMessage(ChatColor.YELLOW + "Locations for " + gMap.getGame() + " - SIZE: " + gMap.getLocations().size());
            int count = 0;
            for (Location location : gMap.getLocations()) {
                ++count;
                new FancyMessage("Id #" + count + " - " + location.getWorld().getName() + ";" + location.getBlockX() + ";" + location.getBlockY() + ";" + location.getBlockZ()).tooltip("Click to remove this location").suggest("/game location remove " + event.getName().toUpperCase() + " " + count).send(sender);
            }
        }
    }

    @Command(names = { "game location save", "games location save", "event location save", "events location save" }, permission = "op", hidden = true)
    public static void gameLocationSave(Player sender, @Param(name = "eventName") Game event) {
        GameHandler gh = Brawl.getInstance().getGameHandler();
        GameMapHandler map = gh.getMapHandler();
        map.saveGameMaps();
        sender.sendMessage("done");
    }

    @Command(names = { "game location remove", "games location remove", "event location remove", "events location remove" }, permission = "op", hidden = true)
    public static void gameLocationRemove(Player sender, @Param(name = "eventName") Game event, @Param(name = "iD") String idString) {
        int id = Integer.parseInt(idString);
        GameHandler gh = Brawl.getInstance().getGameHandler();
        GameMapHandler map = gh.getMapHandler();
        if (map.getGameMap(event.getName().toUpperCase()) == null) {
            sender.sendMessage(ChatColor.RED + "No locations provided for this event.");
        }
        else {
            GameMap gMap = map.getGameMap(event.getName().toUpperCase());
            sender.sendMessage(ChatColor.YELLOW + "Locations for " + gMap.getGame() + " - SIZE: " + gMap.getLocations().size());
            HashMap<Integer, Location> formattedList = new HashMap<Integer, Location>();
            int count = 0;
            for (Location location : gMap.getLocations()) {
                ++count;
                formattedList.put(count, location);
            }
            if (formattedList.containsKey(id)) {
                formattedList.remove(id);
                gMap.getLocations().remove(formattedList.get(id));
                sender.sendMessage("Removed location iD #" + id);
                map.saveGameMaps();
            }
            else {
                sender.sendMessage(ChatColor.RED + "ID NOT FOUND");
            }
        }
    }

    @Command(names = { "game location add", "games location add", "event location add", "events location add" }, permission = "op", hidden = true)
    public static void gameLocationAdd(Player sender, @Param(name = "eventName") Game event) {
        GameHandler gh = Brawl.getInstance().getGameHandler();
        GameMapHandler map = gh.getMapHandler();
        GameMap gMap = map.getGameMap(event.getName().toUpperCase());
        if (gMap == null) {
            map.createGameMap(event.getName().toUpperCase());
            sender.sendMessage("gmap not found creating it.");
            return;
        }
        gMap.getLocations().add(sender.getLocation());
        sender.sendMessage("Added ur location");
        map.saveGameMaps();
    }

    @Command(names = { "game team", "game partner", "game invite", "team", "partner" }, permission = "")
    public static void gamePartner(Player sender, @Param(name = "playerName") Player target) {
        GameHandler gh = Brawl.getInstance().getGameHandler();
        Game uGame = gh.getUpcomingGame();
        if (gh.getRunningGame() != null) {
            sender.sendMessage(ChatColor.RED + "The event has already began!");
            return;
        }
        if (!gh.getPlayers().contains(sender)) {
            sender.sendMessage(ChatColor.RED + "You are not in the event!");
            return;
        }
        if (!gh.getPlayers().contains(target)) {
            sender.sendMessage(ChatColor.RED + "That player is not in the event!");
            return;
        }
        if (uGame == null) {
            sender.sendMessage(String.valueOf(ChatColor.RED.toString()) + ChatColor.BOLD + "Event" + ChatColor.GRAY.toString() + " \u2758 " + ChatColor.RED + "You cannot partner at this stage!");
            return;
        }
        if (!(uGame instanceof SumoDuoGame)) {
            sender.sendMessage(String.valueOf(ChatColor.RED.toString()) + ChatColor.BOLD + "Event" + ChatColor.GRAY.toString() + " \u2758 " + ChatColor.RED + "Teaming is not enabled in this gamemode.");
            return;
        }
        if (sender == target) {
            sender.sendMessage(String.valueOf(ChatColor.RED.toString()) + ChatColor.BOLD + "Event" + ChatColor.GRAY.toString() + " \u2758 " + ChatColor.RED + "Nope! Nice Try.");
            return;
        }
        GameTeam team = gh.getTeam(sender);
        if (team != null) {
            sender.sendMessage(String.valueOf(ChatColor.RED.toString()) + ChatColor.BOLD + "Event" + ChatColor.GRAY.toString() + " \u2758 " + ChatColor.RED + "You are already in a team!");
            return;
        }
        GameTeam team2 = gh.getTeam(target);
        if (team2 != null) {
            sender.sendMessage(String.valueOf(ChatColor.RED.toString()) + ChatColor.BOLD + "Event" + ChatColor.GRAY.toString() + " \u2758 " + ChatColor.RED + "That player is already in a team!");
            return;
        }
        GamePlayerInvite invite = gh.getPlayerInvite(sender.getUniqueId(), target.getUniqueId());
        if (invite != null) {
            sender.sendMessage(String.valueOf(ChatColor.RED.toString()) + ChatColor.BOLD + "Event" + ChatColor.GRAY.toString() + " \u2758 " + ChatColor.RED + "You have already requested to partner with this player.");
            return;
        }
        gh.registerInvitation(GamePlayerInvite.createInvite(sender.getUniqueId(), target.getUniqueId()));
    }

    @Command(names = { "specevent", "spec event", "game spec", "games spec", "event spec", "events spec" }, permission = "")
    public static void spectator(Player sender) {
        KitPvPProfile profile = KitPvPProfile.getByUuid(sender.getUniqueId());
        if (Brawl.getInstance().getGameHandler().getSpectators().contains(sender)) {
            sender.sendMessage(ChatColor.RED + "You are already spectating an event.");
            return;
        }
        if (Brawl.getInstance().getGameHandler().getRunningGame() != null || Brawl.getInstance().getGameHandler().getUpcomingGame() != null) {
            if (profile.getPlayerState() == PlayerState.SPAWN) {
                Brawl.getInstance().getGameHandler().addEventSpectator(sender);
            }
            else {
                sender.sendMessage(ChatColor.RED + "You must be in Spawn in order to do this!");
            }
        }
        else {
            sender.sendMessage(ChatColor.RED + "There is no running event.");
        }
    }

    @Command(names = { "game status", "games status", "event status", "events status" }, permission = "op", hidden = true)
    public static void teamStatus(Player sender) {
        GameHandler gameHandler = Brawl.getInstance().getGameHandler();
        if (gameHandler.getRunningGame() == null && gameHandler.getUpcomingGame() == null) {
            sender.sendMessage(ChatColor.RED + "There are no viewable events!");
            return;
        }
        if (gameHandler.getRunningGame() != null) {
            Game game = gameHandler.getRunningGame();
            sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 53));
            sender.sendMessage(String.valueOf(ChatColor.LIGHT_PURPLE.toString()) + ChatColor.BOLD + "Active Event" + ChatColor.GRAY + " \u2758 " + ChatColor.WHITE + game.getLongName());
            sender.sendMessage(String.valueOf(ChatColor.GRAY));
            sender.sendMessage(String.valueOf(game.getLongName()) + ChatColor.YELLOW + " is not joinable.");
            sender.sendMessage(ChatColor.YELLOW + "Players: " + game.getPlayers(GamePlayerState.ALIVE).size() + "/" + (game.getPlayers(GamePlayerState.ALIVE).size() + game.getPlayers(GamePlayerState.DEAD).size()));
            sender.sendMessage(ChatColor.YELLOW + "Spectators: " + game.getPlayers(GamePlayerState.SPECTATING).size());
            sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 53));
        }
        else if (gameHandler.getUpcomingGame() != null) {
            Game game = gameHandler.getUpcomingGame();
            sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 53));
            sender.sendMessage(String.valueOf(ChatColor.LIGHT_PURPLE.toString()) + ChatColor.BOLD + "Upcoming Event" + ChatColor.GRAY + " \u2758 " + ChatColor.WHITE + game.getLongName());
            sender.sendMessage(String.valueOf(ChatColor.GRAY));
            sender.sendMessage(String.valueOf(game.getLongName()) + ChatColor.YELLOW + " is joinable. [/join]");
            sender.sendMessage(ChatColor.YELLOW + "Players: " + gameHandler.getPlayers().size() + "/" + gameHandler.getRunningGame().getMaxPlayers());
            sender.sendMessage(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + StringUtils.repeat("-", 53));
        }
    }

    @Command(names = { "game stop", "games stop", "event stop", "events stop" }, permission = "op", hidden = true)
    public static void gameStop(Player sender) {
        GameHandler gameHandler = Brawl.getInstance().getGameHandler();
        if (gameHandler.getUpcomingGame() != null) {
            for (Player player : gameHandler.getPlayers()) {
                gameHandler.leave(player);
            }
            gameHandler.getPlayers().clear();
            Bukkit.broadcastMessage(String.valueOf(GameHandler.getPrefix()) + ChatColor.YELLOW + "The event was cancelled!");
            gameHandler.destroy();
        }
        else if (gameHandler.getRunningGame() != null) {
            Game game = gameHandler.getRunningGame();
            Bukkit.broadcastMessage(String.valueOf(GameHandler.getPrefix()) + ChatColor.YELLOW + "The event was cancelled!");
            game.finish(null);
        }
        else {
            sender.sendMessage(ChatColor.RED + "There are no events!");
        }
    }

}

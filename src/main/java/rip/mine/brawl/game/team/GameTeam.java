package rip.mine.brawl.game.team;

import rip.mine.brawl.game.states.GamePlayerState;
import org.apache.commons.lang.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameTeam {
    
    private final HashMap<Player, GamePlayerState> players;
    private final String name;

    public static GameTeam registerTeam(final List<Player> members, final String name) {
        final HashMap<Player, GamePlayerState> players = new HashMap<>();
        for (final Player player : members) {
            players.put(player, GamePlayerState.ALIVE);
        }
        return new GameTeam(players, name);
    }

    public boolean isEliminated() {
        return !this.players.containsValue(GamePlayerState.ALIVE);
    }

    public GameTeam(final HashMap<Player, GamePlayerState> players, final String name) {
        this.players = players;
        this.name = name;
    }

    public void sendMessage(final String message) {
        for (final Player player : this.getPlayers().keySet()) {
            if (this.getPlayers().get(player) == GamePlayerState.LEFT) {
                continue;
            }
            player.sendMessage(message);
        }
    }

    public String formatTeam() {
        final List<String> hot = new ArrayList<>();
        for (final Player player : this.getPlayers().keySet()) {
            if (this.getPlayers().get(player) == GamePlayerState.LEFT) {
                continue;
            }
            hot.add(ChatColor.LIGHT_PURPLE + player.getName());
        }
        return StringUtils.join(hot, ChatColor.YELLOW + " & " + ChatColor.LIGHT_PURPLE);
    }

    public String formatColorTeam() {
        final List<String> hot = new ArrayList<>();
        for (final Player player : this.getPlayers().keySet()) {
            if (this.getPlayers().get(player) == GamePlayerState.LEFT) {
                continue;
            }
            hot.add(ChatColor.WHITE + player.getDisplayName());
        }
        return StringUtils.join(hot, ChatColor.YELLOW + " & " + ChatColor.WHITE);
    }

    public void showPlayer(final Player target) {
        for (final Player player : this.getPlayers().keySet()) {
            if (this.getPlayers().get(player) == GamePlayerState.LEFT) {
                continue;
            }
            player.showPlayer(target);
        }
    }

    public void hidePlayer(final Player target) {
        for (final Player player : this.getPlayers().keySet()) {
            if (this.getPlayers().get(player) == GamePlayerState.LEFT) {
                continue;
            }
            player.hidePlayer(target);
        }
    }

    public void teleport(final Location location) {
        for (final Player player : this.getPlayers().keySet()) {
            if (this.getPlayers().get(player) == GamePlayerState.LEFT) {
                continue;
            }
            player.teleport(location);
        }
    }

    public List<Player> getPlayers(final GamePlayerState state) {
        final List<Player> players2 = new ArrayList<>();
        for (final Map.Entry<Player, GamePlayerState> entry : this.players.entrySet()) {
            if (entry.getValue() == state) {
                players2.add(entry.getKey());
            }
        }
        return players2;
    }

    public HashMap<Player, GamePlayerState> getPlayers() {
        return this.players;
    }

    public String getName() {
        return this.name;
    }
}

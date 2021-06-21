package rip.mine.brawl.game;

import rip.mine.brawl.game.states.GamePlayerState;
import rip.mine.spartan.util.PlayerUtils;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.util.PlayerUtil;
import lombok.Data;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public abstract class Game implements Listener {
    private String name;
    private String longName;
    protected Map<Player, GamePlayerState> players;
    protected long startedAt;
    private long endedAt;
    protected Player winner;

    public abstract void start();

    public abstract void eliminate(Player player);

    public abstract String getDescription();

    public abstract List<String> getScoreboardEntries(Player player);

    public abstract Integer getMaxPlayers();

    public abstract Material getIcon();

    public abstract boolean hasPermission(Player player);

    public abstract boolean isTeamsGame();

    public abstract Integer getTeamSize();

    public abstract Location getLocation();

    public abstract void finish(Player player);

    public abstract void spectator(Player player);

    public void quit(Player player) {
        PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
        this.eliminate(player);

        PlayerUtil.reset(player);
    }

    public void eliminated(Player player) {
        player.setHealth(20.0);
        player.teleport(player.getLocation().add(0.0, 3.0, 0.0));
        Brawl.getInstance().getGameHandler().addEventSpectator(player);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0));
        Brawl.getInstance().getGameHandler().addSpectatorItems(player);
        Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> Brawl.getInstance().getGameHandler().addSpectatorItems(player), 4L);
        player.updateInventory();
    }

    public void shuffle2(List<Player> myList) {
        for (int n = myList.size(), i = 0; i < n; ++i) {
            int randIdx = (int) (Math.random() * n);
            this.swap2(myList, i, randIdx);
        }
    }

    private void swap2(List<Player> list, int idx1, int idx2) {
        if (idx1 != idx2) {
            Player tmp = list.get(idx1);
            list.set(idx1, list.get(idx2));
            list.set(idx2, tmp);
        }
    }

    public List<Player> getPlayers(GamePlayerState state) {
        List<Player> players2 = new ArrayList<>();
        for (Map.Entry<Player, GamePlayerState> entry : this.players.entrySet()) {
            if (entry.getValue() == state) {
                players2.add(entry.getKey());
            }
        }
        this.shuffle2(players2);
        return players2;
    }

    public void broadcast(String message) {
        for (Map.Entry<Player, GamePlayerState> entry : this.players.entrySet()) {
            Player player = entry.getKey();
            if (entry.getValue() == GamePlayerState.LEFT) {
                continue;
            }
            player.sendMessage(message);
        }
        for (Player player2 : Brawl.getInstance().getGameHandler().getPlayers()) {
            player2.sendMessage(message);
        }
    }

    public Map<Player, GamePlayerState> getPlayers() {
        return this.players;
    }
    
    public Game(String name, String longName) {
        this.players = new HashMap<>();
        this.startedAt = -1L;
        this.endedAt = -1L;
        this.name = name;
        this.longName = longName;
    }
    
}

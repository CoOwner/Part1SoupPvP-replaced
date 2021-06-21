package rip.mine.brawl.game.events;

import rip.mine.brawl.game.Game;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.List;

public class GameStartEvent extends Event
{
    public static HandlerList handlerList;
    private final Game game;
    private final List<Player> players;
    
    static {
        GameStartEvent.handlerList = new HandlerList();
    }
    
    public GameStartEvent(final Game game, final List<Player> players) {
        this.game = game;
        this.players = players;
    }
    
    public HandlerList getHandlers() {
        return GameStartEvent.handlerList;
    }
    
    public static HandlerList getHandlerList() {
        return GameStartEvent.handlerList;
    }
    
    public Game getGame() {
        return this.game;
    }
    
    public List<Player> getPlayers() {
        return this.players;
    }
}

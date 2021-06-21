package rip.mine.brawl.game.events;

import rip.mine.brawl.game.Game;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.List;

public class GameEndEvent extends Event
{
    public static HandlerList handlerList;
    private final Game game;
    private final List<Player> winners;
    
    static {
        GameEndEvent.handlerList = new HandlerList();
    }
    
    public GameEndEvent(final Game game, final List<Player> winners) {
        this.game = game;
        this.winners = winners;
    }
    
    public HandlerList getHandlers() {
        return GameEndEvent.handlerList;
    }
    
    public static HandlerList getHandlerList() {
        return GameEndEvent.handlerList;
    }
    
    public Game getGame() {
        return this.game;
    }
    
    public List<Player> getWinners() {
        return this.winners;
    }
}

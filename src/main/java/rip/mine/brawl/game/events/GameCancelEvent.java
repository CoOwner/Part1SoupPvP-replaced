package rip.mine.brawl.game.events;

import rip.mine.brawl.game.Game;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class GameCancelEvent extends Event
{
    public static HandlerList handlerList;
    private final Game game;
    
    static {
        GameCancelEvent.handlerList = new HandlerList();
    }
    
    public GameCancelEvent(final Game game) {
        this.game = game;
    }
    
    public HandlerList getHandlers() {
        return GameCancelEvent.handlerList;
    }
    
    public static HandlerList getHandlerList() {
        return GameCancelEvent.handlerList;
    }
    
    public Game getGame() {
        return this.game;
    }
}

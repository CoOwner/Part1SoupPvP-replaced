package rip.mine.brawl.game.events;

import rip.mine.brawl.game.Game;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class GamePreStartEvent extends Event
{
    public static HandlerList handlerList;
    private final Game game;
    private final Integer startingTime;
    private final Player player;
    
    static {
        GamePreStartEvent.handlerList = new HandlerList();
    }
    
    public GamePreStartEvent(final Game game, final Integer startingTime, final Player player) {
        this.game = game;
        this.startingTime = startingTime;
        this.player = player;
    }
    
    public HandlerList getHandlers() {
        return GamePreStartEvent.handlerList;
    }
    
    public static HandlerList getHandlerList() {
        return GamePreStartEvent.handlerList;
    }
    
    public Game getGame() {
        return this.game;
    }
    
    public Integer getStartingTime() {
        return this.startingTime;
    }
    
    public Player getPlayer() {
        return this.player;
    }
}

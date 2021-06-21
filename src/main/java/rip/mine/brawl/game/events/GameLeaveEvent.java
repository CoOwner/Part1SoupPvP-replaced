package rip.mine.brawl.game.events;

import rip.mine.brawl.game.Game;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class GameLeaveEvent extends Event
{
    public static HandlerList handlerList;
    private final Game game;
    private final Player player;
    
    static {
        GameLeaveEvent.handlerList = new HandlerList();
    }
    
    public GameLeaveEvent(final Game game, final Player player) {
        this.game = game;
        this.player = player;
    }
    
    public HandlerList getHandlers() {
        return GameLeaveEvent.handlerList;
    }
    
    public static HandlerList getHandlerList() {
        return GameLeaveEvent.handlerList;
    }
    
    public Game getGame() {
        return this.game;
    }
    
    public Player getPlayer() {
        return this.player;
    }
}

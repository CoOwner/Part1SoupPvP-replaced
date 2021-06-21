package rip.mine.brawl.game.events;

import rip.mine.brawl.game.Game;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class GameJoinEvent extends Event
{
    public static HandlerList handlerList;
    private final Game game;
    private final Player player;
    
    static {
        GameJoinEvent.handlerList = new HandlerList();
    }
    
    public GameJoinEvent(final Game game, final Player player) {
        this.game = game;
        this.player = player;
    }
    
    public HandlerList getHandlers() {
        return GameJoinEvent.handlerList;
    }
    
    public static HandlerList getHandlerList() {
        return GameJoinEvent.handlerList;
    }
    
    public Game getGame() {
        return this.game;
    }
    
    public Player getPlayer() {
        return this.player;
    }
}

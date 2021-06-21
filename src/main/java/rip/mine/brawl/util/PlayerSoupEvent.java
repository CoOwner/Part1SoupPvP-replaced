package rip.mine.brawl.util;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Created by Chris
 * Date: 29/03/2020
 * Time: 04:08
 */

public class PlayerSoupEvent extends Event {
    Player p;
    double health;
    private static final HandlerList handlers;

    static {
        handlers = new HandlerList();
    }

    public PlayerSoupEvent(Player p, double health) {
        this.p = p;
        this.health = health;
    }

    public Player getPlayer() {
        return this.p;
    }

    public double getHealth() {
        return this.health;
    }

    public HandlerList getHandlers() {
        return PlayerSoupEvent.handlers;
    }

    public static HandlerList getHandlerList() {
        return PlayerSoupEvent.handlers;
    }
}
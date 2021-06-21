package rip.mine.brawl.deathmessage.event;

import rip.mine.brawl.deathmessage.objects.Damage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDamageEvent;

@AllArgsConstructor
public class CustomPlayerDamageEvent extends Event {

    private static final HandlerList handlerList = new HandlerList();

    @Getter
    private final EntityDamageEvent cause;
    @Getter
    @Setter
    private Damage trackerDamage;

    public Player getPlayer() {
        return ((Player) cause.getEntity());
    }

    public double getDamage() {
        return (cause.getDamage());
    }

    public HandlerList getHandlers() {
        return (handlerList);
    }

    public static HandlerList getHandlerList() {
        return (handlerList);
    }

}
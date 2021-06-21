package rip.mine.brawl.game.team;

import java.beans.ConstructorProperties;
import java.util.UUID;

public class GamePlayerInvite {

    private final UUID sender;
    private final UUID target;
    private final long sent;
    
    public static GamePlayerInvite createInvite(final UUID sender, final UUID target) {
        return new GamePlayerInvite(sender, target, System.currentTimeMillis());
    }
    
    public int getLifetime() {
        return (int)(System.currentTimeMillis() - this.sent) / 1000;
    }
    
    public boolean isValid() {
        return this.getLifetime() <= 15;
    }
    
    public UUID getSender() {
        return this.sender;
    }
    
    public UUID getTarget() {
        return this.target;
    }
    
    public long getSent() {
        return this.sent;
    }
    
    @ConstructorProperties({ "sender", "target", "sent" })
    private GamePlayerInvite(final UUID sender, final UUID target, final long sent) {
        this.sender = sender;
        this.target = target;
        this.sent = sent;
    }
}

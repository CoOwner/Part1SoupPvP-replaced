package rip.mine.brawl.game.arena;

import org.bukkit.Location;

public class Arena
{
    private boolean enabled;
    private boolean sumo;
    private boolean event;
    private String name;
    private Location firstTeamLocation;
    private Location secondTeamLocation;
    
    public Arena(final String name, final Location firstTeamLocation, final Location secondTeamLocation) {
        this.enabled = false;
        this.sumo = false;
        this.event = false;
        this.name = name;
        this.firstTeamLocation = firstTeamLocation;
        this.secondTeamLocation = secondTeamLocation;
    }
    
    public boolean isNotSumo() {
        return !this.sumo;
    }
    
    public boolean isEnabled() {
        return this.enabled;
    }
    
    public boolean isSumo() {
        return this.sumo;
    }
    
    public boolean isEvent() {
        return this.event;
    }
    
    public String getName() {
        return this.name;
    }
    
    public Location getFirstTeamLocation() {
        return this.firstTeamLocation;
    }
    
    public Location getSecondTeamLocation() {
        return this.secondTeamLocation;
    }
    
    public void setEnabled(final boolean enabled) {
        this.enabled = enabled;
    }
    
    public void setSumo(final boolean sumo) {
        this.sumo = sumo;
    }
    
    public void setEvent(final boolean event) {
        this.event = event;
    }
    
    public void setName(final String name) {
        this.name = name;
    }
    
    public void setFirstTeamLocation(final Location firstTeamLocation) {
        this.firstTeamLocation = firstTeamLocation;
    }
    
    public void setSecondTeamLocation(final Location secondTeamLocation) {
        this.secondTeamLocation = secondTeamLocation;
    }
}

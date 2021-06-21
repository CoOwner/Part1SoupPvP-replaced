package rip.mine.brawl.koth;

import rip.mine.brawl.region.Region;
import org.bukkit.entity.Player;

public class Koth {
    private Region region;
    private Region capRegion;
    private final String name;
    private long capTime;
    private long startTime;
    private int reward;
    private Player controller;

    public Koth(final String name) {
        this.name = name;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public void setStartTime(final long startTime) {
        this.startTime = startTime;
    }

    public String getName() {
        return this.name;
    }

    public Region getRegion() {
        return this.region;
    }

    public void setRegion(final Region region) {
        this.region = region;
    }

    public Region getCapRegion() {
        return this.capRegion;
    }

    public void setCapRegion(final Region capRegion) {
        this.capRegion = capRegion;
    }

    public long getCapTime() {
        return this.capTime;
    }

    public void setCapTime(final long capTime) {
        this.capTime = capTime;
    }

    public int getReward() {
        return this.reward;
    }

    public void setReward(final int reward) {
        this.reward = reward;
    }

    public Player getController() {
        return this.controller;
    }

    public void setController(final Player controller) {
        this.controller = controller;
    }
}

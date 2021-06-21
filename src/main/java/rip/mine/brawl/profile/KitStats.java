package rip.mine.brawl.profile;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class KitStats {

    private int kills, deaths, uses;

    public void addKill() {
        this.kills++;
    }

    public void addDeath() {
        this.deaths++;
    }

    public void addUse() {
        this.uses++;
    }
}

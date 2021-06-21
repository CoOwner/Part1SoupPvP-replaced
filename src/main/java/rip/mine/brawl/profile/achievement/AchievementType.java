package rip.mine.brawl.profile.achievement;

import lombok.Getter;

/**
 * Created by Chris
 * Date: 28/04/2020
 * Time: 23:59
 */
@Getter
public enum AchievementType {

    DOMINATION("Domination", "Reach a 10 player kill streak"),
    MARKSMAN("Marksman", "Kill 15 players with a bow"),
    JOINED_SERVER("Join Server", "Join for the first time");

    private final String name;
    private final String description;

    AchievementType(String name, String description) {
        this.name = name;
        this.description = description;
    }
}

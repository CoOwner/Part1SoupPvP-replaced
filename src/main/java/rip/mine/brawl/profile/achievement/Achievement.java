package rip.mine.brawl.profile.achievement;

import lombok.Getter;

/**
 * Created by Chris
 * Date: 28/04/2020
 * Time: 23:59
 */
@Getter
public class Achievement {

    private final AchievementType type;
    private final long createdAt;

    public Achievement(AchievementType type, long createdAt) {
        this.type = type;
        this.createdAt = createdAt;
    }

    public Achievement(AchievementType type) {
        this(type, System.currentTimeMillis());
    }
}

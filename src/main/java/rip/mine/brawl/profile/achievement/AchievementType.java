package rip.mine.brawl.profile.achievement;

import lombok.Getter;
import org.bukkit.Bukkit;
import rip.mine.brawl.profile.RewardType;

import java.util.UUID;

/**
 * Created by Chris
 * Date: 28/04/2020
 * Time: 23:59
 */
@Getter
public enum AchievementType {

    JOINED_SERVER("Join Server", "Join for the first time", RewardType.MONEY, 250),
    DOMINATION("Domination", "Reach a 10 player kill streak", RewardType.BASIC_KEY, 1),
    MARKSMAN("Marksman", "Kill 15 players with a bow", RewardType.BASIC_KEY, 1),
    BRAMMKINDS_SON("Brammkinds son", "Eat one million soups.", RewardType.MONEY, 1),
    CHAMPION("Champion", "Win an events", RewardType.BASIC_KEY, 1),
    CRIMINAL("Criminal", "Kill 500 Players", RewardType.BASIC_KEY, 1),
    EXECUTIONER("Executioner", "Kill 5000 Players", RewardType.BASIC_KEY, 1),
    GENERAL_KITPVP("General of KitPvP", "Reach a Killstreak of 200", RewardType.BASIC_KEY, 1),
    MURDERER("Murderer", "Kill 1000 Players", RewardType.MONEY, 1500),
    NEWCOMER("Newcomer", "Eat 50,000 soups", RewardType.BASIC_KEY, 1),
    OFFICER("Officer", "Reach a Killstreak of 100", RewardType.BASIC_KEY, 1),
    ORIGINAL_SOUPER("Original souper", "Eat 500,000 soups", RewardType.BASIC_KEY, 500),
    REGULAR("Learner", "Eat 200.000 soups", RewardType.MONEY, 750),
    SLAUGHTERER("Slaughterer", "Kill 8000 players", RewardType.BASIC_KEY, 1),
    SOLDIER("Soldier", "Reach a Killstreak of 50", RewardType.BASIC_KEY, 1),
    KILL_HOWDYFAM("Kill " + Bukkit.getOfflinePlayer(UUID.fromString("43654ea3-05d3-4268-96bf-dc9374e6b803")).getName(), "You must kill an Owner called " + Bukkit.getOfflinePlayer(UUID.fromString("43654ea3-05d3-4268-96bf-dc9374e6b803")).getName(), RewardType.MONEY, 500),
    HOSTER("Hoster", "Host an event", RewardType.MONEY, 300);

    private final String name;
    private final String description;
    private final RewardType reward;
    private final Integer rewardAmount;

    AchievementType(String name, String description, RewardType reward, Integer rewardAmount) {
        this.name = name;
        this.description = description;
        this.reward = reward;
        this.rewardAmount = rewardAmount;
    }
}

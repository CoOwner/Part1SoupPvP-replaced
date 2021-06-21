package rip.mine.brawl.profile;

import rip.mine.brawl.Brawl;
import org.bukkit.OfflinePlayer;

/**
 * Created by Wifa
 * On 09/09/2019 at 19:48
 */
public class ProfileData {

    public static ProfileManager profileManager = Brawl.getInstance().getProfileManager();

    public static int getKills(final OfflinePlayer p) {
        return profileManager.getProfile(p.getUniqueId()).getKills();
    }

    public static void addKills(final OfflinePlayer p, final int i) {
        profileManager.getProfile(p.getUniqueId()).setKills(profileManager.getProfile(p.getUniqueId()).getKills() + i);
        profileManager.getProfile(p.getUniqueId()).save();
    }

    public static void setKills(final OfflinePlayer p, final int i) {
        profileManager.getProfile(p.getUniqueId()).setKills(i);
        profileManager.getProfile(p.getUniqueId()).save();
    }

    public static int getDeaths(final OfflinePlayer p) {
        return profileManager.getProfile(p.getUniqueId()).getDeaths();
    }

    public static void addDeaths(final OfflinePlayer p, final int i) {
        profileManager.getProfile(p.getUniqueId()).setDeaths(profileManager.getProfile(p.getUniqueId()).getDeaths() + i);
        profileManager.getProfile(p.getUniqueId()).save();
    }

    public static void setDeaths(final OfflinePlayer p, final int i) {
        profileManager.getProfile(p.getUniqueId()).setDeaths(i);
        profileManager.getProfile(p.getUniqueId()).save();
    }

    public static int getKillStreak(final OfflinePlayer p) {
        return profileManager.getProfile(p.getUniqueId()).getKillStreak();
    }

    public static void setKillStreak(final OfflinePlayer p, final int i) {
        profileManager.getProfile(p.getUniqueId()).setKillStreak(i);
        profileManager.getProfile(p.getUniqueId()).save();
    }

    public static void increaseKillStreak(final OfflinePlayer p, final int i) {
        profileManager.getProfile(p.getUniqueId()).setKillStreak(profileManager.getProfile(p.getUniqueId()).getKillStreak() + i);
        profileManager.getProfile(p.getUniqueId()).save();
    }

    public static int getHighestKillStreak(final OfflinePlayer p) {
        return profileManager.getProfile(p.getUniqueId()).getHighestKillStreak();
    }

    public static void setHighestKillStreak(final OfflinePlayer p, final int i) {
        profileManager.getProfile(p.getUniqueId()).setHighestKillStreak(i);
        profileManager.getProfile(p.getUniqueId()).save();
    }

    public static void increaseHighestKillStreak(final OfflinePlayer p, final int i) {
        profileManager.getProfile(p.getUniqueId()).setHighestKillStreak(profileManager.getProfile(p.getUniqueId()).getHighestKillStreak() + i);
        profileManager.getProfile(p.getUniqueId()).save();
    }

    public static void addCoins(final OfflinePlayer p, final int i) {
        profileManager.getProfile(p.getUniqueId()).setCoins(profileManager.getProfile(p.getUniqueId()).getCoins() + i);
        profileManager.getProfile(p.getUniqueId()).save();
    }

    public static void removeCoins(final OfflinePlayer p, final int i) {
        profileManager.getProfile(p.getUniqueId()).setCoins(profileManager.getProfile(p.getUniqueId()).getCoins() - i);
        profileManager.getProfile(p.getUniqueId()).save();
    }
}

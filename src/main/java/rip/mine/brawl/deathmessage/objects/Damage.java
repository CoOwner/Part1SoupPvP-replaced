package rip.mine.brawl.deathmessage.objects;

import rip.mine.brawl.Brawl;
import lombok.Getter;
import org.bukkit.ChatColor;
import rip.mine.spartan.util.UUIDUtils;

public abstract class Damage {

    @Getter
    private final String damaged;
    @Getter
    private final double damage;
    @Getter
    private final long time;

    public Damage(String damaged, double damage) {
        this.damaged = damaged;
        this.damage = damage;
        this.time = System.currentTimeMillis();
    }

    public abstract String getDeathMessage();

    public String wrapName(String player) {
        int kills = Brawl.getInstance().getProfileManager().getProfile(UUIDUtils.uuid(player)).getKills();

        return (player + ChatColor.GRAY + "[" + ChatColor.RESET + kills + ChatColor.GRAY + "]" + ChatColor.YELLOW);
    }

    public long getTimeDifference() {
        return System.currentTimeMillis() - time;
    }

}
package rip.mine.brawl.util;

import org.bukkit.ChatColor;

/**
 * Created by Chris
 * Date: 18/03/2020
 * Time: 06:41
 */
public class CC_SOUP {

    public static String getSB_BAR() {
        return "&7&m----------------";
    }

    public static String getSB_BARLONG() {
        return "&7&m------------------------";
    }

    public static String getUNICODE_ARROW_RIGHT() {
        return " ▶ ";
    }

    public static String getMENU_BAR() {
        return "";
    }

    public static String translate(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}

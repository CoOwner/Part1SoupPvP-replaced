package rip.mine.brawl.util;

import java.text.DecimalFormat;

/**
 * Created by Chris
 * Date: 18/09/2020
 * Time: 22:41
 */
public class NumberUtil {
    public static DecimalFormat decimalFormat = new DecimalFormat("##,###");

    public NumberUtil() {
    }

    public static String getNumberSuffix(int n) {
        //Preconditions.checkArgument(n >= 1 && n <= 31);
        if (n >= 11 && n <= 13) {
            return "th";
        } else {
            switch (n % 10) {
                case 1:
                    return "st";
                case 2:
                    return "nd";
                case 3:
                    return "rd";
                default:
                    return "th";
            }
        }
    }
}
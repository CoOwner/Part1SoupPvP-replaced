package rip.mine.brawl.util;

import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by ScoreBoardAPI devscoreboardapi@gmail.com on 10/16/2020.
 */
public final class TimeUtils {

    private static final String HOUR_FORMAT = "%02d:%02d:%02d";
    private static final String MINUTE_FORMAT = "%02d:%02d";

    private TimeUtils() {
        throw new RuntimeException("Cannot instantiate a utility class.");
    }

    public static String millisToTimer(long millis) {
        long seconds = millis / 1000L;
        return seconds > 3600L ? String.format("%02d:%02d:%02d", seconds / 3600L, seconds % 3600L / 60L, seconds % 60L) : String.format("%02d:%02d", seconds / 60L, seconds % 60L);
    }

    public static String millisToSeconds(long millis) {
        return (new DecimalFormat("#0.0")).format((float) millis / 1000.0F);
    }

    public static String dateToString(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.getTime().toString();
    }

    public static Timestamp addDuration(long duration) {
        return truncateTimestamp(new Timestamp(System.currentTimeMillis() + duration));
    }

    public static Timestamp truncateTimestamp(Timestamp timestamp) {
        if (timestamp.toLocalDateTime().getYear() > 2037) {
            timestamp.setYear(2037);
        }

        return timestamp;
    }

    public static Timestamp addDuration(Timestamp timestamp) {
        return truncateTimestamp(new Timestamp(System.currentTimeMillis() + timestamp.getTime()));
    }

    public static Timestamp fromMillis(long millis) {
        return new Timestamp(millis);
    }

    public static Timestamp getCurrentTimestamp() {
        return new Timestamp(System.currentTimeMillis());
    }

    public static String millisToRoundedTime(long millis) {
        ++millis;
        long seconds = millis / 1000L;
        long minutes = seconds / 60L;
        long hours = minutes / 60L;
        long days = hours / 24L;
        long weeks = days / 7L;
        long months = weeks / 4L;
        long years = months / 12L;
        if (years > 0L) {
            return years + " year" + (years == 1L ? "" : "s");
        } else if (months > 0L) {
            return months + " month" + (months == 1L ? "" : "s");
        } else if (weeks > 0L) {
            return weeks + " week" + (weeks == 1L ? "" : "s");
        } else if (days > 0L) {
            return days + " day" + (days == 1L ? "" : "s");
        } else if (hours > 0L) {
            return hours + " hour" + (hours == 1L ? "" : "s");
        } else {
            return minutes > 0L ? minutes + " minute" + (minutes == 1L ? "" : "s") : seconds + " second" + (seconds == 1L ? "" : "s");
        }
    }

    public static long parseTime(String time) {
        long totalTime = 0L;
        boolean found = false;
        Matcher matcher = Pattern.compile("\\d+\\D+").matcher(time);

        while (matcher.find()) {
            String s = matcher.group();
            Long value = Long.parseLong(s.split("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)")[0]);
            String type = s.split("(?<=\\D)(?=\\d)|(?<=\\d)(?=\\D)")[1];
            byte var9 = -1;
            switch (type.hashCode()) {
                case 77:
                    if (type.equals("M")) {
                        var9 = 5;
                    }
                    break;
                case 100:
                    if (type.equals("d")) {
                        var9 = 3;
                    }
                    break;
                case 104:
                    if (type.equals("h")) {
                        var9 = 2;
                    }
                    break;
                case 109:
                    if (type.equals("m")) {
                        var9 = 1;
                    }
                    break;
                case 115:
                    if (type.equals("s")) {
                        var9 = 0;
                    }
                    break;
                case 119:
                    if (type.equals("w")) {
                        var9 = 4;
                    }
                    break;
                case 121:
                    if (type.equals("y")) {
                        var9 = 6;
                    }
            }

            switch (var9) {
                case 0:
                    totalTime += value;
                    found = true;
                    break;
                case 1:
                    totalTime += value * 60L;
                    found = true;
                    break;
                case 2:
                    totalTime += value * 60L * 60L;
                    found = true;
                    break;
                case 3:
                    totalTime += value * 60L * 60L * 24L;
                    found = true;
                    break;
                case 4:
                    totalTime += value * 60L * 60L * 24L * 7L;
                    found = true;
                    break;
                case 5:
                    totalTime += value * 60L * 60L * 24L * 30L;
                    found = true;
                    break;
                case 6:
                    totalTime += value * 60L * 60L * 24L * 365L;
                    found = true;
            }
        }

        return !found ? -1L : totalTime * 1000L;
    }
}

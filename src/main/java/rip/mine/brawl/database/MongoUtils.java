package rip.mine.brawl.database;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Sorts;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.util.NumberUtil;
import org.bson.Document;
import org.bukkit.ChatColor;


/**
 * Created by Chris
 * Date: 18/04/2020
 * Time: 13:03
 */
public class MongoUtils {

    public static int ranking(String uuid, String objectName) {
        MongoCollection<Document> collection = Brawl.getInstance().getMongoDatabase().getCollection("profiles");
        int i = 1;

        for (Document doc : collection.find().sort(Sorts.descending(objectName))) {
            if (doc.getString("uuid").equals(uuid)) {
                return i;
            }
            i++;
        }
        return 0;
    }

    public static String getFormattedRanking(String uuid, String objectName) {
        int ranking = ranking(uuid, objectName);
        switch (ranking) {
            case 1:
                return ChatColor.GREEN + String.valueOf(ranking) + NumberUtil.getNumberSuffix(ranking);
            case 2:
                return ChatColor.GOLD + String.valueOf(ranking) + NumberUtil.getNumberSuffix(ranking);
            case 3:
                return ChatColor.RED + String.valueOf(ranking) + NumberUtil.getNumberSuffix(ranking);
        }
        return ranking + NumberUtil.getNumberSuffix(ranking);
    }

    public static String getTop3(String uuid, String objectName) {
        int ranking = ranking(uuid, objectName);
        switch (ranking) {
            case 1:
                return ChatColor.GREEN + "(" + ranking + NumberUtil.getNumberSuffix(ranking) + ")";
            case 2:
                return ChatColor.GOLD + "(" + ranking + NumberUtil.getNumberSuffix(ranking) + ")";
            case 3:
                return ChatColor.RED + "(" + ranking + NumberUtil.getNumberSuffix(ranking) + ")";
        }
        return "";
    }
}

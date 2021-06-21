package rip.mine.brawl.profile;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import rip.mine.brawl.Brawl;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import javax.annotation.Nullable;
import java.util.*;

/**
 * Created by Wifa
 * On 09/09/2019 at 19:43
 */
public class ProfileManager implements Listener {

    private final MongoCollection profileCollection = Brawl.getInstance().getMongoDatabase().getCollection("profiles");

    public ProfileManager() {
        Bukkit.getPluginManager().registerEvents(this, Brawl.getInstance());
    }

    public KitPvPProfile getProfile(UUID uniqueId) {
        return KitPvPProfile.getByUuid(uniqueId);
    }

    public List<KitPvPProfile> getNotCachedProfiles() {
        List<KitPvPProfile> toReturn = new ArrayList<>();

        for (Object object : profileCollection.find()) {
            Document document = (Document) object;

            toReturn.add(new KitPvPProfile((UUID) document.get("_id")));
        }

        return toReturn;
    }

    public Map<UUID, Object> getSortedValues(String field, Bson order, @Nullable Bson filter, int limit) {
        Map<UUID, Object> result = new LinkedHashMap<>(limit);

        FindIterable<Document> iterable = profileCollection.find(Filters.exists(field)).sort(order).limit(limit);

        if (filter != null) {
            iterable.filter(filter);
        }

        for (Document document : iterable) {
            result.put((UUID) document.get("_id"), document.get(field));
        }

        return result;
    }

    public KitPvPProfile getNotCachedProfile(UUID uniqueId) {
        for (Object object : profileCollection.find()) {
            Document document = (Document) object;

            if (document.get("_id").equals(uniqueId)) {
                return new KitPvPProfile(uniqueId);
            }
        }

        return null;
    }

    public KitPvPProfile getProfile(Player player) {
        return getProfile(player.getUniqueId());
    }

    @EventHandler
    public void onJoin(AsyncPlayerPreLoginEvent event, Player player) {
        KitPvPProfile kitPvPProfile = new KitPvPProfile(event.getUniqueId());

        if (kitPvPProfile.getName() == null) {
            kitPvPProfile.setName(event.getName());
        }

        kitPvPProfile.save();
        KitPvPProfile.getProfilesMap().put(event.getUniqueId(), kitPvPProfile);
        kitPvPProfile.setCurrentKit(null);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Bukkit.getScheduler().runTaskAsynchronously(Brawl.getInstance(), () -> getProfile(event.getPlayer().getUniqueId()).save());
    }
}

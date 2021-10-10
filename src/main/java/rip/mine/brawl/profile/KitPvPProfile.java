package rip.mine.brawl.profile;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.UpdateOptions;
import lombok.Getter;
import lombok.Setter;
import org.bson.Document;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.leaderboards.npc.NPCHandler;
import rip.mine.brawl.profile.achievement.Achievement;
import rip.mine.brawl.profile.achievement.AchievementType;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.spartan.util.UUIDUtils;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.mongodb.client.model.Filters.eq;

/**
 * Created by Wifa
 * On 09/09/2019 at 19:39
 */
@Getter
@Setter
public class KitPvPProfile {

    @Getter
    private static Brawl main = Brawl.getInstance();
    @Getter
    private static MongoCollection collection = Brawl.getInstance().getMongoDatabase().getCollection("profiles");
    @Getter
    private static Map<UUID, KitPvPProfile> profiles = new HashMap<>();

    private UUID uuid;
    private String name;

    private transient boolean safeLogout, dead, combatLogger;
    private transient UUID focusedUUID;

    private int kills, deaths, killStreak, highestKillStreak, coins, bounty, eventWins, elo;
    private Kit previousKit, currentKit;
    private Set<Achievement> achievements;

    /* Settings */
    private boolean customTab, clanNameTags, scoreboardVisible, deathMessages, timerOnScoreboard;

    //private ChatColor primaryColor;

    private PlayerState playerState;
    //private GlobalRanking globalRanking;

    private Map<String, KitStats> kitStatistics = Maps.newHashMap();

    public KitPvPProfile(UUID uuid) {
        this.uuid = uuid;
        this.safeLogout = false;
        this.dead = false;
        this.combatLogger = false;
        this.kills = 0;
        this.deaths = 0;
        this.killStreak = 0;
        this.highestKillStreak = 0;
        this.eventWins = 0;
        this.coins = 0;
        this.bounty = 0;
        this.playerState = PlayerState.SPAWN;
        this.elo = 1000;
        this.achievements = new HashSet<>();
        //this.globalRanking = GlobalRanking.UNRANKED;

        /* Settings Related */
        this.customTab = true;
        this.clanNameTags = true;
        this.scoreboardVisible = true;
        this.deathMessages = true;
        this.timerOnScoreboard = true;
        //this.primaryColor = ChatColor.RED;

        for(Kit kit : Brawl.getInstance().getKitHandler().getKits()) {
            this.kitStatistics.put(kit.getName(), new KitStats());
        }

        load();

        if(this.name == null) {
            this.name = UUIDUtils.name(this.uuid);
        }

        profiles.put(uuid, this);
    }

    public void save() {
        this.save(true);
    }

    public void save(boolean async) {
        Document document = new Document();
        document.put("uuid", uuid.toString());

        if (this.name != null) {
            document.put("recentName", this.name);
            document.put("recentNameLowercase", this.name.toLowerCase());
        }
        /* Booleans */
        document.put("safeLogout", this.safeLogout);
        document.put("dead", this.dead);
        document.put("combatLogger", this.combatLogger);
        /* Integers */
        document.put("kills", this.kills);
        document.put("deaths", this.deaths);
        document.put("eventWins", this.eventWins);
        document.put("killStreak", this.killStreak);
        document.put("highestKillStreak", this.highestKillStreak);
        document.put("coins", this.coins);
        document.put("bounty", this.bounty);
        document.put("elo", this.elo);
        //document.put("globalRanking", this.globalRanking);

        /* Settings Related */
        document.put("customTab", this.customTab);
        document.put("clanNameTags", this.clanNameTags);
        document.put("scoreboardVisible", this.scoreboardVisible);
        document.put("deathMessages", this.deathMessages);
        document.put("timerOnScoreboard", this.timerOnScoreboard);
        //document.put("primaryColor", this.primaryColor);

        /* Other */
        if (currentKit != null) {
            document.put("currentKit", this.currentKit.getName());
        }
        if (previousKit != null) {
            document.put("previousKit", this.previousKit.getName());
        }

        JsonArray array = new JsonArray();
        for(Map.Entry<String, KitStats> entry : this.kitStatistics.entrySet()) {
            JsonObject object = new JsonObject();

            object.addProperty("name", entry.getKey());
            object.addProperty("kills", entry.getValue().getKills());
            object.addProperty("deaths", entry.getValue().getDeaths());
            object.addProperty("uses", entry.getValue().getUses());

            array.add(object);
        }

        document.put("kitStats", array.toString());

        if(async) {
            Bukkit.getScheduler().runTaskAsynchronously(Brawl.getInstance(), () -> collection.replaceOne(eq("uuid", this.uuid.toString()), document, new UpdateOptions().upsert(true)));
        } else {
            collection.replaceOne(eq("uuid", this.uuid.toString()), document, new UpdateOptions().upsert(true));
        }
    }

    public void addAchievement(Achievement achievement) {
        this.achievements.add(achievement);
    }

    private void load() {
        Document document = (Document) collection.find(eq("uuid", uuid.toString())).first();

        if (document != null) {
            Bukkit.broadcastMessage("found document for " + uuid.toString());

            if (document.containsKey("recentName")) {
                this.name = document.getString("recentName");
                Bukkit.broadcastMessage("found name for the uuid -> " + this.name);
            }
            /* Booleans */
            if (document.containsKey("safeLogout")) {
                this.safeLogout = document.getBoolean("safeLogout");
            }
            if (document.containsKey("dead")) {
                this.dead = document.getBoolean("dead");
            }
            if (document.containsKey("combatLogger")) {
                this.combatLogger = document.getBoolean("combatLogger");
            }
            /* Integers */
            if (document.containsKey("kills")) {
                this.kills = document.getInteger("kills");
            }
            if (document.containsKey("deaths")) {
                this.deaths = document.getInteger("deaths");
            }
            if (document.containsKey("eventWins")) {
                this.eventWins = document.getInteger("eventWins");
            }
            if (document.containsKey("killStreak")) {
                this.killStreak = document.getInteger("killStreak");
            }
            if (document.containsKey("highestKillStreak")) {
                this.highestKillStreak = document.getInteger("highestKillStreak");
            }
            if (document.containsKey("coins")) {
                this.coins = document.getInteger("coins");
            }
            if (document.containsKey("bounty")) {
                this.bounty = document.getInteger("bounty");
            }
            if (document.containsKey("elo")) {
                this.elo = document.getInteger("elo");
            }

/*            if (document.containsKey("globalRanking")) {
                this.globalRanking = (GlobalRanking) document.get("globalRanking");
            }*/

            /* String(s) */
            if (document.containsKey("previousKit")) {
                this.previousKit = Brawl.getInstance().getKitHandler().getKitByName(document.getString("previousKit"));
            }

            if (document.containsKey("currentKit")) {
                this.currentKit = Brawl.getInstance().getKitHandler().getKitByName(document.getString("currentKit"));
            }

            /* Settings Related */
            if (document.containsKey("customTab")) {
                this.customTab = document.getBoolean("customTab");
            }
            if (document.containsKey("clanNameTags")) {
                this.clanNameTags = document.getBoolean("clanNameTags");
            }
            if (document.containsKey("scoreboardVisible")) {
                this.scoreboardVisible = document.getBoolean("scoreboardVisible");
            }
            if (document.containsKey("deathMessages")) {
                this.deathMessages = document.getBoolean("deathMessages");
            }
            if (document.containsKey("timerOnScoreboard")) {
                this.timerOnScoreboard = document.getBoolean("timerOnScoreboard");
            }
            if(document.containsKey("kitStats")) {
                JsonArray array = new JsonParser().parse(document.getString("kitStats")).getAsJsonArray();

                array.forEach(element -> {
                    JsonObject object = element.getAsJsonObject();
                    KitStats stats = this.kitStatistics.get(object.get("name").getAsString());

                    if(stats != null) {
                        stats.setKills(object.get("kills").getAsInt());
                        stats.setDeaths(object.get("deaths").getAsInt());
                        stats.setUses(object.get("uses").getAsInt());
                    }
                });
            }
/*            if (document.containsKey("primaryColor")) {
                this.primaryColor = ChatColor.valueOf(document.getString("primaryColor"));
            }*/
        }
    }

    public int getStats(Function<KitStats, Integer> function, Kit current) {
        KitStats kit = this.kitStatistics.get(current.getName());
        return kit != null ? function.apply(kit) : 0;
    }

    public void changeKitStats(Consumer<KitStats> consumer) {
        if(this.currentKit != null) {
            KitStats kit = this.kitStatistics.get(this.currentKit.getName());

            if(kit != null) {
                consumer.accept(kit);
            }
        }
    }

    public Achievement getAchievementByType(AchievementType type) {
        for (Achievement achievement : this.achievements) {
            if (achievement.getType() == type) {
                return achievement;
            }
        }
        return null;
    }

    public static KitPvPProfile getByName(String name) {
        for (KitPvPProfile kitPvPProfile : profiles.values()) {
            if (kitPvPProfile.getName() != null && kitPvPProfile.getName().equals(name)) {
                return kitPvPProfile;
            }
        }

        Document document = (Document) collection.find(eq("recentNameLowercase", name.toLowerCase())).first();

        if (document != null) {
            return new KitPvPProfile(UUID.fromString(document.getString("uuid")));
        }

        return null;
    }

    public static KitPvPProfile getByUuid(UUID uuid) {
        KitPvPProfile kitPvPProfile = profiles.get(uuid);

        if (kitPvPProfile == null) {
            kitPvPProfile = new KitPvPProfile(uuid);
        }

        return kitPvPProfile;
    }

    public static KitPvPProfile getByPlayer(Player player) {
        KitPvPProfile kitPvPProfile = profiles.get(player.getUniqueId());

        if (kitPvPProfile == null) {
            kitPvPProfile = new KitPvPProfile(player.getUniqueId());
        }

        return kitPvPProfile;
    }

    public String getLeaderboardPrefix(String prefix, String suffix) {
        NPCHandler npc = Brawl.getInstance().getNpcHandler();

        if(npc.getFirstKills() != null && npc.getFirstKills().equals(this.uuid)) {
            return CC_SOUP.translate(prefix + "&7[&6#1&7]" + suffix);
        }

        if(npc.getSecondKills() != null && npc.getSecondKills().equals(this.uuid)) {
            return CC_SOUP.translate(prefix + "&7[&e#2&7]" + suffix);
        }

        if(npc.getThirdKills() != null && npc.getThirdKills().equals(this.uuid)) {
            return CC_SOUP.translate(prefix + "&7[&c#3&7]" + suffix);
        }

        return "";
    }

    public static Map<UUID, KitPvPProfile> getProfilesMap() {
        return profiles;
    }

    public static Collection<KitPvPProfile> getProfiles() {
        return profiles.values();
    }
}

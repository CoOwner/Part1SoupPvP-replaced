package rip.mine.brawl.database;

import com.mongodb.MongoClient;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import lombok.Getter;

import java.util.Collections;

/**
 * Created by Wifa
 * On 05/09/2019 at 19:09
 */
@Getter
public class MongoManager {

    private final MongoClient client;
    private final MongoDatabase database;
    /* Collections */
    private final MongoCollection profiles;
    private final MongoCollection teams;
    private final MongoCollection serverData;

    public MongoManager(final String host, final int port, final String user, final String password, final String database) {
        if ((user != null && !user.equals("")) || (password != null && !password.equals(""))) {
            this.client = new MongoClient(new ServerAddress(host, port), Collections.singletonList(MongoCredential.createCredential(user, database, password.toCharArray())));
        } else {
            this.client = new MongoClient(new ServerAddress(host, port));
        }
        this.database = this.client.getDatabase(database);
        this.profiles = this.database.getCollection("profiles");
        this.teams = this.database.getCollection("teams");
        this.serverData = this.database.getCollection("serverData");
    }

    public MongoClient getClient() {
        return this.client;
    }

    public MongoDatabase getDatabase() {
        return this.database;
    }

    public MongoCollection getProfiles() {
        return this.profiles;
    }

    public MongoCollection getServerData() {
        return this.serverData;
    }
}
